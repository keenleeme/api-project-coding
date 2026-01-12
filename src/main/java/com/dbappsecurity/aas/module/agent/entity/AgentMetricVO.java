package com.dbappsecurity.aas.module.agent.entity;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author stream.shen
 * @ClassName AgentMetricVO.java
 * @createTime 2023/10/27 14:21:00
 */
@Data
@Accessors(chain = true)
public class AgentMetricVO {

  /**
   * 
   */
  private String agentId;

  /**
   * Agent的CPU使用率值
   */
  private String agentCPUUsageValue;

  /**
   * Agent的内存使用率值
   */
  private String agentMemUsageValue;

  /**
   * Agent丢包数量值
   */
  private String agentDropPacketsValue;

  /**
   * Agent操作系统CPU使用率值
   */
  private String agentSysCPUUsageValue;

  /**
   * Agent操作系统内存使用率值
   */
  private String agentSysMemUsageValue;

  /**
   * Agent的磁盘读取IO值
   */
  private String agentReadIOValue;

  /**
   * Agent的磁盘写入IO值
   */
  private String agentWriteIOValue;

  /**
   * Agent端操作系统磁盘读取IO值
   */
  private String agentSysReadIOValue;

  /**
   * Agent端操作系统磁盘写入IO值
   */
  private String agentSysWriteIOValue;

  /**
   * Agent转发流量速率值
   */
  private String agentFlowValue;

  /**
   * Agent的IP
   */
  private String agentIp;

}
