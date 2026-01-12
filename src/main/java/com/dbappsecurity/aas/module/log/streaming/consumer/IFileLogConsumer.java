package com.dbappsecurity.aas.module.log.streaming.consumer;

import com.dbappsecurity.aas.module.log.streaming.event.FileLogEvent;

/**
 * 文件日志消费者抽象接口
 *
 * @author spike.wang
 * @ClassName IFileLogConsumer.java
 * @createTime 2022/5/17 9:38:00
 */
public interface IFileLogConsumer extends ILogConsumer {

  /**
   * 处理文件日志
   *
   * @param fileLogEvent 文件日志
   *
   * @author spike.wang
   * @date 2022/5/26 15:59
   */
  void acceptFileLog(FileLogEvent fileLogEvent);


}
