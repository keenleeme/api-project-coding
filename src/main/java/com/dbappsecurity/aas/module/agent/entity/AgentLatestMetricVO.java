package com.dbappsecurity.aas.module.agent.entity;

import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent最新的性能数据视图类
 *
 * @author stream.shen
 * @ClassName AgentLatestMetricVO.java
 * @createTime 2023/10/27 14:16:00
 */
@Data
@Accessors(chain = true)
public class AgentLatestMetricVO implements Serializable {

  /**
   * Agent指标时间戳
   */
  private Long agentMetricTime;

  /**
   * Agent性能数据列表
   */
  private List<AgentMetricVO> agentMetricList;

}
