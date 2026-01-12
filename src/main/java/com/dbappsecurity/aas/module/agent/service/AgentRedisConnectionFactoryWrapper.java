package com.dbappsecurity.aas.module.agent.service;

import com.dbappsecurity.aas.config.AgentAppConfig;
import com.dbappsecurity.aas.config.AppConfig;
import org.springframework.beans.factory.BeanInitializationException;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration.LettuceClientConfigurationBuilder;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration.LettuceSslClientConfigurationBuilder;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Agent连接Redis客户端FactoryBean，使用agent信息所在的Redis库
 *
 * 此类主要是为了避免直接创建RedisConnectionFactory，导致Spring Boot不会自动配置自己的RedisConnectionFactory。
 * 交给Spring管理主要是为了把Bean的生命周期交给Spring管理，负责清理、初始化等逻辑
 *
 * @author spike.wang
 * @ClassName AgentRedisConnectionFactoryWrapper.java
 * @createTime 2023/10/25 14:03:00
 */
@Component
public class AgentRedisConnectionFactoryWrapper implements InitializingBean, DisposableBean {


  private final AgentAppConfig agentAppConfig;

  private final RedisTemplate<?, ?> redisTemplate;

  private final LettuceConnectionFactory wrappedConnectionFactory;


  public AgentRedisConnectionFactoryWrapper(AppConfig appConfig, RedisTemplate<?, ?> redisTemplate) {
    this.agentAppConfig = appConfig.getAgent();
    this.redisTemplate = redisTemplate;
    this.wrappedConnectionFactory = this.createInstance();
  }

  /**
   * 获取被包装的RedisConnectionFactory
   *
   * @return org.springframework.data.redis.connection.RedisConnectionFactory 被包装的RedisConnectionFactory
   *
   * @author spike.wang
   * @date 2023/11/1 10:11
   */
  public RedisConnectionFactory getWrapped() {
    return this.wrappedConnectionFactory;
  }

  /**
   * 根据Spring容器中已有的Redis连接配置信息创建ConnectionFactory实例，并切换到agent信息所在的Redis库
   *
   * @return org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory 创建出来的新的ConnectionFactory
   *
   * @author spike.wang
   * @date 2023/11/1 10:15
   */
  private LettuceConnectionFactory createInstance() {
    RedisConnectionFactory connectionFactory = this.redisTemplate.getConnectionFactory();
    if (!(connectionFactory instanceof LettuceConnectionFactory)) {
      throw new BeanInitializationException("创建Agent数据扫描Redis连接时无法获取到LettuceConnectionFactory");
    }

    LettuceConnectionFactory lettuceConnectionFactory = (LettuceConnectionFactory) connectionFactory;
    String hostName = lettuceConnectionFactory.getHostName();
    int port = lettuceConnectionFactory.getPort();
    String password = lettuceConnectionFactory.getPassword();

    RedisStandaloneConfiguration redisStandaloneConfiguration = new RedisStandaloneConfiguration(hostName, port);

    redisStandaloneConfiguration.setPassword(password);

    Integer redisDbIndex = this.agentAppConfig.getRedisDbIndex();
    redisStandaloneConfiguration.setDatabase(redisDbIndex);

    LettuceClientConfiguration copyFromConfiguration = lettuceConnectionFactory.getClientConfiguration();
    LettuceClientConfigurationBuilder configurationBuilder = LettuceClientConfiguration.builder()
        .commandTimeout(copyFromConfiguration.getCommandTimeout())
        .shutdownTimeout(copyFromConfiguration.getShutdownTimeout());
    if (copyFromConfiguration.isUseSsl()) {
      LettuceSslClientConfigurationBuilder sslClientConfigurationBuilder = configurationBuilder.useSsl();
      if (copyFromConfiguration.isStartTls()) {
        sslClientConfigurationBuilder.startTls();
      }
      if (!copyFromConfiguration.isVerifyPeer()) {
        sslClientConfigurationBuilder.disablePeerVerification();
      }
    }
    LettuceClientConfiguration newConfiguration = configurationBuilder.build();

    return new LettuceConnectionFactory(redisStandaloneConfiguration,
        newConfiguration);
  }


  @Override
  public void destroy() {
    this.wrappedConnectionFactory.destroy();
  }

  @Override
  public void afterPropertiesSet() {
    this.wrappedConnectionFactory.afterPropertiesSet();
  }
}
