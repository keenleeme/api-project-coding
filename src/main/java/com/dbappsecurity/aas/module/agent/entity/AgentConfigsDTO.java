package com.dbappsecurity.aas.module.agent.entity;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent批量修改配置信息
 *
 * @author stream.shen
 * @ClassName AgentConfigsDTO.java
 * @createTime 2023/11/14 13:51:00
 */
@Data
@Accessors(chain = true)
public class AgentConfigsDTO {

  /**
   * agent配置信息集合
   */
  private List<Agent> agentConfigs;

}
