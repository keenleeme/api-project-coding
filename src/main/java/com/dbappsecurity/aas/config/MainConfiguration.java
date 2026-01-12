package com.dbappsecurity.aas.config;

import cn.hutool.core.lang.Snowflake;
import com.dbappsecurity.aas.event.EventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.KafkaAdminClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.SimpleApplicationEventMulticaster;
import org.springframework.context.support.AbstractApplicationContext;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 各种基础配置
 *
 * @author spike.wang
 * @ClassName CommonConfiguration.java
 * @createTime 2022/4/22 14:38:00
 */
@Slf4j
@Configuration
@EnableAsync
@EnableScheduling
@EnableConfigurationProperties(AppConfig.class)
public class MainConfiguration {

  /**
   * 生成雪花算法ID生成器
   *
   * @return cn.hutool.core.lang.Snowflake 雪花算法ID生成器
   *
   * @author spike.wang
   * @date 2020/4/30 11:07
   */
  @Bean
  public Snowflake snowflake() {
    //目前没有分布式节点ID，先使用进程pid加上回环来实现，将来改为分布式节点ID
    int instanceIdInt = Math.toIntExact(ProcessHandle.current().pid());
    log.info("init Snowflake instanceId : {}", instanceIdInt);

    return new AASSnowflake(instanceIdInt);
  }


  /**
   * 事件处理器，用于处理各种内部业务事件。
   *
   * @return org.springframework.context.event.SimpleApplicationEventMulticaster 事件处理器
   *
   * @author spike.wang
   * @date 2022/3/28 17:20
   */
  @Bean(name = AbstractApplicationContext.APPLICATION_EVENT_MULTICASTER_BEAN_NAME)
  public SimpleApplicationEventMulticaster applicationEventMulticaster() {
    SimpleApplicationEventMulticaster eventMulticaster = new SimpleApplicationEventMulticaster();
    eventMulticaster.setErrorHandler(EventPublisher.DEFAULT_ERROR_HANDLER);

    return eventMulticaster;
  }


  @Bean
  @ConditionalOnMissingBean
  public KafkaAdminClient kafkaAdminClient(KafkaAdmin kafkaAdmin) {
    return (KafkaAdminClient) AdminClient.create(kafkaAdmin.getConfigurationProperties());
  }

}
