package com.dbappsecurity.aas.module.agent.entity;

import com.fasterxml.jackson.annotation.JsonAnyGetter;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent性能数据查询结果DTO
 *
 * @author spike.wang
 * @ClassName AgentMetricResultVO.java
 * @createTime 2023/10/18 23:48:00
 */
@Data
@Accessors(chain = true)
public class AgentMetricResultVO implements Serializable {

  /**
   * 开始时间戳（毫秒）
   */
  private Long startTime;

  /**
   * 结束时间戳（毫秒）
   */
  private Long endTime;

  /**
   * Agent的ID
   */
  private String agentId;

  /**
   * Agent的IP
   */
  private String agentIp;

  /**
   * Agent的性能指标
   */
  @JsonAnyGetter
  private Map<AgentMetricNameEnum, List<AgentMetricTimePoint>> metrics;


}
