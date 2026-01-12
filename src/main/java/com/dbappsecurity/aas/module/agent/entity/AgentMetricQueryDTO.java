package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent性能指标查询参数
 *
 * @author spike.wang
 * @ClassName AgentMetricQueryDTO.java
 * @createTime 2023/10/18 16:46:00
 */
@Data
@Accessors(chain = true)
public class AgentMetricQueryDTO {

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
  @CommaStr2List
  private List<String> agentId;

  /**
   * Agent性能指标名称
   */
  @CommaStr2List
  private List<AgentMetricNameEnum> agentMetricName;

  /**
   * 用于设置数据库时间间隔
   */
  @JsonIgnore
  private String interval;

  /**
   * 用于填充零节点时的时间间隔
   */
  @JsonIgnore
  private long IntervalMicro;

}
