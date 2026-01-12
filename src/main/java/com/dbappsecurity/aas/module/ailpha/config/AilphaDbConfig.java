package com.dbappsecurity.aas.module.ailpha.config;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

/**
 * 数据安全管控平台HTTP请求发送配置对象(system_config表)
 *
 * @author stream.shen
 * @ClassName ailphaConfig.java
 * @createTime 2022/9/3 16:55:00
 */
@Slf4j
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class AilphaDbConfig implements Serializable {

  public static final String CONFIG_GROUP = "ailpha";

  /**
   * 对接Ailpha平台是否启用 0-不启用 1-启用
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "ailphaEnable")
  private Integer ailphaEnable;

  /**
   * 告警日志推送Kafka配置地址
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "ailphaAlarmKafkaAddress")
  private String ailphaAlarmKafkaAddress;
  /**
   * 告警日志推送Kafka配置topic
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "ailphaAlarmKafkaTopic")
  private String ailphaAlarmKafkaTopic;
  /**
   * 告警日志推送Kafka 加密方式
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "ailphaAlarmKafkaCompressionType")
  private String ailphaAlarmKafkaCompressionType;
  /**
   * 审计日志推送Kafka配置地址
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "ailphaAuditKafkaAddress")
  private String ailphaAuditKafkaAddress;
  /**
   * 审计日志推送Kafka配置topic
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "ailphaAuditKafkaTopic")
  private String ailphaAuditKafkaTopic;
  /**
   * 审计日志推送Kafka 加密方式
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "ailphaAuditKafkaCompressionType")
  private String ailphaAuditKafkaCompressionType;
}
