package com.dbappsecurity.aas.module.log.streaming;

import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.StreamingConfig;
import com.dbappsecurity.aas.event.LogKafkaConsumerStartCommand;
import com.dbappsecurity.aas.event.LogKafkaConsumerStopCommand;
import com.dbappsecurity.aas.module.log.streaming.disruptor.DisruptorBuilder;
import com.dbappsecurity.aas.module.log.streaming.disruptor.handler.AlarmLogHandler;
import com.dbappsecurity.aas.module.log.streaming.disruptor.handler.AuditLogHandler;
import com.dbappsecurity.aas.module.log.streaming.disruptor.handler.EnrichedAlarmLogHandler;
import com.dbappsecurity.aas.module.log.streaming.disruptor.handler.EnrichedAuditLogHandler;
import com.dbappsecurity.aas.module.log.streaming.disruptor.handler.FileLogHandler;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.FileLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.LogEventTranslator;
import com.dbappsecurity.aas.module.log.streaming.event.LogTypeEnum;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 日志流处理主入口
 *
 * @author spike.wang
 * @ClassName LogStreamingMain.java
 * @createTime 2022/5/13 15:09:00
 */
@Slf4j
@Component
public class LogStreamingMain {

  /**
   * 流处理的配置信息
   */
  private final StreamingConfig streamingConfig;

  /**
   * 审计日志Disruptor处理器
   */
  private final AuditLogHandler auditLogHandler;

  /**
   * 富化的审计日志Disruptor处理器
   */
  private final EnrichedAuditLogHandler enrichedAuditLogHandler;

  /**
   * 告警日志Disruptor处理器
   */
  private final AlarmLogHandler alarmLogHandler;

  /**
   * 富化的告警日志Disruptor处理器
   */
  private final EnrichedAlarmLogHandler enrichedAlarmLogHandler;

  /**
   * 文件日志Disruptor处理器
   */
  private final FileLogHandler fileLogHandler;

  /**
   * 日志事件翻译器，把外界输入的内容翻译成日志事件
   */
  private final LogEventTranslator logEventTranslator;

  /**
   * 审计日志的Disruptor
   */
  private Disruptor<AuditLogEvent> auditLogDisruptor;

  /**
   * 富化的审计日志的Disruptor
   */
  private Disruptor<AuditLogEvent> enrichedAuditLogDisruptor;

  /**
   * 告警日志的Disruptor
   */
  private Disruptor<AlarmLogEvent> alarmLogDisruptor;

  /**
   * 富化的告警日志的Disruptor
   */
  private Disruptor<AlarmLogEvent> enrichedAlarmLogDisruptor;

  /**
   * 文件日志的Disruptor
   */
  private Disruptor<FileLogEvent> fileLogDisruptor;

  /**
   * 审计日志速度计数器
   */
  private final AtomicLong auditLogSpeedCounter;

  /**
   * 富化的审计日志速度计数器
   */
  private final AtomicLong enrichedAuditLogSpeedCounter;

  /**
   * 告警日志速度计数器
   */
  private final AtomicLong alarmLogSpeedCounter;

  /**
   * 富化的告警日志速度计数器
   */
  private final AtomicLong enrichedAlarmLogSpeedCounter;

  /**
   * 文件日志速度计数器
   */
  private final AtomicLong fileLogSpeedCounter;

  /**
   * 上次打印速度的时间
   */
  private final AtomicLong lastSpeedPrintTime;


  public LogStreamingMain(AppConfig appConfig,
      AuditLogHandler auditLogHandler,
      EnrichedAuditLogHandler enrichedAuditLogHandler,
      AlarmLogHandler alarmLogHandler,
      EnrichedAlarmLogHandler enrichedAlarmLogHandler,
      FileLogHandler fileLogHandler,
      LogEventTranslator logEventTranslator) {
    this.streamingConfig = appConfig.getStreaming();
    this.auditLogHandler = auditLogHandler;
    this.enrichedAuditLogHandler = enrichedAuditLogHandler;
    this.alarmLogHandler = alarmLogHandler;
    this.enrichedAlarmLogHandler = enrichedAlarmLogHandler;
    this.fileLogHandler = fileLogHandler;

    this.logEventTranslator = logEventTranslator;

    this.auditLogSpeedCounter = new AtomicLong(0L);
    this.enrichedAuditLogSpeedCounter = new AtomicLong(0L);
    this.alarmLogSpeedCounter = new AtomicLong(0L);
    this.enrichedAlarmLogSpeedCounter = new AtomicLong(0L);
    this.fileLogSpeedCounter = new AtomicLong(0L);

    this.lastSpeedPrintTime = new AtomicLong(System.currentTimeMillis());
  }

