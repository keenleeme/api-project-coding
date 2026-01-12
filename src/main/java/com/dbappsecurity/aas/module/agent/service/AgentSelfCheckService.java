package com.dbappsecurity.aas.module.agent.service;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.agent.entity.Agent;
import com.dbappsecurity.aas.module.agent.entity.AgentSelfCheckResultDTO;
import com.dbappsecurity.aas.module.agent.entity.AgentSelfCheckResultDTO.SelfCheckStatueEnum;
import com.dbappsecurity.aas.module.agent.entity.AgentSelfCheckResultVO;
import com.dbappsecurity.aas.module.agent.entity.AgentStateEnum;

import java.util.concurrent.atomic.AtomicReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Agent自检服务
 *
 * @author spike.wang
 * @ClassName AgentSelfCheckService.java
 * @createTime 2023/10/19 0:30:00
 */
@Slf4j
@Service
public class AgentSelfCheckService {

  private final AgentService agentService;

  private final AgentKafkaMessageSendAdapter agentKafkaMessageSendAdapter;

  private final AtomicReference<AgentSelfCheckResultDTO> agentSelfCheckResultVOAtomicReference = new AtomicReference<>(
      new AgentSelfCheckResultDTO());

  public AgentSelfCheckService(AgentService agentService, AgentKafkaMessageSendAdapter agentKafkaMessageSendAdapter) {
    this.agentService = agentService;
    this.agentKafkaMessageSendAdapter = agentKafkaMessageSendAdapter;
  }

  /**
   * 获取Agent自检结果
   * <br>
   * 判断缓存的agentId同入参agentId是否一致，一致则查询缓存获得最新自检结果返回，并重置标识位 不一致则直接返回报错信息
   *
   * @return com.dbappsecurity.aas.module.agent.entity.AgentSelfCheckResultVO
   *
   * @author stream.shen
   * @date 2023/10/31 9:34
   */
  public AgentSelfCheckResultVO getSelfCheck(String agentId) {
    if (CharSequenceUtil.isBlank(agentId)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_PARAM_ERROR,"1", "agentId");
    }
    synchronized (this.agentSelfCheckResultVOAtomicReference){
      AgentSelfCheckResultDTO resultDTO = this.agentSelfCheckResultVOAtomicReference.get();
      if(!CharSequenceUtil.equals(resultDTO.getAgentId(),agentId)){
        String agentIp = new LambdaQueryChainWrapper<>(this.agentService.getBaseMapper())
            .eq(Agent::getAgentId,agentId).oneOpt().orElseGet(Agent::new).getAgentIp();
        throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_SELF_CHECK_ERROR,"3",agentIp);
      }
      Wrapper<Agent> wrapper = new LambdaQueryChainWrapper<>(this.agentService.getBaseMapper())
          .eq(Agent::getAgentId, agentId)
          .getWrapper();
      if(SelfCheckStatueEnum.FINISH.equals(resultDTO.getSelfCheckStatueEnum())){
        AgentSelfCheckResultVO vo = new AgentSelfCheckResultVO()
            .setAgent(this.agentService.getOne(wrapper,false))
            .setAgentSelfCheckFinish(true)
            .setAgentSelfCheckResult(resultDTO.getSelfCheckResult());
        resultDTO.setSelfCheckStatueEnum(SelfCheckStatueEnum.RUNNABLE)
            .setAgentIp(null)
            .setAgentId(null)
            .setSelfCheckStateCode(null)
            .setSelfCheckResult(null);
        return vo;
      }else {
        return new AgentSelfCheckResultVO()
            .setAgent(this.agentService.getOne(wrapper,false))
            .setAgentSelfCheckFinish(false)
            .setAgentSelfCheckResult(null);
      }
    }
  }

  /**
   * 全局只允许同时自检一个agent
   * <br>默认自检任务超时时间为5分钟，防止卡死
   *
   * @return com.dbappsecurity.aas.module.agent.entity.Agent
   *
   * @author stream.shen
   * @date 2023/10/31 9:46
   */
  public Agent createSelfCheck(String agentId) {
    if (CharSequenceUtil.isBlank(agentId)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_PARAM_ERROR,"1", "agentId");
    }
    Wrapper<Agent> wrapper = new LambdaQueryChainWrapper<>(this.agentService.getBaseMapper())
        .eq(Agent::getAgentId, agentId)
        .getWrapper();
    Agent agent = this.agentService.getOne(wrapper, false);
    if (ObjectUtil.isNotNull(agent)) {
      if (AgentStateEnum.RUNNING.equals(agent.getAgentClientState())) {
        synchronized (this.agentSelfCheckResultVOAtomicReference) {
          AgentSelfCheckResultDTO resultDTO = this.agentSelfCheckResultVOAtomicReference.get();
          //如果已经存在相同agent的自检任务直接返result
          if(CharSequenceUtil.equals(resultDTO.getAgentId(),agentId) && !resultDTO.isTimedOut()){
            return agent;
          }
          if (SelfCheckStatueEnum.RUNNABLE.equals(resultDTO.getSelfCheckStatueEnum())
              || resultDTO.isTimedOut()) {
            resultDTO
                .setSelfCheckStatueEnum(SelfCheckStatueEnum.RUNNING)
                .setSelfCheckStartMillis(System.currentTimeMillis())
                .setSelfCheckResult(null)
                .setSelfCheckStateCode(null)
                .setAgentId(agent.getAgentId())
                .setAgentIp(agent.getAgentIp());
            //触发Agent自检通知
            this.agentKafkaMessageSendAdapter.sendSelfCheckMessage(agent);
          } else {
            throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_SELF_CHECK_ERROR, "1",agent.getAgentIp());
          }
        }
      } else {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_SELF_CHECK_ERROR,"2", agent.getAgentIp());
      }
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_NOT_EXISTS, agentId);
    }
    return agent;
  }

  /**
   * 上报自检结果
   *
   * @return com.dbappsecurity.aas.module.agent.entity.Agent
   *
   * @author stream.shen
   * @date 2023/11/1 14:12
   */
  public Agent reportAgentSelfCheckResult(AgentSelfCheckResultDTO agentSelfCheckResultDTO) {
    if (CharSequenceUtil.isBlank(agentSelfCheckResultDTO.getAgentIp())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_PARAM_ERROR,"1", "agentIp");
    }
    Wrapper<Agent> wrapper = new LambdaQueryChainWrapper<>(this.agentService.getBaseMapper())
        .eq(Agent::getAgentIp, agentSelfCheckResultDTO.getAgentIp())
        .getWrapper();
    synchronized (this.agentSelfCheckResultVOAtomicReference) {
      AgentSelfCheckResultDTO resultDTO = this.agentSelfCheckResultVOAtomicReference.get();
      if(SelfCheckStatueEnum.RUNNING.equals(resultDTO.getSelfCheckStatueEnum())
      && CharSequenceUtil.equals(resultDTO.getAgentIp(),agentSelfCheckResultDTO.getAgentIp())){
        resultDTO.setSelfCheckStatueEnum(SelfCheckStatueEnum.FINISH)
            .setSelfCheckResult(agentSelfCheckResultDTO.getSelfCheckResult())
            .setSelfCheckStateCode(agentSelfCheckResultDTO.getSelfCheckStateCode());
        //更新自检结果到数据库
        this.agentService.update(new Agent().setAgentSelfCheckResult(agentSelfCheckResultDTO.getSelfCheckResult()),
            wrapper);
      }
      return this.agentService.getOne(wrapper, false);
    }
  }
}
