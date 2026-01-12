package com.dbappsecurity.aas.module.kafka;

import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.FileLogEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * 异步Kafka转发服务 使用虚拟线程进行异步推送，不影响主消费性能
 */
@Slf4j
@Service
public class KafkaForwardService {

  /**
   * 审计日志富化topic
   */
  @Value("${app.kafka.enriched.audit-log-topic:log.audit.enriched}")
  private String auditLogEnrichedTopic;

  /**
   * 告警日志富化topic
   */
  @Value("${app.kafka.enriched.alarm-log-topic:log.alarm.enriched}")
  private String alarmLogEnrichedTopic;

  /**
   * 文件日志富化topic
   */
  @Value("${app.kafka.enriched.file-log-topic:log.file.enriched}")
  private String fileLogEnrichedTopic;

  /**
   * 是否启用转发功能
   */
  @Value("${app.kafka.enriched.enabled:true}")
  private boolean enrichedEnabled;

  /**
   * Kafka生产者
   */
  private final KafkaProducer<byte[], byte[]> kafkaProducer;


  private final ObjectMapper objectMapper;

  /**
   * 成功推送计数器
   */
  private final AtomicLong successCounter = new AtomicLong(0);

  /**
   * 失败推送计数器
   */
  private final AtomicLong failureCounter = new AtomicLong(0);


  public KafkaForwardService(ObjectMapper objectMapper, KafkaTemplate kafkaTemplate) {
    this.objectMapper = objectMapper;

    // 初始化Kafka生产者
    Properties props = new Properties();
    Map defaultConfig = kafkaTemplate.getProducerFactory().getConfigurationProperties();
    //默认配置跟随项目主配置
    props.putAll(defaultConfig);
    props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class);
    props.put(ProducerConfig.ACKS_CONFIG, "0");
    props.put(ProducerConfig.RETRIES_CONFIG, "1");
    props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, "60000");
    props.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, "300000");
    //单次请求最大60M，和审计日志最大大小50M相近
    props.put(ProducerConfig.MAX_REQUEST_SIZE_CONFIG, String.valueOf(60 * 1024 * 1024));
    //缓冲队列最大256M
    props.put(ProducerConfig.BUFFER_MEMORY_CONFIG, String.valueOf(256 * 1024 * 1024));
    //每批最大发送10M数据，把小日志汇总起来
    props.put(ProducerConfig.BATCH_SIZE_CONFIG, String.valueOf(10 * 1024 * 1024));
    //如果批次大小达不到，最大等待5秒
    props.put(ProducerConfig.LINGER_MS_CONFIG, "5000");
    props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "lz4");
    props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "false");
    props.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, "16");
    //和kafka服务端一致
    props.put(ProducerConfig.SEND_BUFFER_CONFIG, String.valueOf(4 * 1024 * 1024));
    props.put(ProducerConfig.RECEIVE_BUFFER_CONFIG, String.valueOf(4 * 1024 * 1024));
    // 5分钟超时。DELIVERY_TIMEOUT_MS_CONFIG >= LINGER_MS_CONFIG + RETRY_BACKOFF_MAX_MS_CONFIG + REQUEST_TIMEOUT_MS_CONFIG
    props.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, "300000");
    props.put(ProducerConfig.CLIENT_ID_CONFIG, "AAS-Log-Enriched-" + ProcessHandle.current().pid());

    kafkaProducer = new KafkaProducer<>(props);
  }

  /**
   * 异步转发审计日志
   */
  public void forwardAuditLogAsync(AuditLogEvent auditLogEvent) {
    if (!enrichedEnabled || kafkaProducer == null) {
      return;
    }

    try {
      byte[] messageBytes = this.objectMapper.writeValueAsBytes(auditLogEvent);
      ProducerRecord<byte[], byte[]> producerRecord = new ProducerRecord<>(
          this.auditLogEnrichedTopic,
          messageBytes
      );

      kafkaProducer.send(producerRecord, (metadata, exception) -> {
        if (exception != null) {
          failureCounter.incrementAndGet();
          log.warn("审计日志异步转发失败", exception);
        } else {
          successCounter.incrementAndGet();
          log.debug("审计日志异步转发成功，topic: {}, partition: {}, offset: {}",
              metadata.topic(), metadata.partition(), metadata.offset());
        }
      });

    } catch (Exception e) {
      failureCounter.incrementAndGet();
      log.error("审计日志异步转发异常", e);
    }
  }

  /**
   * 转发文件日志
   */
  public void forwardFileLog(FileLogEvent fileLogEvent) {
    if (!enrichedEnabled || kafkaProducer == null) {
      return;
    }

    try {
      byte[] messageBytes = this.objectMapper.writeValueAsBytes(fileLogEvent);
      ProducerRecord<byte[], byte[]> producerRecord = new ProducerRecord<>(
          this.fileLogEnrichedTopic,
          messageBytes
      );

      kafkaProducer.send(producerRecord, (metadata, exception) -> {
        if (exception != null) {
          failureCounter.incrementAndGet();
          log.warn("文件日志转发失败", exception);
        } else {
          successCounter.incrementAndGet();
          log.debug("文件日志转发成功，topic: {}, partition: {}, offset: {}",
              metadata.topic(), metadata.partition(), metadata.offset());
        }
      });

    } catch (Exception e) {
      failureCounter.incrementAndGet();
      log.error("文件日志转发异常", e);
    }
  }

  /**
   * 异步转发审计日志
   */
  public void forwardAlarmLogAsync(AlarmLogEvent alarmLogEvent) {
    if (!enrichedEnabled || kafkaProducer == null) {
      return;
    }

    try {
      byte[] messageBytes = this.objectMapper.writeValueAsBytes(alarmLogEvent);
      ProducerRecord<byte[], byte[]> producerRecord = new ProducerRecord<>(
          alarmLogEnrichedTopic,
          messageBytes
      );

      kafkaProducer.send(producerRecord, (metadata, exception) -> {
        if (exception != null) {
          failureCounter.incrementAndGet();
          log.warn("告警日志异步转发失败", exception);
        } else {
          successCounter.incrementAndGet();
          log.debug("告警日志异步转发成功，topic: {}, partition: {}, offset: {}",
              metadata.topic(), metadata.partition(), metadata.offset());
        }
      });

    } catch (Exception e) {
      failureCounter.incrementAndGet();
      log.error("告警日志异步转发异常", e);
    }
  }

  /**
   * 获取转发统计信息
   */
  public ForwardStatistics getStatistics() {
    return new ForwardStatistics(successCounter.get(), failureCounter.get());
  }

  @PreDestroy
  public void destroy() {
    if (kafkaProducer != null) {
      kafkaProducer.close();
    }
    log.info("异步Kafka转发服务已关闭，成功转发: {}, 失败转发: {} 成功占比：{}",
        successCounter.get(), failureCounter.get(), this.getStatistics().getSuccessRate());
  }

  /**
   * 转发统计信息
   */
  public record ForwardStatistics(long successCount, long failureCount) {

    public long getTotalCount() {
      return successCount + failureCount;
    }

    public double getSuccessRate() {
      long total = getTotalCount();
      return total > 0 ? (double) successCount / total * 100 : 0.0;
    }
  }
}