  /**
   * 接收审计日志数据
   *
   * @param auditLogJsonBytes 外界传入的审计日志byte数组
   *
   * @author spike.wang
   * @date 2022/5/26 17:06
   */
  void acceptAuditLog(byte[] auditLogJsonBytes) {
    this.publishLogData(this.auditLogDisruptor, auditLogJsonBytes);
  }

  /**
   * 接收富化的审计日志数据
   *
   * @param auditLogJsonBytes 外界传入的审计日志byte数组
   *
   * @author spike.wang
   * @date 2022/5/26 17:06
   */
  void acceptEnrichedAuditLog(byte[] auditLogJsonBytes) {
    this.publishLogData(this.enrichedAuditLogDisruptor, auditLogJsonBytes);
  }

  /**
   * 接收告警日志数据
   *
   * @param alarmLogJsonBytes 外界传入的告警日志byte数组
   *
   * @author spike.wang
   * @date 2022/5/26 17:09
   */
  void acceptAlarmLog(byte[] alarmLogJsonBytes) {
    this.publishLogData(this.alarmLogDisruptor, alarmLogJsonBytes);
  }

  /**
   * 接收告警日志数据
   *
   * @param alarmLogJsonBytes 外界传入的告警日志byte数组
   *
   * @author spike.wang
   * @date 2022/5/26 17:09
   */
  void acceptEnrichedAlarmLog(byte[] alarmLogJsonBytes) {
    this.publishLogData(this.enrichedAlarmLogDisruptor, alarmLogJsonBytes);
  }

  /**
   * 接收文件日志数据
   *
   * @param fileLogJsonBytes 外界传入的文件日志byte数组
   *
   * @author spike.wang
   * @date 2022/5/26 17:09
   */
  void acceptFileLog(byte[] fileLogJsonBytes) {
    this.publishLogData(this.fileLogDisruptor, fileLogJsonBytes);
  }

  /**
   * 接收并发布日志事件
   *
   * @param disruptor    要发布到的Disruptor
   * @param logDataBytes 外界输入的日志数据byte数组
   *
   * @author spike.wang
   * @date 2022/5/26 17:12
   */
  private <T extends AbstractLogEvent> void publishLogData(Disruptor<T> disruptor, byte[] logDataBytes) {
    if (ArrayUtils.isEmpty(logDataBytes)) {
      //一般不可能，但为了安全，这里加一层校验
      return;
    }
    //发布事件
    RingBuffer<T> ringBuffer = disruptor.getRingBuffer();
    ringBuffer.publishEvent(this.logEventTranslator::translateLog, logDataBytes);
  }

  /**
   * 启动日志流处理主逻辑
   *
   * @author spike.wang
   * @date 2022/5/26 17:14
   */
  @Order(EventListenerOrders.START_KAFKA)
  @EventListener(classes = {ApplicationStartedEvent.class, LogKafkaConsumerStartCommand.class})
  public void start() {

    Integer logQueueSize = this.streamingConfig.getLogQueueSize();

    this.auditLogHandler.setCounter(this.auditLogSpeedCounter);
    //构建审计日志的Disruptor
    this.auditLogDisruptor = new DisruptorBuilder<AuditLogEvent>()
        .setLogType(LogTypeEnum.AUDIT)
        .setThreadNamePrefix("audit-log")
        .setEventFactory(AuditLogEvent::new)
        .setLogHandler(this.auditLogHandler)
        .setHandlerCount(this.streamingConfig.getAuditConsumerThreadCount())
        .setQueueSize(logQueueSize)
        .build();

    this.enrichedAuditLogHandler.setCounter(this.enrichedAuditLogSpeedCounter);
    this.enrichedAuditLogDisruptor = new DisruptorBuilder<AuditLogEvent>()
        .setLogType(LogTypeEnum.ENRICHED_AUDIT)
        .setThreadNamePrefix("enriched-audit-log")
        .setEventFactory(AuditLogEvent::new)
        .setLogHandler(this.enrichedAuditLogHandler)
        .setHandlerCount(this.streamingConfig.getAuditConsumerThreadCount())
        .setQueueSize(logQueueSize)
        .build();

    this.alarmLogHandler.setCounter(this.alarmLogSpeedCounter);
    this.alarmLogDisruptor = new DisruptorBuilder<AlarmLogEvent>()
        .setLogType(LogTypeEnum.ALARM)
        .setThreadNamePrefix("alarm-log")
        .setEventFactory(AlarmLogEvent::new)
        .setLogHandler(this.alarmLogHandler)
        .setHandlerCount(this.streamingConfig.getAlarmConsumerThreadCount())
        .setQueueSize(logQueueSize)
        .build();

    this.enrichedAlarmLogHandler.setCounter(this.enrichedAlarmLogSpeedCounter);
    this.enrichedAlarmLogDisruptor = new DisruptorBuilder<AlarmLogEvent>()
        .setLogType(LogTypeEnum.ENRICHED_ALARM)
        .setThreadNamePrefix("enriched-alarm-log")
        .setEventFactory(AlarmLogEvent::new)
        .setLogHandler(this.enrichedAlarmLogHandler)
        .setHandlerCount(this.streamingConfig.getAlarmConsumerThreadCount())
        .setQueueSize(logQueueSize)
        .build();

    this.fileLogHandler.setCounter(this.fileLogSpeedCounter);
    this.fileLogDisruptor = new DisruptorBuilder<FileLogEvent>()
        .setLogType(LogTypeEnum.FILE)
        .setThreadNamePrefix("file-log")
        .setEventFactory(FileLogEvent::new)
        .setLogHandler(this.fileLogHandler)
        .setHandlerCount(this.streamingConfig.getFileConsumerThreadCount())
        .setQueueSize(logQueueSize)
        .build();

    //三个Disruptor全部启动
    this.auditLogDisruptor.start();
    this.enrichedAuditLogDisruptor.start();
    this.alarmLogDisruptor.start();
    this.enrichedAlarmLogDisruptor.start();
    this.fileLogDisruptor.start();
  }

