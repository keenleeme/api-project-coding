package com.dbappsecurity.aas.module.notification.send.dingtalk;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.notification.entity.config.DingtalkConfig;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.NotificationStatusEnum;
import com.dbappsecurity.aas.module.notification.send.INotificationChannel;
import com.dbappsecurity.aas.module.notification.entity.config.NotificationRuleConfig;
import com.google.common.util.concurrent.RateLimiter;
import com.taobao.api.ApiException;
import com.taobao.api.TaobaoResponse;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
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
 * 钉消息发送器
 *
 * @author stream.shen
 * @ClassName DingSendService.java
 * @createTime 2022/7/13 16:47:00
 */
@Slf4j
@Service
public class DingChannel implements INotificationChannel {


  /**
   * 速度限制器：1分钟内最多发送20条，即1秒内允许发送0.3333条
   */
  private final RateLimiter rateLimiter = RateLimiter.create(20 / 60d);

  private final DingSender dingSender;

  public DingChannel(DingSender dingSender) {
    this.dingSender = dingSender;
  }

  @Override
  public String getSupportChannel() {
    return DingtalkConfig.CONFIG_GROUP;
  }

  @Override
  public List<NotificationLog> buildLogAlarm(AlarmLogEvent alarmLogEvent,
      NotificationRuleConfig ruleNotification) {
    return ruleNotification.getDingtalkNotificationConfig().stream().map(el -> {
      String dingTalkContent = alarmLogEvent.replaceTemplate(el.getDingtalkTemplate());
      return new NotificationLog().setNotificationChannel(this.getSupportChannel()).setNotificationSource(
              "policyId-" + alarmLogEvent.getPolicyId() + " policyClass-" + alarmLogEvent.getPolicyClass())
          .setNotificationPriority(alarmLogEvent.getAlarmLevel()).setNotificationCreateTime(LocalDateTime.now())
          .setMessageReceiver(el.getDingtalkTo()).setNotificationSendStatus(NotificationStatusEnum.QUEUING)
          .setNotificationContent(new DingChannelContent(dingTalkContent).toString());
    }).collect(Collectors.toList());
  }

  @Override
  public void send(NotificationLog notificationLog) {
    if (rateLimiter.tryAcquire()) {
      try {
        TaobaoResponse response = dingSender.send(notificationLog);
        log.debug("钉钉发送成功，响应结果为：{}", response);
        if (!CharSequenceUtil.equals(response.getErrorCode(), "0")) {
          setDingSendResult(notificationLog, "sendFail", null, JSONUtil.toJsonStr(response));
        } else {
          setDingSendResult(notificationLog, "sendSuccess", null, JSONUtil.toJsonStr(response));
        }
      } catch (ApiException e) {
        log.warn("钉钉发送异常-API异常", e);
        setDingSendResult(notificationLog, "apiError", e, null);
      } catch (IllegalArgumentException e) {
        log.warn("钉钉发送异常-参数错误", e);
        setDingSendResult(notificationLog, "parameterError", e, null);
      } catch (NoSuchAlgorithmException | InvalidKeyException e) {
        log.warn("钉钉发送异常-机器人加密签名生成错误", e);
        setDingSendResult(notificationLog, "signError", e, null);
      } catch (Exception e) {
        log.warn("钉钉发送异常-未知错误", e);
        setDingSendResult(notificationLog, "unknownError", e, null);
      }
    } else {
      log.info("触发限流，暂不发送");
    }
  }

  /**
   * 设置钉钉发送结果都告警通知日志对象
   *
   * @param notificationLog 告警通知日志对象
   * @param flag            标识位
   * @param e               异常对象
   * @param resDetail       响应详情
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/7/15 15:34
   */
  private void setDingSendResult(NotificationLog notificationLog, String flag, Exception e, String resDetail) {
    switch (flag) {
      case "sendSuccess": {
        notificationLog.setNotificationSendResult("钉钉发送成功").setNotificationResponseDetail("钉钉发送结果：" + resDetail)
            .setNotificationSendStatus(NotificationStatusEnum.SUCCESS);
      }
      break;
      case "sendFail": {
        notificationLog.setNotificationSendResult("钉钉发送成功，返回结果失败").setNotificationResponseDetail("钉钉发送结果：" + resDetail)
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "sendDisable": {
        notificationLog.setNotificationSendResult("钉钉配置未开启，暂不发送").setNotificationResponseDetail("钉钉配置未开启，暂不发送")
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "parameterError": {
        notificationLog.setNotificationSendResult("")
            .setNotificationResponseDetail("参数异常：" + Arrays.toString(e.getStackTrace()))
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "unknownError": {
        notificationLog.setNotificationSendResult("未知异常")
            .setNotificationResponseDetail("未知异常：" + Arrays.toString(e.getStackTrace()))
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "apiError": {
        notificationLog.setNotificationSendResult("钉钉发送异常，来自钉钉SDK")
            .setNotificationResponseDetail("钉钉发送异常：" + Arrays.toString(e.getStackTrace()))
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      case "signError": {
        notificationLog.setNotificationSendResult("钉钉发送异常，加密机器人签名错误")
            .setNotificationResponseDetail("钉钉发送异常：" + Arrays.toString(e.getStackTrace()))
            .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      }
      break;
      default:
        log.warn("设置钉钉发送结果错误，未知结果设置选项：{}", flag);
    }
  }

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class DingChannelContent {

    /**
     * 钉消息内容
     */
    private String dingTalkContent;

    public static DingChannelContent getThis(String json) {
      if (JSONUtil.isTypeJSON(json)) {
        return JSONUtil.toBean(json, DingChannelContent.class);
      } else {
        return new DingChannelContent();
      }
    }

    @Override
    public String toString() {
      return JSONUtil.toJsonStr(this);
    }
  }

}
