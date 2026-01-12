package com.dbappsecurity.aas.module.notification.send.noop;

import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.NotificationStatusEnum;
import com.dbappsecurity.aas.module.notification.send.INotificationChannel;
import com.dbappsecurity.aas.module.notification.entity.config.NotificationRuleConfig;
import com.google.common.util.concurrent.RateLimiter;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 没有任何动作的发送器（模拟）
 *
 * @author spike.wang
 * @ClassName NoopSendService.java
 * @createTime 2022/7/12 15:56:00
 */
@Slf4j
@Service
public class NoopChannel implements INotificationChannel {

  /**
   * 速度限制器：1分钟内最多发送20条，即1秒内允许发送0.3333条
   */
  private final RateLimiter rateLimiter = RateLimiter.create(20 / 60d);

  @Override
  public String getSupportChannel() {
    return "noop";
  }

  @Override
  public List<NotificationLog> buildLogAlarm(AlarmLogEvent alarmLogEvent,
      NotificationRuleConfig ruleNotification) {
    //从响应规则中获取自己需要的发送配置
    // List<MailActionConfig> mailActionConfig = actionRule.getActionRuleNotification().getMailActionConfig();
    String alarmTemplate = "尊敬的老板，您的员工IP${sip}正在泄露您的数据";
    String alarmBody = alarmLogEvent.replaceTemplate(alarmTemplate);
    NotificationLog notificationLog = new NotificationLog()
        .setNotificationChannel(this.getSupportChannel())
        .setNotificationSource(
            "policyId-" + alarmLogEvent.getPolicyId() + " policyClass-" + alarmLogEvent.getPolicyClass())
        .setNotificationPriority(0)
        .setNotificationCreateTime(LocalDateTime.now())
        .setMessageReceiver("从响应规则中获取到的接收人，多个用逗号隔开")
        .setNotificationSendStatus(NotificationStatusEnum.QUEUING)
        .setNotificationContent("{\"noopContent\":  " + alarmBody + "}");

    return Collections.singletonList(notificationLog);
  }


  @Override
  public void send(NotificationLog notificationLog) {
    if (rateLimiter.tryAcquire()) {
      log.info("模拟发送，接收人：{}，消息内容：{}", notificationLog.getMessageReceiver(), notificationLog.getNotificationContent());
      notificationLog.setNotificationRequestDetail("{\"action\": \"noop\"}")
          .setNotificationSendResult("发送成功（无动作）")
          .setNotificationResponseDetail("")
          .setNotificationSendStatus(NotificationStatusEnum.SUCCESS);
    } else {
      log.info("触发限流，暂不发送");
    }
  }
}
