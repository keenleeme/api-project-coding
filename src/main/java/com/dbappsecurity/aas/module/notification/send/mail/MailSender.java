package com.dbappsecurity.aas.module.notification.send.mail;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.mail.MailAccount;
import cn.hutool.extra.mail.MailUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.notification.entity.config.MailConfig;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.send.DisableSendException;
import com.dbappsecurity.aas.module.notification.send.mail.MailChannel.MailNotificationContent;
import com.dbappsecurity.aas.module.notification.service.NotificationConfigService;
import java.util.List;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 邮件发送
 *
 * @author stream.shen
 * @ClassName MailSender.java
 * @createTime 2022/7/14 10:01:00
 */
@Slf4j
@Data
@Component
public class MailSender {

  private final NotificationConfigService notificationConfigService;

  public MailSender(NotificationConfigService notificationConfigService) {
    this.notificationConfigService = notificationConfigService;
  }

  /**
   * 邮件发送
   *
   * @param notificationLog 告警通知日志对象
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/7/14 13:35
   */
  public String send(NotificationLog notificationLog) {
    return send(notificationLog, this.notificationConfigService.getMailConfig());
  }

  public String send(NotificationLog notificationLog, MailConfig mailConfig) {
    notificationLog.setNotificationRequestDetail(JSONUtil.toJsonStr(mailConfig));
    if (mailConfig.getMailEnable() == 0) {
      throw new DisableSendException("邮箱配置未开启，暂不发送");
    } else {
      if(CharSequenceUtil.isBlank(notificationLog.getMessageReceiver())){
        throw new IllegalArgumentException("消息接收人为空");
      }
      MailAccount mailAccount = getMailAccount(mailConfig);
      List<String> tos = CharSequenceUtil.split(notificationLog.getMessageReceiver(), StringPool.COMMA);
      MailNotificationContent content = MailNotificationContent.getThis(notificationLog.getNotificationContent());
      return MailUtil.send(mailAccount, tos, null, null, content.getMailSubject(), content.getMailBody(), true);
    }
  }

  public MailAccount getMailAccount(MailConfig mailConfig) {
    MailAccount mailAccount = new MailAccount()
        .setHost(mailConfig.getMailServerHost())
        .setPort(mailConfig.getMailServerPort())
        .setFrom(mailConfig.getMailFrom())
        .setAuth(mailConfig.getMailSmtpAuth() == 1)
        .setUser(mailConfig.getMailAuthUsername())
        .setPass(mailConfig.getMailAuthPassword())
        .setSslEnable(mailConfig.getMailSSLEnable() == 1)
        .setStarttlsEnable(mailConfig.getMailStarttlsEnable() == 1);
    mailAccount.setSslProtocols("TLSv1.3 TLSv1.2 TLSv1.1 TLSv1");
    return mailAccount;
  }

}
