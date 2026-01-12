package com.dbappsecurity.aas.module.agent.entity;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent自检相关DTO
 *
 * @author spike.wang
 * @ClassName AgentSelfCheckResultVO.java
 * @createTime 2023/10/17 10:23:00
 */
@Data
@Accessors(chain = true)
public class AgentSelfCheckResultVO implements Serializable {

  /**
   * 正在自检的agent信息
   */
  @JsonUnwrapped
  private Agent agent;

  /**
   * Agent自检结果文本
   */
  private String agentSelfCheckResult;

  /**
   * Agent自检是否结束
   */
  private Boolean agentSelfCheckFinish;
}
