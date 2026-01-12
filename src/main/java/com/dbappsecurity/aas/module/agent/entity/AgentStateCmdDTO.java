package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent状态命令请求DTO
 *
 * @author spike.wang
 * @ClassName AgentStateCmdDTO.java
 * @createTime 2023/10/17 23:53:00
 */
@Data
@Accessors(chain = true)
public class  AgentStateCmdDTO {


  /**
   * 要控制的agentId
   */
  @CommaStr2List
  private List<String> agentId;

  /**
   * Agent状态控制命令
   */
  private AgentStateCmdEnum agentStateCmd;



}
