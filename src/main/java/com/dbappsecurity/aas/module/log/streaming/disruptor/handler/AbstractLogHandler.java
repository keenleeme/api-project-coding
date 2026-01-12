package com.dbappsecurity.aas.module.log.streaming.disruptor.handler;

import com.dbappsecurity.aas.module.log.streaming.consumer.ILogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.LogTypeEnum;
import com.lmax.disruptor.EventHandler;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * 日志事件处理器抽象
 *
 * @author spike.wang
 * @ClassName AbstractLogHandler.java
 * @createTime 2022/5/19 22:30:00
 */
@Slf4j
public abstract class AbstractLogHandler<T extends AbstractLogEvent, U extends ILogConsumer>{

  /**
   * 日志消费者列表
   */
  protected final List<U> logConsumers;

  /**
   * 日志消费者消费耗时阈值，超过此阈值会输出警告
   */
  private final long consumerExecutionWarnMs;

  /**
   * 计数器，用于统计处理的日志数量，计算速度
   */
  @Setter
  private AtomicLong counter;


  protected AbstractLogHandler(
      List<U> logConsumers, Duration consumerExecutionWarnTime) {
    this.logConsumers = logConsumers;
    this.consumerExecutionWarnMs = consumerExecutionWarnTime.toMillis();
  }


  public EventHandler<T>[] buildEventHandlers(int totalHandlerCount){
    EventHandler<T>[] resultArray = new EventHandler[totalHandlerCount];
    for (int i = 0; i < totalHandlerCount; i++) {
      resultArray[i] = new HandlerWithIndex(totalHandlerCount, i);
    }

    return resultArray;
  }


  public void onEvent(T event) {
    if (!event.isEventAvailable()) {
      //反序列化失败的对象，直接忽略
      return;
    }

    //日志是否开启了trace级别，下面循环里面判断时无需多次trace级别判断
    boolean traceEnabled = log.isTraceEnabled();
    for (U logConsumer : this.logConsumers) {
      //日志类型
      LogTypeEnum logTypeEnum = event.getLogType();
      //单个消费者的开始时间
      long startTime = System.currentTimeMillis();
      try {
        //调用日志消费者，消费此条日志
        this.acceptLog(logConsumer, event);
      } catch (Exception e) {
        log.warn("{}流处理失败", logTypeEnum, e);
      }
      //单个消费者消费结束时间
      long endTime = System.currentTimeMillis();
      //此消费者的执行耗时
      long executeTime = endTime - startTime;

      if (executeTime >= this.consumerExecutionWarnMs) {
        //执行耗时超过了阈值，输出警告：耗时过长
        log.warn("{}消费者{}处理单条日志耗时过长：{}ms", logTypeEnum, logConsumer.getClass().getSimpleName(),
            executeTime);
      } else if (traceEnabled) {
        //执行耗时没超过阈值，仅仅trace级别输出耗时，用于排查问题
        //getClass().getSimpleName()有开销，所以这里只有trace开启的时候才调用
        log.debug("{}消费者{}处理日志耗时{}ms", logTypeEnum, logConsumer.getClass().getSimpleName(), executeTime);
      }
    }
    this.counter.incrementAndGet();
    //消费完成，清理日志中的事件内容，释放内存
    event.clear();
  }

  /**
   * 处理单条日志
   *
   * @param consumer 日志消费者
   * @param logEvent 日志内容
   *
   * @author spike.wang
   * @date 2022/5/26 17:01
   */
  protected abstract void acceptLog(U consumer, T logEvent);


  private class HandlerWithIndex implements EventHandler<T> {

    /**
     * 此日志总共多少个处理器
     */
    private final int handlerCount;

    /**
     * 当前处理器索引（从0开始）
     */
    private final int thisHandlerIndex;


    private HandlerWithIndex(int handlerCount, int thisHandlerIndex) {
      this.handlerCount = handlerCount;
      this.thisHandlerIndex = thisHandlerIndex;
    }

    @Override
    public void onEvent(T event, long sequence, boolean endOfBatch) {
      //新版本的Disruptor中没有了WorkerPool，所以只能用同一个组中多个消费者来模拟多线程的WorkerPool，多个线程都会处理到同一条日志
      //sequence一定线性增长且步长为1
      if ((sequence % this.handlerCount) != this.thisHandlerIndex) {
        return;
      }

      AbstractLogHandler.this.onEvent(event);
    }
  }

}
