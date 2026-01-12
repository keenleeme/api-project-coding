package com.dbappsecurity.aas.module.notification.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import java.util.List;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 发送邮件普通消息业务对象
 *
 * @author stream.shen
 * @ClassName MailNormalBO.java
 * @createTime 2022/9/27 15:42:00
 */
@Data
public class MailNormalBO {

  /**
   * 收件人邮箱(英文逗号隔开)
   */
  @NotEmpty(message = "收件人不能为空")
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

  /**
   * 通知消息来源
   */
  @NotEmpty(message = "通知消息来源不能为空")
  private String notificationSource;

  /**
   * 邮件附件列表
   */
  private List<MailAttachment> mailAttachmentList;

  @Data
  public static class MailAttachment {

    /**
     * 邮件附件名称
     */
    private String mailAttachmentName;
    /**
     * mailAttachmentPath
     */
    private String mailAttachmentPath;
  }

}
