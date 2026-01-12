package com.dbappsecurity.aas.config;

import java.time.Duration;
import java.util.Map;
import lombok.Data;

/**
 * 日志外送相关配置
 *
 * @author spike.wang
 * @ClassName LogDeliveryConfig.java
 * @createTime 2022/5/27 20:37:00
 */
@Data
public class LogDeliveryConfig {

  /**
   * kafka 生产者属性
   */
  private Map<String, String> kafka;

  /**
   *syslog客户端配置
   */
  private SyslogAppConfig syslog;

  /**
   * 单个接收端连续多少次超时后，开始屏蔽后续发往此接收端的日志
   */
  private Integer timeoutTimesBeforeBlock;

  /**
   * 当发生超时之后，多长时间内不再往此接收端发送日志
   */
  private Duration blockDurationAfterTimeout;

  /**
   * syslog客户端配置
   */
  @Data
  public static class SyslogAppConfig {

    /**
     * TCP连接池大小
     */
    private Integer tcpPoolSize;

  }


}
