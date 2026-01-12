package com.dbappsecurity.aas.module.notification.send;

import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.config.NotificationRuleConfig;
import java.util.List;

/**
 * 通知渠道抽象接口
 *
 * @author spike.wang
 * @ClassName INotificationChannel.java
 * @createTime 2022/7/11 21:06:00
 */
public interface INotificationChannel {

  /**
   * 获取支持的发送通道名称
   *
   * @return java.lang.String 支持的发送通道名称
   *
   * @author spike.wang
   * @date 2022/7/11 21:11
   */
  String getSupportChannel();


  /**
   * 执行响应规则，构建日志告警通知
   *
   * @param alarmLogEvent 告警日志事件
   * @param ruleNotification    要执行的配置下规则
   *
   * @return java.util.List<com.dbappsecurity.aas.module.notification.entity.NotificationLog>
   * 根据告警日志和响应规则生成的通知列表
   *
   * @author spike.wang
   * @date 2022/7/14 11:06
   */
  List<NotificationLog> buildLogAlarm(AlarmLogEvent alarmLogEvent, NotificationRuleConfig ruleNotification);

  /**
   * 发送通知
   *
   * @param notificationLog 待发送的通知日志
   *
   * @author spike.wang
   * @date 2022/7/11 21:12
   */
  void send(NotificationLog notificationLog);


}
