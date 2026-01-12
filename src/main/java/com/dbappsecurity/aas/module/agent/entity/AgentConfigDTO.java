package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent修改配置信息
 *
 * @author stream.shen
 * @ClassName AgentConfigDTO.java
 * @createTime 2023/10/30 19:47:00
 */
@Data
@Accessors(chain = true)
public class AgentConfigDTO {

  /**
   * agentId
   */
  @CommaStr2List
  private List<String> agentId;

  /**
   * agent的配置文件内容
   */
  private String agentConfig;

}
