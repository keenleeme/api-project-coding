package com.dbappsecurity.aas.module.log.streaming;

import cn.hutool.core.collection.CollUtil;
import com.dbappsecurity.aas.boot.ServiceEnvironmentProperties;
import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.dbappsecurity.aas.event.ApiCacheReadyEvent;
import com.dbappsecurity.aas.event.AppCacheReadyEvent;
import com.dbappsecurity.aas.event.LogKafkaConsumerStartCommand;
import com.dbappsecurity.aas.event.LogKafkaConsumerStopCommand;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * 日志的kafka监听器
 *
 * @author spike.wang
 * @ClassName LogKafkaListener.java
 * @createTime 2022/5/13 14:56:00
 */
@Slf4j
@Component
public class LogKafkaListener {

  /**
   * kafka主题：原始审计日志
   */
  public static final String TOPIC_AUDIT_LOG_RAW = "log.audit.raw";

  /**
   * kafka主题：富化审计日志
   */
  public static final String TOPIC_AUDIT_LOG_ENRICHED = "log.audit.enriched";

  /**
   * kafka主题：原始告警日志
   */
  public static final String TOPIC_ALARM_LOG_RAW = "log.alarm.raw";

  /**
   * kafka主题：富化告警日志
   */
  public static final String TOPIC_ALARM_LOG_ENRICHED = "log.alarm.enriched";

  /**
   * kafka主题：原始文件日志
   */
  public static final String TOPIC_FILE_LOG_RAW = "log.file.raw";

  private static final String CONSUMER_ID_AUDIT_LOG_RAW = "consumer-aas-service-" + TOPIC_AUDIT_LOG_RAW;

  private static final String CONSUMER_ID_ALARM_LOG_RAW = "consumer-aas-service-" + TOPIC_ALARM_LOG_RAW;

  private static final String CONSUMER_ID_FILE_LOG_RAW = "consumer-aas-service-" + TOPIC_FILE_LOG_RAW;

  private static final String CONSUMER_ID_AUDIT_LOG_ENRICHED = "consumer-aas-service-" + TOPIC_AUDIT_LOG_ENRICHED;

  private static final String CONSUMER_ID_ALARM_LOG_ENRICHED = "consumer-aas-service-" + TOPIC_ALARM_LOG_ENRICHED;

  /**
   * 日志流处理主入口，从kafka消费到的日志都投入到入口中
   */
  private final LogStreamingMain logStreamingMain;

  private final KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

  /**
   * 需要这些事件全部到齐之后才启动kafka listener，并把此Set。此Set置空之后代表启动逻辑已经结束
   */
  private Set<Class<?>> requiredEventClasses;

  /**
   * 当前已经收到的事件，等全部事件到齐之后启动kafka listener
   */
  private Set<Class<?>> receivedEventClasses;



  public LogKafkaListener(LogStreamingMain logStreamingMain,
      KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry) {
    this.logStreamingMain = logStreamingMain;
    this.kafkaListenerEndpointRegistry = kafkaListenerEndpointRegistry;
    this.requiredEventClasses = Set.of(ApiCacheReadyEvent.class, AppCacheReadyEvent.class);
    this.receivedEventClasses = HashSet.newHashSet(this.requiredEventClasses.size());
  }

  /**
   * 监听原始审计日志
   *
   * @param recordList     监听到的记录列表
   * @param acknowledgment kafka消费者Ack，用于提交消费偏移
   *
   * @author spike.wang
   * @date 2022/5/20 16:30
   */
  @KafkaListener(topics = TOPIC_AUDIT_LOG_RAW, id = CONSUMER_ID_AUDIT_LOG_RAW, autoStartup = "false", idIsGroup = false,
      concurrency = "${" + ServiceEnvironmentProperties.KAFKA_CONCURRENCY_PREFIX + TOPIC_AUDIT_LOG_RAW + ":1}",
      properties = {ConsumerConfig.GROUP_INSTANCE_ID_CONFIG + "=" + TOPIC_AUDIT_LOG_RAW,
          ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG
              + "=org.apache.kafka.common.serialization.ByteArrayDeserializer"})
  public void listenAuditLogRaw(List<ConsumerRecord<byte[], byte[]>> recordList, Acknowledgment acknowledgment) {
    if (CollUtil.isEmpty(recordList)) {
      return;
    }

    acknowledgment.acknowledge();

    for (ConsumerRecord<byte[], byte[]> consumerRecord : recordList) {
      try {
        this.logStreamingMain.acceptAuditLog(consumerRecord.value());
      } catch (Exception e) {
        log.warn("原始审计日志JSON数据消费失败", e);
      }
    }
  }

