package com.dbappsecurity.aas.module.agent.entity;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent自检发送到Kafka的对象
 *
 * @author stream.shen
 * @ClassName AgentSelfCheckQueryKafkaDTO.java
 * @createTime 2023/11/1 14:03:00
 */
@Data
@Accessors(chain = true)
public class AgentSelfCheckQueryKafkaDTO {
  /**
   * agent的IP
   */
  private String agentIp;

  /**
   * 自检标识
   */
  private Integer selfCheck;

  public static AgentSelfCheckQueryKafkaDTO fromAgent(Agent agent){
    return new AgentSelfCheckQueryKafkaDTO()
        .setAgentIp(agent.getAgentIp())
        .setSelfCheck(AgentStateEnum.RUNNING.getStateCode());
  }
}
