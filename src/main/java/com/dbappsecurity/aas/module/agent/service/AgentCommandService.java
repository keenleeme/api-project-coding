package com.dbappsecurity.aas.module.agent.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.agent.entity.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MultiValuedMap;
import org.apache.commons.collections4.multimap.HashSetValuedHashMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Agent控制命令服务
 *
 * @author spike.wang
 * @ClassName AgentCommandService.java
 * @createTime 2023/10/19 0:29:00
 */
@Slf4j
@Service
public class AgentCommandService {

  /**
   * 要更新的状态和非法的旧状态对应关系。
   */
  private static final MultiValuedMap<AgentStateEnum, AgentStateEnum> ILLEGAL_OLD_STATE_MAP;

  static {
    ILLEGAL_OLD_STATE_MAP = new HashSetValuedHashMap<>();
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.SUSPENDED, AgentStateEnum.STOPPED);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.SUSPENDED, AgentStateEnum.DATA_LINK_ERROR);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.SUSPENDED, AgentStateEnum.CONFIG_LINK_ERROR);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.SUSPENDED, AgentStateEnum.LINK_ERROR);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.SUSPENDED, AgentStateEnum.UNINSTALLED);

    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.RUNNING, AgentStateEnum.SUSPENDED_DUE_TO_SYS_CPU);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.RUNNING, AgentStateEnum.SUSPENDED_DUE_TO_SYS_MEM);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.RUNNING, AgentStateEnum.SUSPENDED_DUE_TO_AGENT_CPU);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.RUNNING, AgentStateEnum.SUSPENDED_DUE_TO_AGENT_MEM);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.RUNNING, AgentStateEnum.SUSPENDED_DUE_TO_SYS_READ_IO);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.RUNNING, AgentStateEnum.SUSPENDED_DUE_TO_SYS_WRITE_IO);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.RUNNING, AgentStateEnum.UNINSTALLED);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.RUNNING, AgentStateEnum.DATA_LINK_ERROR);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.RUNNING, AgentStateEnum.CONFIG_LINK_ERROR);
    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.RUNNING, AgentStateEnum.LINK_ERROR);

    ILLEGAL_OLD_STATE_MAP.put(AgentStateEnum.STOPPED, AgentStateEnum.UNINSTALLED);
  }

  private final AgentService agentService;

  private final AgentTagRelationService agentTagRelationService;

  private final AgentKafkaMessageSendAdapter agentKafkaMessageSendAdapter;

  public AgentCommandService(AgentService agentService, AgentKafkaMessageSendAdapter agentKafkaMessageSendAdapter, AgentTagRelationService agentTagRelationService) {
    this.agentService = agentService;
    this.agentKafkaMessageSendAdapter = agentKafkaMessageSendAdapter;
    this.agentTagRelationService = agentTagRelationService;
  }

  /**
   * 开始Agent升级回退命令
   *
   * <br>
   * 当agent状态不是RUNNING时，不允许任何操作； 当agent状态已经是升级中或回退中，不允许任何操作。
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>
   *
   * @author stream.shen
   * @date 2023/10/30 14:21
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<Agent> agentUpgradeCmd(AgentUpgradeCmdDTO agentUpgradeCmdDTO) {
    if (CollectionUtil.isEmpty(agentUpgradeCmdDTO.getAgentId())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_PARAM_ERROR, "1", "agentId");
    }
    List<Agent> agents = new LambdaQueryChainWrapper<>(agentService.getBaseMapper())
        .in(Agent::getAgentId, agentUpgradeCmdDTO.getAgentId())
        .list();
    if (CollectionUtil.size(agentUpgradeCmdDTO.getAgentId()) != CollectionUtil.size(agents)) {
      Collection<String> disjunction = CollectionUtil.disjunction(
          agents.stream().map(Agent::getAgentId).collect(Collectors.toList()), agentUpgradeCmdDTO.getAgentId());
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_NOT_EXISTS, disjunction);
    }
    AgentUpgradeStateEnum newStateEnum = AgentUpgradeCmdEnum.UPGRADE.equals(agentUpgradeCmdDTO.getAgentUpgradeCmd())
        ? AgentUpgradeStateEnum.UPGRADE_STARTED : AgentUpgradeStateEnum.ROLLBACK_STARTED;
    for (Agent agent : agents) {
      AgentStateEnum agentStateEnum = agent.getAgentClientState();
      if (!AgentStateEnum.RUNNING.equals(agentStateEnum)) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_STATE_ILLEGAL, "1", agent.getAgentIp());
      }
      AgentUpgradeStateEnum agentUpgradeStateEnum = agent.getAgentUpgradeState();
      if (AgentUpgradeStateEnum.UPGRADE_IN_PROGRESS.equals(agentUpgradeStateEnum)
          || AgentUpgradeStateEnum.ROLLBACK_IN_PROGRESS.equals(agentUpgradeStateEnum)) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_STATE_ILLEGAL, "2", agent.getAgentIp());
      }
      boolean isUpdateSuccess = new LambdaUpdateChainWrapper<>(this.agentService.getBaseMapper())
          .set(Agent::getAgentUpgradeState, newStateEnum)
          .eq(Agent::getAgentId, agent.getAgentId())
          .in(Agent::getAgentClientState, AgentStateEnum.RUNNING)
          .and(el->el.notIn(Agent::getAgentUpgradeState,AgentUpgradeStateEnum.UPGRADE_IN_PROGRESS,
              AgentUpgradeStateEnum.ROLLBACK_IN_PROGRESS).or().isNull(Agent::getAgentUpgradeState))
          .update();
      if (!isUpdateSuccess) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_STATE_ILLEGAL, "3", agent.getAgentIp());
      }
      agent.setAgentUpgradeState(newStateEnum);
    }
    Map<String, List<AgentTag>> agentTagMap = agentTagRelationService.getTagsByAgentIds(agents.stream().map(Agent::getAgentId).collect(Collectors.toList()));
    agents.forEach(agent -> agent.setAgentTags(agentTagMap.get(agent.getAgentId())));
    this.agentKafkaMessageSendAdapter.sendUpdateMessages(agents,true);
    return CollectionUtil.newArrayList(agents);
  }

  /**
   * 开始Agent状态控制命令
   * <br>
   * <ul>
   *   <li>如果状态指令为{@link AgentStateCmdEnum#SUSPEND}，则旧状态不能为{@link AgentStateEnum#STOPPED}、
   *   {@link AgentStateEnum#DATA_LINK_ERROR}、{@link AgentStateEnum#CONFIG_LINK_ERROR}
   *   {@link AgentStateEnum#LINK_ERROR}、{@link AgentStateEnum#UNINSTALLED}</li>
   *   <li>如果状态变更指令为{@link AgentStateCmdEnum#RUN}(PS:页面上根据agent状态显示操作为 启动 或 唤醒)，则清空t_agent表中的agent_state_cmd字段，
   *   允许agent进行状态变更旧状态只能为{@link AgentStateEnum#STOPPED}或{@link AgentStateEnum#SUSPENDED}</li>
   *   <li>如果状态变更指令为{@link AgentStateCmdEnum#STOP}，则旧状态不能为{@link AgentStateEnum#UNINSTALLED}</li>
   *   <li>直接当场修改agent的状态(状态变更指令期望对应的agent状态)，目前agent客户端没有反馈机制，无法知道客户端状态是否变更成功，所以先默认成功</li>
   * </ul>
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>
   *
   * @author stream.shen
   * @date 2023/10/30 14:14
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<Agent> agentStateCmd(AgentStateCmdDTO agentStateCmdDTO) {
    if (CollectionUtil.isEmpty(agentStateCmdDTO.getAgentId())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_PARAM_ERROR, "1", "agentId");
    }
    if (agentStateCmdDTO.getAgentStateCmd() == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_PARAM_ERROR, "1", "agentStateCmd");
    }
    List<Agent> agents = new LambdaQueryChainWrapper<>(this.agentService.getBaseMapper())
        .in(Agent::getAgentId,agentStateCmdDTO.getAgentId())
        .list();
    for (Agent agent : agents) {
      LambdaUpdateChainWrapper<Agent> wrapper = new LambdaUpdateChainWrapper<>(this.agentService.getBaseMapper());
      //获取期望变更成为的agent客户端状态
      AgentStateEnum expectedNewAgentState;
      switch (agentStateCmdDTO.getAgentStateCmd()) {
        case RUN:
          expectedNewAgentState = AgentStateEnum.RUNNING;
          break;
        case STOP:
          expectedNewAgentState = AgentStateEnum.STOPPED;
          break;
        case SUSPEND:
          expectedNewAgentState = AgentStateEnum.SUSPENDED;
          break;
        default:
          expectedNewAgentState = null;
      }
      wrapper
          .set(Agent::getAgentClientState,expectedNewAgentState)
          //记录控制命令时间，屏蔽一定时间内agent的状态基于扫描结果的自动变化
          .set(Agent::getAgentLastControlTime, LocalDateTime.now())
          .eq(Agent::getAgentId, agent.getAgentId())
          .notIn(CollectionUtil.isNotEmpty(ILLEGAL_OLD_STATE_MAP.get(expectedNewAgentState))
              ,Agent::getAgentClientState, ILLEGAL_OLD_STATE_MAP.get(expectedNewAgentState));
      if (AgentStateEnum.RUNNING.equals(expectedNewAgentState)) {
        //清空表中的agent_state_cmd列
        wrapper.set(Agent::getAgentStateCmd, null);
      }else {
        //设置表中的agent_state_cmd列，保存用户设置的指令
        wrapper.set(Agent::getAgentStateCmd,agentStateCmdDTO.getAgentStateCmd());
      }
      boolean isUpdateSuccess = wrapper.update();
      if(isUpdateSuccess){
        //更新成功，修改agent数据用于后续发送变更通知到kafka
        agent.setAgentClientState(expectedNewAgentState);
        if(AgentStateEnum.RUNNING.equals(expectedNewAgentState)){
          agent.setAgentStateCmd(null);
        }else {
          agent.setAgentStateCmd(agentStateCmdDTO.getAgentStateCmd());
        }
      }else {
        Agent updatedAgent = new LambdaQueryChainWrapper<>(this.agentService.getBaseMapper())
            .eq(Agent::getAgentId,agent.getAgentId())
            .one();
        if(ObjectUtil.isNull(updatedAgent)){
          throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_NOT_EXISTS,"1","IP-"+agent.getAgentIp());
        }else {
          throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_STATE_ILLEGAL,"4","IP-"+agent.getAgentIp()
              ,agent.getAgentClientState().getStateName()
              ,agentStateCmdDTO.getAgentStateCmd().getCmdName());
        }
      }
    }
    Map<String, List<AgentTag>> agentTagMap = agentTagRelationService.getTagsByAgentIds(agents.stream().map(Agent::getAgentId).collect(Collectors.toList()));
    agents.forEach(agent -> agent.setAgentTags(agentTagMap.get(agent.getAgentId())));
    this.agentKafkaMessageSendAdapter.sendUpdateMessages(agents,true);
    return CollectionUtil.newArrayList(agents);
  }

}
