package com.dbappsecurity.aas.module.notification.entity.config;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 钉钉配置-传输对象
 *
 * @author ning.liu
 * @ClassName DingtalkConfig.java
 * @createTime 2022/7/12 17:00:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class DingtalkConfig implements Serializable {

  public static final String CONFIG_GROUP = "dingtalk";
  /**
   * 钉钉配置是否启用
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "dingtalkEnable")
  private Integer dingtalkEnable;

  /**
   * 钉钉通知渠道,webhook、corpMessage
   */
  @Pattern(regexp ="^(corpMessage|webhook)$",message = "钉钉消息发送渠道只能为 webhook-机器人通知 或 corpMessage-工作通知")
  @SystemConfigField(group = CONFIG_GROUP, key = "dingtalkChannel")
  private String dingtalkChannel;

  /**
   * 钉钉机器人webhook地址
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "dingtalkWebhookURL")
  private String dingtalkWebhook;

  /**
   * 钉钉机器人密钥
   */
  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @SystemConfigField(group = CONFIG_GROUP, key = "dingtalkWebhookSecret", ignoreNullUpdate = true, encrypt = true)
  private String dingtalkWebhookSecret;

  /**
   * 钉钉工作通知的应用key
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "dingtalkAppKey")
  private String dingtalkAppKey;

  /**
   * 钉钉工作通知的应用密钥
   */
  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @SystemConfigField(group = CONFIG_GROUP, key = "dingtalkAppSecret", ignoreNullUpdate = true, encrypt = true)
  private String dingtalkAppSecret;

  /**
   * 钉钉工作通知的应用ID
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "dingtalkAppAgent")
  private String dingtalkAppAgent;


}
