package com.dbappsecurity.aas.module.notification.entity.config;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 通知配置汇总实体
 *
 * @author spike.wang
 * @ClassName ActionRuleNotification.java
 * @createTime 2022/7/13 15:22:00
 */
@Data
@Accessors(chain = true)
public class NotificationRuleConfig implements Serializable {


  /**
   * 邮件响应动作配置
   */
  private List<MailNotificationConfig> mailNotificationConfig;

  /**
   * 钉钉响应动作配置
   */
  private List<DingtalkNotificationConfig> dingtalkNotificationConfig;

  /**
   * 短信响应动作配置
   */
  private List<SmsNotificationConfig> smsNotificationConfig;

  public NotificationRuleConfig() {
    this.mailNotificationConfig = Collections.emptyList();
    this.dingtalkNotificationConfig = Collections.emptyList();
    this.smsNotificationConfig = Collections.emptyList();
  }
}
