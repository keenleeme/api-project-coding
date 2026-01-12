package com.dbappsecurity.aas.module.aidsc.delivery;

import java.time.Duration;
import java.util.Map;
import lombok.Data;

/**
 * Aidsc外送配置类
 *
 * @author stream.shen
 * @ClassName AidscYmlDeliveryConfig.java
 * @createTime 2024/7/4 14:17:00
 */
@Data
public class AidscYmlDeliveryConfig {

  /**
   * 是否启用外送
   */
  private boolean enable = true;

  /**
   * 外送kafka数据模板文件路径
   */
  private String kafkaDataTemplateFilePath;

  /**
   * 外送kafka主题
   */
  private String kafkaTopic;

  /**
   * Aidsc kafka生产者属性
   */
  private Map<String, String> kafka;

  /**
   * 外送异常次数
   */
  private Integer exceptionTimes = 3;

  /**
   * 外送异常屏蔽时间
   */
  private Duration blockDuration = Duration.ofMinutes(5);

  /**
   * 外送数据模板文件路径
   */
  private String dataTemplatePath;

  /**
   * 外送sql模板文件路径
   */
  private String sqlTemplatePath;

  /**
   * 任务线程数量
   */
  private Integer taskThreadNum = 3;

  /**
   * 任务队列容量上限
   */
  private Integer taskQueueCapacity = 10000;

}
