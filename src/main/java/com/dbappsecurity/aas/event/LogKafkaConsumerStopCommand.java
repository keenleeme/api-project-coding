package com.dbappsecurity.aas.event;

import java.util.EventObject;

/**
 * 日志kafka消费者停止命令
 *
 * TODO 梳理所有停止命令，删掉
 *
 * @author spike.wang
 * @ClassName LogKafkaConsumerStopCommand.java
 * @createTime 2023/5/17 15:57:00
 */
public class LogKafkaConsumerStopCommand extends EventObject {

  /**
   * Constructs a prototypical Event.
   *
   * @param source the object on which the Event initially occurred
   *
   * @throws IllegalArgumentException if source is null
   */
  public LogKafkaConsumerStopCommand(Object source) {
    super(source);
  }
}
