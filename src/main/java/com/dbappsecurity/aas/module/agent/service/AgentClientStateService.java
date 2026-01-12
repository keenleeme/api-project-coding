package com.dbappsecurity.aas.module.agent.service;

import cn.hutool.core.collection.CollUtil;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.agent.entity.Agent;
import com.dbappsecurity.aas.module.agent.entity.AgentClientStateDTO;
import com.dbappsecurity.aas.module.agent.entity.AgentStateEnum;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Agent客户端上报的状态服务
 *
 * @author spike.wang
 * @ClassName AgentClientStateService.java
 * @createTime 2023/10/19 0:27:00
 */
@Slf4j
@Service
public class AgentClientStateService {


  private final AgentService agentService;

  private final AgentKafkaMessageSendAdapter agentKafkaMessageSendAdapter;


  public AgentClientStateService(AgentService agentService, AgentKafkaMessageSendAdapter agentKafkaMessageSendAdapter) {
    this.agentService = agentService;
    this.agentKafkaMessageSendAdapter = agentKafkaMessageSendAdapter;
  }


  public Pages<Agent> connect(AgentClientStateDTO agentClientStateDTO) {
    List<String> agentIdList = agentClientStateDTO.getAgentIdList();
    List<String> agentIpList = agentClientStateDTO.getAgentIpList();

    List<Agent> connectAgentList = new ArrayList<>(CollUtil.size(agentIdList) + CollUtil.size(agentIpList));

    if (CollUtil.isNotEmpty(agentIdList)) {
      List<Agent> agents = this.agentService.listByIds(agentIdList);
      connectAgentList.addAll(agents);
    }

    if (CollUtil.isNotEmpty(agentIpList)) {
      List<Agent> agents = this.agentService.getOrCreateAgent(agentIpList);
      connectAgentList.addAll(agents);
    }

    Integer agentStateCode = agentClientStateDTO.getAgentStateCode();

    Optional<AgentStateEnum> stateEnumOptional = AgentStateEnum.getByStateCode(agentStateCode);
    AgentStateEnum agentStateEnum = stateEnumOptional.orElseThrow(
        () -> ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_OPERATE_FAILED,
            (Object) ("状态值" + agentStateCode + "无法识别")));

    for (Agent agent : connectAgentList) {
      if (agent.getAgentStateCmd() == null) {
        //agent上线时，如果当前有要维持的命令，就不再做状态变更，避免恰好被agent状态扫描更新
        agent.setAgentClientState(agentStateEnum);
      }
    }

    this.agentService.updateBatchById(connectAgentList);

    this.agentKafkaMessageSendAdapter.sendUpdateMessages(connectAgentList,true);

    return new Pages<Agent>().setData(connectAgentList);
  }
}
