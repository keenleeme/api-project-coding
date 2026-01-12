package com.dbappsecurity.aas.module.notification.entity.config;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import com.dbappsecurity.aas.module.notification.serializer.HttpSmsHeadersDeserializer;
import com.dbappsecurity.aas.module.notification.serializer.HttpSmsHeadersSerializer;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 短信配置
 *
 * @author ning.liu
 * @ClassName SmsConfig.java
 * @createTime 2022/7/12 17:00:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class SmsConfig implements Serializable {

  public static final String CONFIG_GROUP = "sms";
  /**
   * 短信通知是否启用
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "smsEnable")
  private Integer smsEnable;

  /**
   * 短信发送渠道 database-数据库
   */
  @NotBlank(message = "短信发送渠道只能为 database 或 http")
  @Pattern(regexp = "^(database|http)$", message = "短信发送渠道只能为 database 或 http")
  @SystemConfigField(group = CONFIG_GROUP, key = "smsChannel")
  private String smsChannel;

  /**
   * HTTP短信调用URL
   */
  @SystemConfigField(group =CONFIG_GROUP, key = "httpSmsURL")
  private String httpSmsURL;

  /**
   * HTTP短信请求方法
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "httpSmsMethod")
  private String httpSmsMethod;

  /**
   * HTTP短信请求头
   */
  @JsonDeserialize(using = HttpSmsHeadersDeserializer.class)
  @JsonSerialize(using = HttpSmsHeadersSerializer.class)
  @SystemConfigField(group = CONFIG_GROUP, key = "httpSmsHeaders")
  private String httpSmsHeaders;

  /**
   * HTTP短信请求体
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "httpSmsBody")
  private String httpSmsBody;

  /**
   * 数据库短信数据库类型
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "dbSmsDbType")
  private String dbSmsDbType;

  /**
   * 数据库短信数据库IP
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "dbSmsHost")
  private String dbSmsHost;

  /**
   * 数据库短信数据库端口
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "dbSmsPort")
  private String dbSmsPort;

  /**
   * 数据库短信数据库名称/SID
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "dbSmsDbName")
  private String dbSmsDbName;

  /**
   * 数据库短信用户名
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "dbSmsUsername")
  private String dbSmsUsername;

  /**
   * 数据库短信密码
   */
  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @SystemConfigField(group = CONFIG_GROUP, key = "dbSmsPassword", ignoreNullUpdate = true, encrypt = true)
  private String dbSmsPassword;

  /**
   * 数据库短信SQL语句
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "dbSmsSql")
  private String dbSmsSql;

  /**
   * 消息编码
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "messageEncode")
  private String messageEncode;

}
