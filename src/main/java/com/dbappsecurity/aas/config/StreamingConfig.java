package com.dbappsecurity.aas.config;

import java.time.Duration;
import lombok.Data;

/**
 * 日志流处理调度相关配置
 *
 * @author spike.wang
 * @ClassName StreamingConfig.java
 * @createTime 2022/5/27 20:35:00
 */
@Data
public class StreamingConfig {

  /**
   * 日志流处理缓存队列的大小（自动向下取整为2的整数倍）
   */
  private Integer logQueueSize;

  /**
   * 审计日志流处理线程数量
   */
  private Integer auditConsumerThreadCount;

  /**
   * 告警日志流处理线程数量
   */
  private Integer alarmConsumerThreadCount;

  /**
   * 文件日志流处理线程数量
   */
  private Integer fileConsumerThreadCount;

  /**
   * 日志流单个消费者消费时间过长的警告阈值
   */
  private Duration executionWarnTime;

}
