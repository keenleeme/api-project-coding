package com.dbappsecurity.aas.module.notification.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.notification.entity.config.MailConfig;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author stream.shen
 * @ClassName MailBO.java
 * @createTime 2022/7/14 22:08:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class MailBO extends MailConfig {

  /**
   * 收件人邮箱(英文逗号隔开)
   */
  @CommaList
  private String mailTo;

  /**
   * 邮件主题
   */
  @NotEmpty(message = "邮件主题不能为空")
  private String mailSubject;

  /**
   * 邮件内容
   */
  @NotEmpty(message = "邮件内容不能为空")
  private String mailBody;

}
