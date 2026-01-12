package com.dbappsecurity.aas.module.log.streaming.consumer;

import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;

/**
 * 告警日志事件消费者抽象接口
 *
 * @author spike.wang
 * @ClassName IAlarmLogEvent.java
 * @createTime 2022/5/17 9:38:00
 */
public interface IAlarmLogConsumer extends ILogConsumer {

  /**
   * 处理告警日志
   *
   * @param alarmLogEvent 告警日志
   *
   * @author spike.wang
   * @date 2022/5/26 15:59
   */
  void acceptAlarmLog(AlarmLogEvent alarmLogEvent);


}
