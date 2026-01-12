package com.dbappsecurity.aas.module.notification.send;

import cn.hutool.core.collection.CollUtil;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.service.NotificationLogService;
import com.dbappsecurity.aas.module.notification.entity.config.NotificationRuleConfig;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 通知构建生成服务
 *
 * @author spike.wang
 * @ClassName NotificationBuildService.java
 * @createTime 2022/7/14 14:07:00
 */
@Slf4j
@Service
public class NotificationBuildService {

  private final NotificationLogService notificationLogService;

  /**
   * 每一种发送服务支持的发送渠道的对应关系，key为发送渠道字符串，value为通知服务实例
   */
  private final Map<String, INotificationChannel> serviceSupportChannelMapping;


  public NotificationBuildService(NotificationLogService notificationLogService,
      List<INotificationChannel> sendServices) {
    this.notificationLogService = notificationLogService;
    this.serviceSupportChannelMapping = sendServices.stream()
        .collect(Collectors.toMap(INotificationChannel::getSupportChannel, Function.identity()));
  }

  /**
   * 生成通知消息并入库
   *
   * @param alarmLogEvent 告警日志
   * @param ruleNotification    触发的通知配置
   * @param action        触发的响应动作
   *
   * @author spike.wang
   * @date 2022/7/14 14:56
   */
  public void buildAndSaveLogAlarmNotification(AlarmLogEvent alarmLogEvent, NotificationRuleConfig ruleNotification, String action) {
    INotificationChannel notificationChannel = this.serviceSupportChannelMapping.get(action);
    if (notificationChannel == null) {
      log.warn("响应规则中的动作" + action + "找不到对应的发送渠道，已忽略此动作");
      return;
    }

    List<NotificationLog> notificationLogs = notificationChannel.buildLogAlarm(alarmLogEvent, ruleNotification);
    log.debug("已生成日志告警通知：{}", notificationLogs);
    if (CollUtil.isNotEmpty(notificationLogs)) {
      this.notificationLogService.saveBatch(notificationLogs);
      log.debug("日志告警通知已入库");
      //随便发送一条通知实体出去，唤醒通知发送逻辑
      EventPublisher.publishEvent(notificationLogs.get(0));
    }
  }


}
