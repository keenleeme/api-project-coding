package com.dbappsecurity.aas.module.notification.send.sms;

import cn.hutool.json.JSONUtil;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.NotificationStatusEnum;
import com.dbappsecurity.aas.module.notification.entity.config.SmsConfig;
import com.dbappsecurity.aas.module.notification.send.INotificationChannel;
import com.dbappsecurity.aas.module.notification.send.sms.HttpSendSms.HttpSendResult;
import com.dbappsecurity.aas.module.notification.entity.config.NotificationRuleConfig;
import com.google.common.util.concurrent.RateLimiter;
import java.sql.SQLException;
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
 * 短信发送器
 *
 * @author stream.shen
 * @ClassName SmsSendService.java
 * @createTime 2022/7/13 17:36:00
 */
@Slf4j
@Service
public class SmsChannel implements INotificationChannel {

  /**
   * 速度限制器：1分钟内最多发送20条，即1秒内允许发送0.3333条
   */
  private final RateLimiter rateLimiter = RateLimiter.create(20 / 60d);

  private final SmsSender smsSender;

  public SmsChannel(SmsSender smsSender) {
    this.smsSender = smsSender;
  }

  @Override
  public String getSupportChannel() {
    return SmsConfig.CONFIG_GROUP;
  }

  @Override
  public List<NotificationLog> buildLogAlarm(AlarmLogEvent alarmLogEvent,
      NotificationRuleConfig ruleNotification) {
    return ruleNotification.getSmsNotificationConfig().stream().map(el -> {
      String smsContent = alarmLogEvent.replaceTemplate(el.getSmsTemplate());
      return new NotificationLog().setNotificationChannel(this.getSupportChannel())
          .setNotificationSource(
              "policyId-" + alarmLogEvent.getPolicyId() + " policyClass-" + alarmLogEvent.getPolicyClass())
          .setNotificationPriority(alarmLogEvent.getAlarmLevel()).setNotificationCreateTime(LocalDateTime.now())
          .setMessageReceiver(el.getSmsTo()).setNotificationSendStatus(NotificationStatusEnum.QUEUING)
          .setNotificationContent(new SmsNotificationContent(smsContent).toString());
    }).collect(Collectors.toList());
  }

  @Override
  public void send(NotificationLog notificationLog) {
    if (rateLimiter.tryAcquire()) {
      try {
        Object result = smsSender.send(notificationLog);
        if (result instanceof HttpSendResult) {
          HttpSendResult sendResult = (HttpSendResult) result;
          if (sendResult.isSuccess()) {
            setSmsSendResult(notificationLog, "sendSuccess", null, sendResult.getRes(), sendResult.getRes());
          } else {
            setSmsSendResult(notificationLog, "sendFail", null, sendResult.getRes(), sendResult.getRes());
          }
        } else {
          setSmsSendResult(notificationLog, "sendSuccess", null, null, String.valueOf(result));
        }
      } catch (ClassNotFoundException e) {
        log.warn("短信发送异常-可能是数据库驱动缺失", e);
        setSmsSendResult(notificationLog, "classNotFind", e, "类无法找到异常：数据库依赖缺失", null);
      } catch (SQLException e) {
        log.warn("短信发送异常-数据库SQL错误", e);
        setSmsSendResult(notificationLog, "sqlError", e, "SQL异常", null);
      } catch (IllegalArgumentException e) {
        log.warn("短信发送异常-参数错误", e);
        setSmsSendResult(notificationLog, "parameterError", e, "参数错误", null);
      } catch (Exception e) {
        log.warn("短信发送异常-未知错误");
        setSmsSendResult(notificationLog, "unknownError", e, "未知错误", null);
      }
    } else {
      log.info("触发限流，暂不发送");
    }
  }

  /**
   * 设置短信发送结果到告警通知对象
   *
   * @param notificationLog 告警通知日志对象
   * @param flag            标识位
   * @param e               异常对象
   * @param req             请求详情
   * @param res             响应详情
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/7/15 16:22
   */
  private void setSmsSendResult(NotificationLog notificationLog, String flag, Exception e, String req, String res) {
    switch (flag) {
      case "sendSuccess": {
        notificationLog.setNotificationRequestDetail(req).setNotificationSendResult("短信发送成功")
            .setNotificationResponseDetail(res).setNotificationSendStatus(NotificationStatusEnum.SUCCESS);
      }
      break;
      case "sendFail": {
        notificationLog.setNotificationRequestDetail(req).setNotificationSendResult("短信发送失败")
            .setNotificationResponseDetail(res).setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "sendDisable": {
        notificationLog.setNotificationRequestDetail("短信配置未开启，暂不发送").setNotificationSendResult("")
            .setNotificationResponseDetail("").setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "parameterError": {
        notificationLog.setNotificationRequestDetail("参数异常：" + Arrays.toString(e.getStackTrace()))
            .setNotificationSendResult("").setNotificationResponseDetail("")
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "unknownError|classNotFind|sqlError": {
        notificationLog.setNotificationRequestDetail(req).setNotificationSendResult("未知异常")
            .setNotificationResponseDetail("未知异常：" + Arrays.toString(e.getStackTrace()))
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      default:
        log.warn("设置短信发送结果错误，未知结果设置选项：{}", flag);
    }
  }

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class SmsNotificationContent {

    /**
     * 短信内容
     */
    private String smsContent;

    public static SmsNotificationContent getThis(String json) {
      if (JSONUtil.isTypeJSON(json)) {
        return JSONUtil.toBean(json, SmsNotificationContent.class);
      } else {
        return new SmsNotificationContent();
      }
    }

    @Override
    public String toString() {
      return JSONUtil.toJsonStr(this);
    }
  }
}
