package com.dbappsecurity.aas.module.agent.entity;

import com.fasterxml.jackson.annotation.JsonValue;
import java.io.Serializable;
import java.util.function.Function;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Agent性能数据名称枚举
 *
 * @author spike.wang
 * @ClassName AgentMetricNameEnum.java
 * @createTime 2023/10/18 21:52:00
 */
@Getter
@AllArgsConstructor
public enum AgentMetricNameEnum implements Serializable {

  /**
   * agent的CPU使用率
   */
  AGENT_CPU_USAGE("agentCPUUsage", AgentMetric.AGENT_CPU_USAGE, AgentMetric::getAgentCpuUsage),

  /**
   * agent的内存使用率
   */
  AGENT_MEM_USAGE("agentMemUsage", AgentMetric.AGENT_MEM_USAGE, AgentMetric::getAgentMemUsage),

  /**
   * agent丢包数量
   */
  AGENT_DROP_PACKETS("agentDropPackets", AgentMetric.AGENT_DROP_PACKETS, AgentMetric::getAgentDropPackets),

  /**
   * agent操作系统CPU使用率
   */
  AGENT_SYS_CPU_USAGE("agentSysCPUUsage", AgentMetric.AGENT_SYS_CPU_USAGE, AgentMetric::getAgentSysCpuUsage),

  /**
   * agent操作系统内存使用率
   */
  AGENT_SYS_MEM_USAGE("agentSysMemUsage", AgentMetric.AGENT_SYS_MEM_USAGE, AgentMetric::getAgentSysMemUsage),

  /**
   * agent的磁盘读取IO
   */
  AGENT_READ_IO("agentReadIO", AgentMetric.AGENT_READ_IO, AgentMetric::getAgentReadIo),

  /**
   * agent的磁盘写入IO
   */
  AGENT_WRITE_IO("agentWriteIO", AgentMetric.AGENT_WRITE_IO, AgentMetric::getAgentWriteIo),

  /**
   * agent端操作系统磁盘读取IO
   */
  AGENT_SYS_READ_IO("agentSysReadIO", AgentMetric.AGENT_SYS_READ_IO, AgentMetric::getAgentSysReadIo),

  /**
   * agent端操作系统磁盘写入IO
   */
  AGENT_SYS_WRITE_IO("agentSysWriteIO", AgentMetric.AGENT_SYS_WRITE_IO, AgentMetric::getAgentSysWriteIo),

  /**
   * agent转发流量速率
   */
  AGENT_FLOW("agentFlow", AgentMetric.AGENT_FLOW, AgentMetric::getAgentFlow);

  /**
   * 性能指标名称
   */
  @JsonValue
  private final String metricName;

  /**
   * Agent性能指标数据表的列名
   */
  private final String columnName;

  /**
   * 从AgentMetric对象中获取Agent性能数值的Getter
   */
  private final Function<AgentMetric, Number> columnValueGetter;

}
