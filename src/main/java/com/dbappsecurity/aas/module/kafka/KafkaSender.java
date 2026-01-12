package com.dbappsecurity.aas.module.kafka;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * kafka消息发送器
 *
 * @author spike.wang
 * @ClassName KafkaSender.java
 * @createTime 2022/4/15 16:30:00
 */
@Slf4j
@Component
public class KafkaSender {


  private final KafkaTemplate kafkaTemplate;


  public KafkaSender(KafkaTemplate kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  /**
   * 发送kafka消息
   *
   * TODO 临时先用着，后面继续优化
   *
   * @param topic   kafka主题
   * @param message 待发送的消息，会自动序列化成json
   *
   * @author spike.wang
   * @date 2022/4/15 16:35
   */
  public void sendMessage(String topic, Object message) {
    CharSequence json = message instanceof CharSequence ? (CharSequence) message : JSON.toJSONString(message);
    this.kafkaTemplate.send(topic, json);
    log.debug("kafka 消息已发送.消息原文：{}", json);
  }


}
