package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaStr2List;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent升级列表查询DTO
 *
 * @author spike.wang
 * @ClassName AgentUpgradeListQueryDTO.java
 * @createTime 2023/10/18 0:09:00
 */
@Data
@Accessors(chain = true)
public class AgentUpgradeListQueryDTO {

  /**
   * Agent的ID
   */
  @CommaStr2List
  private List<String> agentId;

  /**
   * Agent的IP
   */
  @CommaStr2List
  private List<String> agentIp;

  /**
   * Agent的升级状态
   */
  @CommaStr2List
  private List<AgentUpgradeStateEnum> agentUpgradeState;

  /**
   * 分页条件
   */
  @JsonUnwrapped
  private Pages<Agent> pages;



}
