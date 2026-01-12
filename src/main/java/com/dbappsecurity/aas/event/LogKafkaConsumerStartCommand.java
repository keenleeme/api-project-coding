package com.dbappsecurity.aas.event;

import java.util.EventObject;

/**
 * 日志kafka消费者启动命令
 *
 * @author spike.wang
 * @ClassName LogKafkaConsumerStartCommand.java
 * @createTime 2023/5/17 15:57:00
 */
public class LogKafkaConsumerStartCommand extends EventObject {

  /**
   * Constructs a prototypical Event.
   *
   * @param source the object on which the Event initially occurred
   *
   * @throws IllegalArgumentException if source is null
   */
  public LogKafkaConsumerStartCommand(Object source) {
    super(source);
  }
}
