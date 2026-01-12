package com.dbappsecurity.aas.module.pcap.config;

import lombok.Data;

/**
 * PCAP配置类
 *
 * @author claude
 * @createTime 2025/9/22 9:56:00
 */
@Data
public class PcapConfig {

  /**
   * PCAP文件存储路径
   */
  private String path;

  /**
   * PCAP包重放并发数量
   */
  private Integer multipleThreadSize;

  /**
   * PCAP包文件总量上限(GB)
   */
  private Long pcapFileMaxCapacityGb;

  /**
   * PCAP放包速度(单位为Mbps)
   */
  @Deprecated
  private Integer replaySpeed;

  /**
   * 客户端到服务器流量输出接口
   */
  @Deprecated
  private String intf1;
}