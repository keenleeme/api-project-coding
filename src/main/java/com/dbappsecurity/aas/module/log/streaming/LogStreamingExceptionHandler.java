package com.dbappsecurity.aas.module.log.streaming;

import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.lmax.disruptor.ExceptionHandler;
import java.lang.Thread.UncaughtExceptionHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * 日志流处理中的异常统一处理器
 *
 * @author spike.wang
 * @ClassName LogStreamingExceptionHandler.java
 * @createTime 2022/5/16 15:47:00
 */
@Slf4j
public class LogStreamingExceptionHandler implements UncaughtExceptionHandler,
    ExceptionHandler<AbstractLogEvent> {

  /**
   * 单例
   */
  private static LogStreamingExceptionHandler instance;

  /**
   * 获取异常处理器的单例
   *
   * @return com.dbappsecurity.aas.module.log.streaming.LogStreamingExceptionHandler 异常处理器的单例
   *
   * @author spike.wang
   * @date 2022/5/26 17:02
   */
  public static synchronized LogStreamingExceptionHandler getInstance() {
    if (instance == null) {
      instance = new LogStreamingExceptionHandler();
    }

    return instance;
  }

  @Override
  public void uncaughtException(Thread t, Throwable e) {
    log.info("{}线程处理时出现未知异常", Thread.currentThread().getName(), e);
  }

  @Override
  public void handleEventException(Throwable ex, long sequence, AbstractLogEvent event) {
    log.warn("日志流处理时出现异常，日志类型：{}，日志ID：{}", event.getLogType(), event.getId());
  }

  @Override
  public void handleOnStartException(Throwable ex) {
    log.warn("Disruptor启动异常", ex);
  }

  @Override
  public void handleOnShutdownException(Throwable ex) {
    log.warn("Disruptor关闭异常", ex);
  }

}
