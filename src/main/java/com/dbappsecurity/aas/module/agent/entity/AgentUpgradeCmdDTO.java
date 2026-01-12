package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent升级回退相关命令实体
 *
 * @author spike.wang
 * @ClassName AgentUpgradeCmdDTO.java
 * @createTime 2023/10/17 23:15:00
 */
@Data
@Accessors(chain = true)
public class AgentUpgradeCmdDTO {


  /**
   * 要控制的agentId
   */
  @CommaStr2List
  private List<String> agentId;

  /**
   * 要下发的Agent升级回退命令
   */
  private AgentUpgradeCmdEnum agentUpgradeCmd;


}
