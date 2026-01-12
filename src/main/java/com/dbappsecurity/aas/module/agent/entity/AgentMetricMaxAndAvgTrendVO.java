package com.dbappsecurity.aas.module.agent.entity;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent性能趋势节点类
 *
 * @author stream.shen
 * @ClassName AgentMetricMaxAndAvgTrendVO.java
 * @createTime 2023/11/8 16:54:00
 */
@Data
@Accessors(chain = true)
public class AgentMetricMaxAndAvgTrendVO {

  /**
   * Agent指标时间戳
   */
  private Long agentMetricTime;

  /**
   * agent的CPU使用率 最大值
   */
  private String agentCpuUsageMax;

  /**
   * agent的CPU使用率 平均值
   */
  private String agentCpuUsageAvg;

  /**
   * agent的内存使用率 最大值
   */
  private String agentMemUsageMax;

  /**
   * agent的内存使用率 平均值
   */
  private String agentMemUsageAvg;

  /**
   * agent丢包数量 最大值
   */
  private String agentDropPacketsMax;

  /**
   * agent丢包数量 平均值
   */
  private String agentDropPacketsAvg;

  /**
   * agent操作系统CPU使用率 最大值
   */
  private String agentSysCpuUsageMax;

  /**
   * agent操作系统CPU使用率 平均值
   */
  private String agentSysCpuUsageAvg;

  /**
   * agent操作系统内存使用率 最大值
   */
  private String agentSysMemUsageMax;

  /**
   * agent操作系统内存使用率 平均值
   */
  private String agentSysMemUsageAvg;

  /**
   * agent的磁盘读取IO 最大值
   */
  private String agentReadIoMax;

  /**
   * agent的磁盘读取IO 平均值
   */
  private String agentReadIoAvg;

  /**
   * agent的磁盘写入IO 最大值
   */
  private String agentWriteIoMax;

  /**
   * agent的磁盘写入IO 平均值
   */
  private String agentWriteIoAvg;

  /**
   * agent端操作系统磁盘读取IO 最大值
   */
  private String agentSysReadIoMax;

  /**
   * agent端操作系统磁盘读取IO 平均值
   */
  private String agentSysReadIoAvg;

  /**
   * agent端操作系统磁盘写入IO 最大值
   */
  private String agentSysWriteIoMax;

  /**
   * agent端操作系统磁盘写入IO 平均值
   */
  private String agentSysWriteIoAvg;

  /**
   * agent转发流量速率 最大值
   */
  private String agentFlowMax;

  /**
   * agent转发流量速率 平均值
   */
  private String agentFlowAvg;

}
