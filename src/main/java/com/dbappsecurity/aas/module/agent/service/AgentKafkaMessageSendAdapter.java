package com.dbappsecurity.aas.module.agent.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.agent.entity.Agent;
import com.dbappsecurity.aas.module.agent.entity.AgentSelfCheckQueryKafkaDTO;
import com.dbappsecurity.aas.module.agent.entity.AgentUpdateMessageKafkaDTO;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Agent发送Kafka消息适配器
 * <br>
 * 用于将数据适配成DbAgent可消费的数据结构
 *
 * @author stream.shen
 * @ClassName AgentKafkaMessgaeSendAdapter.java
 * @createTime 2023/11/10 14:10:00
 */
@Service
@Slf4j
public class AgentKafkaMessageSendAdapter {

  public static final String KAFKA_TOPIC_NAME = "localUpdateAgent";

  private final KafkaTemplate kafkaTemplate;

  private final Snowflake snowflake;

  public AgentKafkaMessageSendAdapter(KafkaTemplate kafkaTemplate, Snowflake snowflake) {
    this.kafkaTemplate = kafkaTemplate;
    this.snowflake = snowflake;
  }

  public void sendUpdateMessages(List<Agent> agents,boolean isHighPriorityCmdStatus){
    List<AgentUpdateMessageKafkaDTO> dtos = new ArrayList<>(CollectionUtil.size(agents));
    for (Agent agent : agents) {
      dtos.add(AgentUpdateMessageKafkaDTO.fromAgent(agent,isHighPriorityCmdStatus));
    }
    MqMessage mqMessage = MqMessage.builder()
        .body(dtos)
        .topic(AgentKafkaMessageSendAdapter.KAFKA_TOPIC_NAME)
        .build();
    this.send(mqMessage);
  }

  public void sendUpdateMessage(Agent agent,boolean isHighPriorityCmdStatus){
    this.sendUpdateMessages(CollectionUtil.newArrayList(agent),isHighPriorityCmdStatus);
  }

  public void sendSelfCheckMessage(Agent agent){
    this.sendSelfCheckMessages(CollectionUtil.newArrayList(agent));
  }

  public void sendSelfCheckMessages(List<Agent> agents){
    List<AgentSelfCheckQueryKafkaDTO> dtos = new ArrayList<>(CollectionUtil.size(agents));
    for (Agent agent : agents) {
      dtos.add(AgentSelfCheckQueryKafkaDTO.fromAgent(agent));
    }
    MqMessage mqMessage = MqMessage.builder()
        .body(dtos)
        .topic(AgentKafkaMessageSendAdapter.KAFKA_TOPIC_NAME)
        .build();
    this.send(mqMessage);
  }

  public void send(MqMessage mqMessage){
    final String topic = mqMessage.getTopic();

    if(CharSequenceUtil.isBlank(mqMessage.getMsgKey())){
      mqMessage.setMsgKey(topic+":"+ snowflake.nextIdStr());
    }

    if(CharSequenceUtil.isBlank(mqMessage.getTimestamp())){
      mqMessage.setTimestamp(DateUtil.format(new Date(),"yyyy-MM-dd HH:mm:ss"));
    }

    //去除空属性
    final String messageJson  = JSONObject.toJSONString(mqMessage);

    try {
      this.kafkaTemplate.send(topic,mqMessage.getMsgKey(),messageJson).get(5, TimeUnit.SECONDS);
      log.info("发送Agent消息到Kafka成功，消息内容为：{}",messageJson);
    }catch (Exception e){
      log.error("发送Agent消息到Kafka失败，主题为：{}，消息内容为：{}",topic,messageJson,e);
    }

  }


  @Data
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  @EqualsAndHashCode
  public static class MqMessage{

    /**
     * 消息id
     */
    private Long id;

    /**
     * 消息key
     */
    private String msgKey;

    /**
     * 消息所属topic
     */
    private String topic;

    /**
     * 消息的tag标记
     */
    private String tag;

    /**
     * 消息体
     */
    private Object body;

    /**
     * 消息时间戳
     */
    private String timestamp;

  }

}
