package com.dbappsecurity.aas.module.pcap.entity;

import lombok.Data;

/**
 * PCAP重放指令参数配置类
 *
 * @author stream.shen
 * @ClassName PcapAnalysisCommandConfig.java
 * @createTime 2025/9/18 20:10:00
 */
@Data
public class PcapAnalysisCommandConfig {

  /**
   * 重放倍率
   */
  private Double multiplier = 0D;

  /**
   * 重放速率 mbps
   */
  private Double mbps = 0D;

}
