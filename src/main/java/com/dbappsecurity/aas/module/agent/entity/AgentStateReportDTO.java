package com.dbappsecurity.aas.module.agent.entity;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent升级回退状态DTO
 *
 * @author spike.wang
 * @ClassName AgentStateCmdDTO.java
 * @createTime 2023/10/17 23:53:00
 */
@Data
@Accessors(chain = true)
public class AgentStateReportDTO {


  /**
   * 要控制的agentId
   */
  private List<String> agentIp;

  /**
   * Agent状态控制命令
   */
  private Integer upgradeState;

}
