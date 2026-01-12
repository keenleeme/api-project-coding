package com.dbappsecurity.aas.module.log.delivery.main.config;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * kafka配置细节
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName KafkaConfigDetail.java
 * @Description kafka配置细节
 * @createTime 2020/4/22 10:33:00
 */
@Data
@NoArgsConstructor
public class KafkaConfigDetail implements Serializable {


  /**
   * 服务器列表，多个服务器以逗号分开。ip:port,ip:port
   */
  @NonNull
  private String kafkaServers;
  /**
   * Kafka主题
   */
  private String kafkaTopic;
  /**
   * Kafka分区
   */
  private Integer partition;

}
