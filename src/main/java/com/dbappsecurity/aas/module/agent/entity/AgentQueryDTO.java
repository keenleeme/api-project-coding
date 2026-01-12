package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaStr2List;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent列表查询条件
 *
 * @author spike.wang
 * @ClassName AgentQueryDTO.java
 * @createTime 2023/10/20 16:02:00
 */
@Data
@Accessors(chain = true)
public class AgentQueryDTO {

  /**
   * Agent的ID
   */
  @CommaStr2List
  private List<String> agentId;

  @CommaStr2List
  private List<String> agentIp;

  @CommaStr2List
  private List<AgentStateEnum> agentState;

  @CommaStr2List
  private List<AgentUpgradeCmdEnum> agentUpgradeState;

  @CommaStr2List
  private List<String> agentVersion;

  @CommaStr2List
  private List<AgentSystemTypeEnum> agentSystemType;

  @CommaStr2List
  private List<String> agentTagId;

  @JsonUnwrapped
  private Pages<Agent> pages;

}