  /**
   * 程序关闭时，停止所有的Disruptor，此处主要目的是等待消费逻辑处理完成
   *
   * @author spike.wang
   * @date 2022/5/26 17:20
   */
  @Order(EventListenerOrders.CLOSE_DISRUPTOR)
  @EventListener(classes = {ContextClosedEvent.class, LogKafkaConsumerStopCommand.class})
  public void stop() {
    this.enrichedAlarmLogDisruptor.shutdown();
    this.alarmLogDisruptor.shutdown();
    this.fileLogDisruptor.shutdown();
    this.enrichedAuditLogDisruptor.shutdown();
    this.auditLogDisruptor.shutdown();
  }


  /**
   * 输出日志消费速度
   *
   * @author spike.wang
   * @date 2023/4/6 13:51
   */
  @Scheduled(fixedDelay = 60, initialDelay = 60, timeUnit = TimeUnit.SECONDS)
  public void logSpeed() {
    long now = System.currentTimeMillis();
    long lastTime = this.lastSpeedPrintTime.getAndSet(now);

    long auditCount = this.auditLogSpeedCounter.getAndSet(0);
    long enrichedAuditCount = this.enrichedAuditLogSpeedCounter.getAndSet(0);
    long alarmCount = this.alarmLogSpeedCounter.getAndSet(0);
    long enrichedAlarmCount = this.enrichedAlarmLogSpeedCounter.getAndSet(0);
    long fileCount = this.fileLogSpeedCounter.getAndSet(0);

    long durationMs = now - lastTime;

    Duration countDuration = Duration.ofMillis(durationMs);

    String auditSpeed = this.calculateSpeed(auditCount, countDuration);
    String enrichedAuditSpeed = this.calculateSpeed(enrichedAuditCount, countDuration);
    String alarmSpeed = this.calculateSpeed(alarmCount, countDuration);
    String enrichedAlarmSpeed = this.calculateSpeed(enrichedAlarmCount, countDuration);
    String fileSpeed = this.calculateSpeed(fileCount, countDuration);

    log.info("上个" + countDuration.toSeconds() + "秒内平均处理速度："
        + "审计日志 {}/s, 告警日志 {}/s, 文件日志 {}/s, 富化的审计日志 {}/s, 富化的告警日志 {}/s", auditSpeed, alarmSpeed, fileSpeed, enrichedAuditSpeed, enrichedAlarmSpeed);
  }


  /**
   * 根据数量和时间范围计算速度
   *
   * @param count    处理数量
   * @param duration 处理时间范围
   *
   * @return java.lang.String 速度字符串，格式化到小数点后两位
   *
   * @author spike.wang
   * @date 2023/4/6 14:32
   */
  private String calculateSpeed(long count, Duration duration) {
    if (duration.isZero()) {
      return "0";
    }

    long secondsPart = duration.toSeconds();
    int msPart = duration.toMillisPart();
    //速度打印不需要很高的精度，快速计算即可
    double fullTime = secondsPart + msPart / 1000d;
    //计算平均每秒的速度，速度打印不需要很高的精度，快速计算即可
    double countPerMs = count / fullTime;

    return String.format("%.2f", countPerMs);
  }

}
