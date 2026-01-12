package com.dbappsecurity.aas.module.notification.send.mail;

import cn.hutool.extra.mail.MailException;
import cn.hutool.json.JSONUtil;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.notification.entity.config.MailConfig;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.NotificationStatusEnum;
import com.dbappsecurity.aas.module.notification.send.DisableSendException;
import com.dbappsecurity.aas.module.notification.send.INotificationChannel;
import com.dbappsecurity.aas.module.notification.entity.config.NotificationRuleConfig;
import com.google.common.util.concurrent.RateLimiter;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 邮件发送器
 *
 * @author stream.shen
 * @ClassName MailSendService.java
 * @createTime 2022/7/13 17:36:00
 */
@Slf4j
@Service
public class MailChannel implements INotificationChannel {

  /**
   * 速度限制器：1分钟内最多发送20条，即1秒内允许发送0.3333条
   */
  private final RateLimiter rateLimiter = RateLimiter.create(20 / 60d);

  private final MailSender mailSender;

  public MailChannel(MailSender mailSender) {
    this.mailSender = mailSender;
  }

  @Override
  public String getSupportChannel() {
    return MailConfig.CONFIG_GROUP;
  }

  @Override
  public List<NotificationLog> buildLogAlarm(AlarmLogEvent alarmLogEvent,
      NotificationRuleConfig ruleNotification) {
    return ruleNotification.getMailNotificationConfig().stream().map(el -> {
      String mailBody = alarmLogEvent.replaceTemplate(el.getMailBodyTemplate());
      String mailSubject = alarmLogEvent.replaceTemplate(el.getMailSubjectTemplate());
      return new NotificationLog().setNotificationChannel(this.getSupportChannel())
          .setNotificationSource(
              "policyId-" + alarmLogEvent.getPolicyId() + " policyClass-" + alarmLogEvent.getPolicyClass())
          .setNotificationPriority(alarmLogEvent.getAlarmLevel()).setNotificationCreateTime(LocalDateTime.now())
          .setMessageReceiver(el.getMailTo()).setNotificationSendStatus(NotificationStatusEnum.QUEUING)
          .setNotificationContent(new MailNotificationContent(mailBody, mailSubject).toString());
    }).collect(Collectors.toList());
  }

  @Override
  public void send(NotificationLog notificationLog) {
    if (rateLimiter.tryAcquire()) {
      try {
        String mailResult = mailSender.send(notificationLog);
        log.debug("邮件发送成功，返回结果为：{}", mailResult);
        setMailSendResult(notificationLog, "sendSuccess", null, null, mailResult);
      } catch (MailException e) {
        log.warn("邮件发送异常-邮件错误", e);
        setMailSendResult(notificationLog, "mailError", e, null, null);
      } catch (IllegalArgumentException e) {
        log.warn("邮件发送异常-参数错误", e);
        setMailSendResult(notificationLog, "parameterError", e, null, null);
      } catch (DisableSendException e) {
        log.warn("邮件发送异常-未开启发送", e);
        setMailSendResult(notificationLog, "sendDisable", e, null, null);
      } catch (Exception e) {
        log.warn("邮件发送异常-未知异常", e);
        setMailSendResult(notificationLog, "unknownError", e, null, null);
      }
    } else {
      log.info("触发限流，暂不发送");
    }
  }

  /**
   * 设置邮件发送结果到告警通知日志对象
   *
   * @param notificationLog 告警通知日志对象
   * @param flag            标识位
   * @param e               异常对象
   * @param resDetail       请求详情
   * @param reqDetail       响应详情
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/7/14 14:07
   */
  private void setMailSendResult(NotificationLog notificationLog, String flag, Exception e, String reqDetail,
      String resDetail) {
    switch (flag) {
      case "sendSuccess": {
        notificationLog.setNotificationRequestDetail("").setNotificationSendResult("邮件发送成功")
            .setNotificationResponseDetail("邮件发送结果：" + resDetail)
            .setNotificationSendStatus(NotificationStatusEnum.SUCCESS);
      }
      break;
      case "sendDisable": {
        notificationLog.setNotificationRequestDetail("").setNotificationSendResult("邮箱配置未开启，暂不发送")
            .setNotificationResponseDetail("邮箱配置未开启，暂不发送").setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "parameterError": {
        notificationLog.setNotificationRequestDetail("参数异常：" + Arrays.toString(e.getStackTrace()))
            .setNotificationSendResult("").setNotificationResponseDetail("")
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "unknownError": {
        notificationLog.setNotificationRequestDetail("").setNotificationSendResult("未知异常")
            .setNotificationResponseDetail("未知异常：" + Arrays.toString(e.getStackTrace()))
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "mailError": {
        notificationLog.setNotificationRequestDetail("").setNotificationSendResult("邮件发送异常")
            .setNotificationResponseDetail("邮件发送异常：" + Arrays.toString(e.getStackTrace()))
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      default:
        log.warn("设置邮件发送结果错误，未知结果设置选项{}", flag);
    }
  }

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class MailNotificationContent {

    /**
     * 邮件正文
     */
    private String mailBody;
    /**
     * 邮件标题
     */
    private String mailSubject;

    public static MailNotificationContent getThis(String json) {
      if (JSONUtil.isTypeJSON(json)) {
        return JSONUtil.toBean(json, MailNotificationContent.class);
      } else {
        return new MailNotificationContent();
      }
    }

    @Override
    public String toString() {
      return JSONUtil.toJsonStr(this);
    }
  }

}
