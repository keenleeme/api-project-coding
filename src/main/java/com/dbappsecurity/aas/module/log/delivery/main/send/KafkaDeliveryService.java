package com.dbappsecurity.aas.module.log.delivery.main.send;

import com.dbappsecurity.aas.module.log.delivery.main.config.KafkaConfigDetail;
import com.dbappsecurity.aas.module.log.delivery.main.config.LogDeliveryTaskInstance;

import java.time.Duration;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import com.dbappsecurity.aas.utils.LogSpeedUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.clients.producer.internals.FutureRecordMetadata;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * kafka 外送服务
 *
 * @author spike.wang
 * @ClassName KafkaDeliveryService.java
 * @createTime 2022/5/30 10:37:00
 */
@Slf4j
@Service
public class KafkaDeliveryService {

  /**
   * kafka发送数量计数器
   */
  private final AtomicLong logSpeedSuccessCounter = new AtomicLong(0L);
  /**
   * kafka发送数量计数器
   */
  private final AtomicLong logSpeedFailCounter = new AtomicLong(0L);
  /**
   * 上一次计数时间
   */
  private final AtomicLong lastSpeedPrintTime  = new AtomicLong(System.currentTimeMillis());

  /**
   *
   */
  private int failTimes = 0;

  public void send(String message, LogDeliveryTaskInstance taskInstance) {
    KafkaProducer<String, String> kafkaProducer = taskInstance.getKafkaProducer();
    KafkaConfigDetail kafkaConfigDetail = taskInstance.getKafkaConfigDetail();

    //生成kafka消息体
    ProducerRecord<String, String> producerRecord = new ProducerRecord<>(
        kafkaConfigDetail.getKafkaTopic(), kafkaConfigDetail.getPartition(), null, message);

    Future<RecordMetadata> sendResultFuture = null;
    try {
      sendResultFuture = kafkaProducer.send(producerRecord, (metadata, exception) -> {
        if (exception != null) {
          logSpeedFailCounter.incrementAndGet();
          log.warn("kafka外送失败", exception);
        } else {
          logSpeedSuccessCounter.incrementAndGet();
        }
      });
    } catch (Exception e) {
      log.warn("kafka外送失败", e);
    }
    if (sendResultFuture instanceof FutureRecordMetadata) {
      log.trace("kafka日志发送成功, producerRecord: {}", producerRecord);
    }
  }
  @Scheduled(fixedDelay = 60, initialDelay = 60, timeUnit = TimeUnit.SECONDS)
  public void logSpeed() {
    long now = System.currentTimeMillis();
    long lastTime = this.lastSpeedPrintTime.getAndSet(now);
    long successCount = this.logSpeedSuccessCounter.getAndSet(0);
    long failCount = this.logSpeedFailCounter.getAndSet(0);
    if (successCount == 0) {
      failTimes++;
      if (failTimes > 3) {
        //防止无限增加,越界
        failTimes = 3;
        return;
      }
    }else {
      //重置长时间没有数据推送的异常次数
      failTimes = 0;
    }
    long durationMs = now - lastTime;
    Duration countDuration = Duration.ofMillis(durationMs);
    String fail = LogSpeedUtil.calculateSpeed(failCount, countDuration);
    String success = LogSpeedUtil.calculateSpeed(successCount, countDuration);
    log.info("上个60秒内平均日志外送速度[成功:{}/s,失败:{}/s]",success,fail);
  }

}
