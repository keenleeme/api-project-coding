package com.dbappsecurity.aas.module.agent.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent更新通知发布到kafka的数据
 *
 * @author spike.wang
 * @ClassName AgentUpdateMessageKafkaDTO.java
 * @createTime 2023/10/20 11:49:00
 */
@Data
@Accessors(chain = true)
public class AgentUpdateMessageKafkaDTO implements Serializable {

  private static final long serialVersionUID = 1L;


  /**
   * agent的ID
   */
  private Long id;

  /**
   * agent的IP
   */
  private String agentIp;

  /**
   * agent的配置文件内容
   */
  private String configJson;

  /**
   * agent此时应有的状态
   */
  private Integer agentState;

  /**
   * agent升级状态
   */
  private Integer upgradeState;


  /**
   * {@link Agent} 转 {@link AgentUpdateMessageKafkaDTO}
   *
   * @param agent {@link Agent}
   * @param isHighPriorityCmdStatus	是否优先以cmd状态字段内容为准
   * @return com.dbappsecurity.aas.module.agent.entity.AgentUpdateMessageKafkaDTO
   * @throws
   * @author stream.shen
   * @date 2023/11/17 16:04
  */
  public static AgentUpdateMessageKafkaDTO fromAgent(Agent agent, boolean isHighPriorityCmdStatus) {
    Integer agentState;
    AgentStateCmdEnum agentStateCmd = agent.getAgentStateCmd();
    if (agentStateCmd != null && isHighPriorityCmdStatus) {
      agentState = agentStateCmd.getCmdCode();
    } else {
      agentState = agent.getAgentClientState().getStateCode();
    }

    Integer agentUpgradeState;
    AgentUpgradeStateEnum agentUpgradeStateEnum = agent.getAgentUpgradeState();
    if (agentUpgradeStateEnum != null) {
      agentUpgradeState = agentUpgradeStateEnum.getStateCode();
    } else {
      agentUpgradeState = null;
    }

    return new AgentUpdateMessageKafkaDTO()
        .setId(Long.valueOf(agent.getAgentId()))
        .setAgentIp(agent.getAgentIp())
        .setConfigJson(agent.getAgentConfig())
        .setAgentState(agentState)
        .setUpgradeState(agentUpgradeState);
  }


}