  /**
   * 监听原始告警日志
   *
   * @param recordList     监听到的记录列表
   * @param acknowledgment kafka消费者Ack，用于提交消费偏移
   *
   * @author spike.wang
   * @date 2022/5/20 16:30
   */
  @KafkaListener(topics = TOPIC_ALARM_LOG_RAW, id = CONSUMER_ID_ALARM_LOG_RAW, autoStartup = "false", idIsGroup = false,
      concurrency = "${" + ServiceEnvironmentProperties.KAFKA_CONCURRENCY_PREFIX + TOPIC_ALARM_LOG_RAW + ":1}",
      properties = {ConsumerConfig.GROUP_INSTANCE_ID_CONFIG + "=" + TOPIC_ALARM_LOG_RAW,
          ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG
              + "=org.apache.kafka.common.serialization.ByteArrayDeserializer"})
  public void listenAlarmLogRaw(List<ConsumerRecord<byte[], byte[]>> recordList, Acknowledgment acknowledgment) {
    if (CollUtil.isEmpty(recordList)) {
      return;
    }

    acknowledgment.acknowledge();

    for (ConsumerRecord<byte[], byte[]> consumerRecord : recordList) {
      try {
        this.logStreamingMain.acceptAlarmLog(consumerRecord.value());
      } catch (Exception e) {
        log.warn("原始告警日志JSON数据消费失败", e);
      }
    }
  }

  /**
   * 监听原始文件日志
   *
   * @param recordList     监听到的记录列表
   * @param acknowledgment kafka消费者Ack，用于提交消费偏移
   *
   * @author spike.wang
   * @date 2022/5/20 16:31
   */
  @KafkaListener(topics = TOPIC_FILE_LOG_RAW, id = CONSUMER_ID_FILE_LOG_RAW, autoStartup = "false", idIsGroup = false,
      concurrency = "${" + ServiceEnvironmentProperties.KAFKA_CONCURRENCY_PREFIX + TOPIC_FILE_LOG_RAW + ":1}",
      properties = {ConsumerConfig.GROUP_INSTANCE_ID_CONFIG + "=" + TOPIC_FILE_LOG_RAW,
          ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG
              + "=org.apache.kafka.common.serialization.ByteArrayDeserializer"})
  public void listenFileLogRaw(List<ConsumerRecord<byte[], byte[]>> recordList, Acknowledgment acknowledgment) {
    if (CollUtil.isEmpty(recordList)) {
      return;
    }

    acknowledgment.acknowledge();

    for (ConsumerRecord<byte[], byte[]> consumerRecord : recordList) {
      try {
        this.logStreamingMain.acceptFileLog(consumerRecord.value());
      } catch (Exception e) {
        log.warn("原始文件日志JSON数据消费失败", e);
      }
    }
  }

  /**
   * 监听富化审计日志
   *
   * @param recordList     监听到的记录列表
   * @param acknowledgment kafka消费者Ack，用于提交消费偏移
   *
   * @author spike.wang
   * @date 2022/5/20 16:30
   */
  @KafkaListener(topics = TOPIC_AUDIT_LOG_ENRICHED, id = CONSUMER_ID_AUDIT_LOG_ENRICHED, autoStartup = "false", idIsGroup = false,
      concurrency = "${" + ServiceEnvironmentProperties.KAFKA_CONCURRENCY_PREFIX + TOPIC_AUDIT_LOG_ENRICHED + ":1}",
      properties = {ConsumerConfig.GROUP_INSTANCE_ID_CONFIG + "=" + TOPIC_AUDIT_LOG_ENRICHED,
          ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG
          + "=org.apache.kafka.common.serialization.ByteArrayDeserializer"})
  public void listenAuditLogEnriched(List<ConsumerRecord<byte[], byte[]>> recordList, Acknowledgment acknowledgment) {
    if (CollUtil.isEmpty(recordList)) {
      return;
    }

    acknowledgment.acknowledge();

    for (ConsumerRecord<byte[], byte[]> consumerRecord : recordList) {
      try {
        this.logStreamingMain.acceptEnrichedAuditLog(consumerRecord.value());
      } catch (Exception e) {
        log.warn("富化审计日志JSON数据消费失败", e);
      }
    }
  }

