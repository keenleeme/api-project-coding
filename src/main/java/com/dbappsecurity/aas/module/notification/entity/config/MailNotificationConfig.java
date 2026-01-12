package com.dbappsecurity.aas.module.notification.entity.config;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 邮件通知配置
 *
 * @author spike.wang
 * @ClassName MailActionConfig.java
 * @createTime 2022/7/13 15:29:00
 */
@Data
@Accessors(chain = true)
public class MailNotificationConfig implements Serializable {

  /**
   * 收件人邮箱
   */
  private String mailTo;

  /**
   * 邮件主题模板
   */
  private String mailSubjectTemplate;

  /**
   * 邮件正文模板
   */
  private String mailBodyTemplate;

}