package com.dbappsecurity.aas.module.aidsc.delivery;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 数据安全管控平台HTTP请求发送配置对象(application.yml配置文件)
 *
 * @author stream.shen
 * @ClassName AidesYmlConfig.java
 * @createTime 2022/9/3 17:41:00
 */
@Data
public class AidscYmlConfig {

  /**
   * Kafka连通性测试指令模板-kafka连通性
   */
  private String kafkaConnectTestCommandTemplateKafkaBroker;

  /**
   * Kafka连通性测试指令模板-kafka主题连通性
   */
  private String kafkaConnectTestCommandTemplateKafkaTopicProducer;

  private String kafkaConnectTestCommandTemplateKafkaTopicConsumer;

  /**
   * Kafka联通失败关键字集合
   */
  private List<String> kafkaConnectKafkaBrokerFailedKeyWords;

  /**
   * Kafka主题联通失败关键字集合
   */
  private List<String> kafkaConnectKafkaTopicFailedKeyWords;

  /**
   * kafka连通性测试主题集合
   */
  private List<String> kafkaConnectTestKafkaTopics;

  /**
   * kafka连通性测试加载等待时间
   */
  private Duration kafkaConnectTestLoadTime;

  /**
   * kafka连通性你测试接收数据等待时间
   */
  private Duration kafkaConnectReceiveTime;

  /**
   * Aidsc kafka生产者属性
   */
  private Map<String, String> kafka;

  /**
   * Aidsc API资产外送
   */
  private AidscYmlDeliveryConfig resApiDelivery;

  /**
   * Aidsc APP资产外送
   */
  private AidscYmlDeliveryConfig resAppDelivery;

  /**
   * 审计日志外送配置
   */
  private AidscYmlDeliveryConfig auditLogDelivery;

  /**
   * 告警日志外送配置
   */
  private AidscYmlDeliveryConfig alarmLogDelivery;

}
