package com.dbappsecurity.aas.module.log.streaming.disruptor;

import cn.hutool.core.io.unit.DataSize;
import cn.hutool.core.io.unit.DataSizeUtil;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.system.SystemUtil;
import com.dbappsecurity.aas.boot.ServiceEnvironmentProperties;
import com.dbappsecurity.aas.module.log.streaming.LogKafkaListener;
import com.dbappsecurity.aas.module.log.streaming.LogStreamingExceptionHandler;
import com.dbappsecurity.aas.module.log.streaming.disruptor.handler.AbstractLogHandler;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.LogTypeEnum;
import com.lmax.disruptor.BlockingWaitStrategy;
import com.lmax.disruptor.EventFactory;
import com.lmax.disruptor.EventHandler;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import java.lang.Thread.UncaughtExceptionHandler;
import java.util.concurrent.ThreadFactory;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * Disruptor构建器
 *
 * @author spike.wang
 * @ClassName DisruptorBuilder.java
 * @createTime 2022/5/26 17:57:00
 */
@Slf4j
@Setter
@Getter
@Accessors(chain = true)
public class DisruptorBuilder<T extends AbstractLogEvent> {

  /**
   * 事件对象构建工厂
   */
  private EventFactory<T> eventFactory;

  /**
   * 消费线程名称前缀
   */
  private String threadNamePrefix;

  /**
   * 事件队列长度
   */
  private Integer queueSize;

  /**
   * 事件处理器对象
   */
  private AbstractLogHandler logHandler;

  /**
   * 事件处理器线程个数
   */
  private int handlerCount;

  /**
   * 日志类型
   */
  private LogTypeEnum logType;


  /**
   * 构建Disruptor
   *
   * @return com.lmax.disruptor.dsl.Disruptor<T> 构建出的Disruptor对象
   *
   * @author spike.wang
   * @date 2022/5/26 19:10
   */
  public Disruptor<T> build() {
    //生产者类型：全设置MULTI，虽然在单线程清空下性能不如SINGLE，但当前后面的业务处理速度较慢，还不至于卷到这里的调度
    ProducerType producerType = ProducerType.MULTI;

    //异常处理器
    LogStreamingExceptionHandler exceptionHandler = LogStreamingExceptionHandler.getInstance();

    //Disruptor消费线程的线程工厂
    ThreadFactory auditLogHandlerThreadFactory = this.buildThreadFactory(exceptionHandler);

    //缓存队列长度
    int logQueueSize = this.buildQueueSize();

    EventHandler<T>[] eventHandlers = this.buildHandlers();

    //构建Disruptor
    Disruptor<T> disruptor = new Disruptor<>(this.eventFactory, logQueueSize,
        auditLogHandlerThreadFactory, producerType, new BlockingWaitStrategy());
    disruptor.setDefaultExceptionHandler(exceptionHandler);
    disruptor.handleEventsWith(eventHandlers);

    log.info("{}Disruptor已构建，队列长度{}，消费者线程数{}", this.logType, logQueueSize, eventHandlers.length);

    return disruptor;
  }

  /**
   * 构建线程工厂
   *
   * @param uncaughtExceptionHandler 异常统一处理器
   *
   * @return java.util.concurrent.ThreadFactory 构建出的线程工厂
   *
   * @author spike.wang
   * @date 2022/5/26 19:12
   */
  private ThreadFactory buildThreadFactory(UncaughtExceptionHandler uncaughtExceptionHandler) {
    return new ThreadFactoryBuilder()
        .setNamePrefix(this.threadNamePrefix + "-event-handler-")
        .setDaemon(false)
        .setUncaughtExceptionHandler(uncaughtExceptionHandler)
        .build();
  }

  /**
   * 构建缓存队列长度数值
   *
   * @return int 构建出的缓存队列长度数值
   *
   * @author spike.wang
   * @date 2022/5/26 19:13
   */
  private int buildQueueSize() {
    //日志队列长度配置，大于0则取配置值，否则就自动推断
    Integer logQueueSize = this.queueSize;
    if (logQueueSize == null || logQueueSize <= 0) {
      logQueueSize = determineLogQueueSize();
    } else {
      logQueueSize = this.roundingSize(logQueueSize);
    }

    return logQueueSize;
  }


  /**
   * 自动JVM配置推断日志队列长度
   *
   * @return int 根据JVM配置自动推断出的日志队列长度
   *
   * @author spike.wang
   * @date 2022/5/26 17:27
   */
  private int determineLogQueueSize() {
    //JVM的最大内存配置
    long maxMemory = SystemUtil.getMaxMemory();
    //推断出的队列长度
    int determinedQueueSize;
    if (maxMemory <= DataSize.ofGigabytes(2L).toBytes()) {
      determinedQueueSize = 2048;
    } else if (maxMemory <= DataSize.ofGigabytes(4L).toBytes()) {
      determinedQueueSize = 4096;
    } else {
      determinedQueueSize = 8192;
    }
    log.info("日志流事件处理根据当前内存{}推断出队列长度{}", DataSizeUtil.format(maxMemory), determinedQueueSize);

    return determinedQueueSize;
  }

  /**
   * 把队列长度向下取整为2的整数次幂
   *
   * @param queueSize 队列长度原始值
   *
   * @return int 取整后的队列长度
   *
   * @author spike.wang
   * @date 2022/5/26 17:29
   */
  private int roundingSize(int queueSize) {
    if (Integer.bitCount(queueSize) != 1) {
      //一个正整数如果是2的整数次幂，则其二进制表示中，只有最高位是1，其他全是0，
      //反过来讲，如果一个正整数的二进制表示中并非只有1个1，那么这个数字一定不是2的整数次幂。
      //此时向下取整为2的整数次幂
      int roundInt = Integer.highestOneBit(queueSize);
      log.info("日志流事件处理缓存队列长度{}不是2的整数次幂，已向下转为2的整数次幂，结果为：{}", queueSize, roundInt);
      queueSize = roundInt;
    }

    return queueSize;
  }

  /**
   * 构建事件处理器数组
   *
   * @return com.lmax.disruptor.EventHandler<T>[]
   *
   * @author spike.wang
   * @date 2022/5/26 19:38
   */
  @SuppressWarnings("unchecked")
  private EventHandler<T>[] buildHandlers() {
    int handlerArrayLength = this.buildHandlerCount();

    return this.logHandler.buildEventHandlers(handlerArrayLength);
  }

  /**
   * 构建处理器数量
   *
   * @return int 构建出的处理器数量
   *
   * @author spike.wang
   * @date 2022/5/27 14:33
   */
  private int buildHandlerCount() {
    return this.handlerCount > 0 ? this.handlerCount : this.determineHandlerCount();
  }

  /**
   * 根据kafka中审计日志分区数自动推断处理线程数量
   *
   * @return int 推断出的处理器线程数量
   *
   * @author spike.wang
   * @date 2022/5/27 14:34
   */
  private int determineHandlerCount() {
    String auditLogPartitionCount = SpringUtil.getApplicationContext().getEnvironment()
        .getProperty(ServiceEnvironmentProperties.KAFKA_CONCURRENCY_PREFIX + LogKafkaListener.TOPIC_AUDIT_LOG_RAW, "1");

    return NumberUtil.parseInt(auditLogPartitionCount, 1);
  }

}
