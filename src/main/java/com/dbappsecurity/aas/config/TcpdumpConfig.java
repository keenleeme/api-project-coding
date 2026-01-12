package com.dbappsecurity.aas.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * tcpdump抓包配置
 *
 * @author yunke.cao
 * @ClassName TcpdumpConfig.java
 * @createTime 2025/9/24 17:36:00
 */
@Data
@ConfigurationProperties(prefix = "app.tcpdump")
public class TcpdumpConfig {

  /**
   * 并发数
   */
  private Integer concurrency;
  /**
   * 抓包文件保存路径
   */
  private String tcpdumpFilePath;
  /**
   * tcpdump启动脚本路径
   */
  private String tcpdumpRunSh;
  /**
   * 清理过期文件任务cron
   */
  private String clearExpiredFilesCron;
  /**
   * 文件保留时长
   */
  private Integer fileRetentionDuration;
  /**
   * 最大抓包时长(秒)
   */
  private Integer maxCaptureDuration;
  /**
   * 最大抓包文件大小(MB)
   */
  private Integer maxCaptureFileSize;
}
