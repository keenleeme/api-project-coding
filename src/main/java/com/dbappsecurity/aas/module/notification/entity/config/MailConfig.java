package com.dbappsecurity.aas.module.notification.entity.config;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import org.hibernate.validator.constraints.Range;

/**
 * 邮件配置
 *
 * @author ning.liu
 * @ClassName MailConfig.java
 * @createTime 2022/7/12 17:00:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class MailConfig implements Serializable {

  public static final String CONFIG_GROUP = "mail";
  /**
   * 邮箱配置是否启用
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "mailEnable")
  private Integer mailEnable;

  /**
   * 邮箱服务器地址
   */
  @NotEmpty(message = "邮件服务器地址不能为空")
  @SystemConfigField(group = CONFIG_GROUP, key = "mailServerHost")
  private String mailServerHost;

  /**
   * 邮箱服务器端口
   */
  @NotNull(message = "邮件服务器端口不能为null")
  @SystemConfigField(group = CONFIG_GROUP, key = "mailServerPort")
  private Integer mailServerPort;

  /**
   * 发件人邮箱
   */
  @NotEmpty(message = "邮件发件人邮箱不能为空")
  @SystemConfigField(group = CONFIG_GROUP, key = "mailFrom")
  private String mailFrom;

  /**
   * 邮箱开启SMTP认证
   */
  @NotNull(message = "邮箱开启SMTP认证必须设置")
  @Range(min = 0, max = 1,message = "邮箱开启SMTP认证只能为 0-关闭 或 1-开启")
  @SystemConfigField(group = CONFIG_GROUP, key = "mailSmtpAuth")
  private Integer mailSmtpAuth;

  /**
   * 邮箱用户名
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "mailAuthUsername")
  private String mailAuthUsername;

  /**
   * 邮箱密码
   */
  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @SystemConfigField(group = CONFIG_GROUP, key = "mailAuthPassword", ignoreNullUpdate = true, encrypt = true)
  private String mailAuthPassword;

  /**
   * 邮箱是否开启SSL加密
   */
  @NotNull(message = "邮箱是否开启SSL加密必须设置")
  @Range(min = 0, max = 1,message = "邮箱是否开启SSL加密只能为 0-关闭 或 1-开启")
  @SystemConfigField(group = CONFIG_GROUP, key = "mailSSLEnable")
  private Integer mailSSLEnable;

  /**
   * 消息编码
   */
  @NotEmpty(message = "消息编码不能为空")
  @SystemConfigField(group = CONFIG_GROUP, key = "messageEncode")
  private String messageEncode;

  /**
   * 邮箱是否开启Starttls加密
   */
  @NotNull(message = "邮箱是否开启Starttls加密必须设置")
  @Range(min = 0, max = 1,message = "邮箱是否开启Starttls加密只能为 0-关闭 或 1-开启")
  @SystemConfigField(group = CONFIG_GROUP, key = "mailStarttlsEnable")
  private Integer mailStarttlsEnable;


}
