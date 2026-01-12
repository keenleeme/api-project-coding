package com.dbappsecurity.aas.module.agent.entity;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent和性能数据一起展示的VO
 *
 * @author spike.wang
 * @ClassName AgentWithMetricVO.java
 * @createTime 2023/10/19 9:45:00
 */
@Data
@Accessors(chain = true)
public class AgentWithMetricVO implements Serializable {

  /**
   * 展示的Agent信息
   */
  @JsonUnwrapped
  private Agent agent;

  /**
   * 此Agent最近一条性能数据
   */
  @JsonUnwrapped
  private AgentMetric latestAgentMetric;

}