  /**
   * 监听富化告警日志
   *
   * @param recordList     监听到的记录列表
   * @param acknowledgment kafka消费者Ack，用于提交消费偏移
   *
   * @author spike.wang
   * @date 2022/5/20 16:30
   */
  @KafkaListener(topics = TOPIC_ALARM_LOG_ENRICHED, id = CONSUMER_ID_ALARM_LOG_ENRICHED, autoStartup = "false", idIsGroup = false,
      concurrency = "${" + ServiceEnvironmentProperties.KAFKA_CONCURRENCY_PREFIX + TOPIC_ALARM_LOG_ENRICHED + ":1}",
      properties = {ConsumerConfig.GROUP_INSTANCE_ID_CONFIG + "=" + TOPIC_ALARM_LOG_ENRICHED,
          ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG
          + "=org.apache.kafka.common.serialization.ByteArrayDeserializer"})
  public void listenAlarmLog(List<ConsumerRecord<byte[], byte[]>> recordList, Acknowledgment acknowledgment) {
    if (CollUtil.isEmpty(recordList)) {
      return;
    }

    acknowledgment.acknowledge();

    for (ConsumerRecord<byte[], byte[]> consumerRecord : recordList) {
      try {
        this.logStreamingMain.acceptEnrichedAlarmLog(consumerRecord.value());
      } catch (Exception e) {
        log.warn("富化告警日志JSON数据消费失败", e);
      }
    }
  }

  @EventListener({ApiCacheReadyEvent.class, AppCacheReadyEvent.class})
  public synchronized void onCacheReady(Object event) {
    if (CollUtil.isEmpty(this.requiredEventClasses)) {
      //不再需要任何事件了，启动逻辑已经走过了，不再处理
      log.warn("日志kafka消费者在已经启动完成之后再次收到事件{}，已忽略", event.getClass().getSimpleName());
      return;
    }
    log.info("日志kafka消费者收到事件{}", event.getClass().getSimpleName());
    this.receivedEventClasses.add(event.getClass());
    if (this.receivedEventClasses.containsAll(this.requiredEventClasses)) {
      log.info("日志kafka消费者已收到全部缓存Ready事件，开始启动全部kafka消费者");
      this.start();
      //已无用，直接清理
      this.requiredEventClasses = null;
      this.receivedEventClasses = null;
    }
  }

  @EventListener(LogKafkaConsumerStartCommand.class)
  public void start() {
    log.info("正在启动日志kafka消费者");
    this.startListener(CONSUMER_ID_AUDIT_LOG_RAW);
    this.startListener(CONSUMER_ID_ALARM_LOG_RAW);
    this.startListener(CONSUMER_ID_FILE_LOG_RAW);
    this.startListener(CONSUMER_ID_AUDIT_LOG_ENRICHED);
    this.startListener(CONSUMER_ID_ALARM_LOG_ENRICHED);
    log.info("日志kafka消费者已启动");
  }


  @Order(EventListenerOrders.CLOSE_KAFKA)
  @EventListener({ContextClosedEvent.class, LogKafkaConsumerStopCommand.class})
  public void stop() {
    this.stopListener(CONSUMER_ID_AUDIT_LOG_RAW);
    this.stopListener(CONSUMER_ID_ALARM_LOG_RAW);
    this.stopListener(CONSUMER_ID_FILE_LOG_RAW);
    this.stopListener(CONSUMER_ID_AUDIT_LOG_ENRICHED);
    this.stopListener(CONSUMER_ID_ALARM_LOG_ENRICHED);
  }


  private void startListener(String listenerId) {
    MessageListenerContainer listenerContainer = this.kafkaListenerEndpointRegistry.getListenerContainer(listenerId);
    if (listenerContainer != null) {
      listenerContainer.start();
      log.info("kafka客户端{}已启动", listenerId);
    }
  }

  private void stopListener(String listenerId) {
    MessageListenerContainer listenerContainer = this.kafkaListenerEndpointRegistry.getListenerContainer(listenerId);
    if (listenerContainer != null) {
      listenerContainer.stop();
      log.info("kafka客户端{}已停止", listenerId);
    }
  }


}
