package com.dbappsecurity.aas.module.agent.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent客户端状态变化上报内容
 *
 * @author spike.wang
 * @ClassName AgentClientStateDTO.java
 * @createTime 2023/10/19 10:55:00
 */
@Data
@Accessors(chain = true)
public class AgentClientStateDTO {

  /**
   * Agent的ID列表，和Agent的IP只能二选一
   */
  private List<String> agentIdList;

  /**
   * Agent的IP
   */
  @JsonAlias("agentIp")
  private List<String> agentIpList;

  /**
   * Agent当前状态
   */
  @JsonAlias("agentState")
  private Integer agentStateCode;


}
