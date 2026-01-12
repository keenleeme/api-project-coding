package com.dbappsecurity.aas.module.agent.entity;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * Agent性能数据时间点
 *
 * @author spike.wang
 * @ClassName AgentMetricTimePoint.java
 * @createTime 2023/10/19 0:07:00
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class AgentMetricTimePoint implements Serializable {

  /**
   * Agent指标时间戳
   */
  private Long agentMetricTime;

  /**
   * Agent指标值最大值
   */
  private String agentMetricValueMax;

  /**
   * Agent指标值平均值
   */
  private String agentMetricValueAvg;

}
