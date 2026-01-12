package com.dbappsecurity.aas.module.log.alarm;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.dbappsecurity.aas.module.log.streaming.LogConsumerOrderTag;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAlarmLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.notification.entity.config.DingtalkConfig;
import com.dbappsecurity.aas.module.notification.entity.config.MailConfig;
import com.dbappsecurity.aas.module.notification.entity.config.NotificationRuleConfig;
import com.dbappsecurity.aas.module.notification.entity.config.SmsConfig;
import com.dbappsecurity.aas.module.notification.send.NotificationBuildService;
import com.dbappsecurity.aas.module.notification.service.NotificationConfigService;
import com.dbappsecurity.aas.module.notification.service.NotificationGroupService;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

/**
 * 日志告警通知
 *
 * @author spike.wang
 * @ClassName LogAlarmNotificationService.java
 * @createTime 2022/7/13 16:47:00
 */
@Slf4j
@Service
@LogTopicType({"log.alarm.enriched"})
@Order(LogConsumerOrderTag.ALARM_LOG_NOTIFICATION)
public class LogAlarmNotificationService implements IAlarmLogConsumer {

  private final NotificationBuildService notificationBuildService;

  private final NotificationGroupService notificationGroupService;

  private final NotificationConfigService notificationConfigService;

  public LogAlarmNotificationService(NotificationBuildService notificationBuildService,
      NotificationGroupService notificationGroupService, NotificationConfigService notificationConfigService) {
    this.notificationBuildService = notificationBuildService;
    this.notificationGroupService = notificationGroupService;
    this.notificationConfigService = notificationConfigService;
  }

  @Override
  public void acceptAlarmLog(AlarmLogEvent alarmLogEvent) {
    // 判断是否为AI研判已排除脆弱性风险，如果是，则不再推送
    if (alarmLogEvent.getAiInterpretationExcluded() != null &&
        alarmLogEvent.getAiInterpretationExcluded()) {
      return;
    }
    String policyId = alarmLogEvent.getPolicyId();
    PolicyClassEnum policyClass = alarmLogEvent.getPolicyClass();
    if (CharSequenceUtil.isBlank(policyId) || ObjectUtil.isNull(policyClass)) {
      log.warn("告警日志策略id和策略类型数据异常。告警日志ID-{}，策略ID-{}，策略类型-{}", alarmLogEvent.getAlarmId(), policyId, policyClass);
    }
    NotificationRuleConfig notificationRuleConfig = notificationGroupService.getNotificationRuleConfigByPolicy(policyId,policyClass);
    this.triggerNotification(alarmLogEvent, notificationRuleConfig);
  }

  /**
   * 触发通知
   *
   * @param alarmLogEvent 告警日志
   *
   * @author spike.wang
   * @date 2022/7/14 14:54
   */
  private void triggerNotification(AlarmLogEvent alarmLogEvent, NotificationRuleConfig notification) {
    try {
      if (this.isNeedBuildSms(notification)) {
        this.notificationBuildService.buildAndSaveLogAlarmNotification(alarmLogEvent, notification, "sms");
      }
      if (this.isNeedBuildMail(notification)) {
        this.notificationBuildService.buildAndSaveLogAlarmNotification(alarmLogEvent, notification, "mail");
      }
      if (this.isNeedBuildDingtalk(notification)) {
        this.notificationBuildService.buildAndSaveLogAlarmNotification(alarmLogEvent, notification, "dingtalk");
      }
    } catch (Exception e) {
      log.warn("告警通知消息生成失败", e);
    }
  }

  private boolean isNeedBuildSms(NotificationRuleConfig notification){
    SmsConfig smsConfig = this.notificationConfigService.getSmsConfig();
    return 1 == smsConfig.getSmsEnable() && CollectionUtil.isNotEmpty(notification.getSmsNotificationConfig());
  }

  private boolean isNeedBuildMail(NotificationRuleConfig notification){
    MailConfig mailConfig = this.notificationConfigService.getMailConfig();
    return 1 == mailConfig.getMailEnable() && CollectionUtil.isNotEmpty(notification.getMailNotificationConfig());
  }

  private boolean isNeedBuildDingtalk(NotificationRuleConfig notification){
    DingtalkConfig dingtalkConfig = this.notificationConfigService.getDingtalkConfig();
    return 1 == dingtalkConfig.getDingtalkEnable() && CollectionUtil.isNotEmpty(notification.getDingtalkNotificationConfig());
  }

}