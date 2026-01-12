package com.dbappsecurity.aas.boot;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RuntimeUtil;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import oshi.PlatformEnum;
import oshi.SystemInfo;

/**
 * 环境中的属性加载器
 *
 * 注意：此类中绝对不能使用log打印日志，因为此时日志系统没有初始化，主动初始化会导致加载默认的错误配置
 *
 * @author spike.wang
 * @ClassName ServiceEnvironmentProperties.java
 * @createTime 2022/4/13 21:48:00
 */
public class ServiceEnvironmentProperties extends Properties {

  /**
   * kafka客户端并发数属性名称前缀
   */
  public static final String KAFKA_CONCURRENCY_PREFIX = "concurrency.";

  /**
   * 属性名：PG数据库连接池大小
   */
  public static final String PROPERTY_DB_POOL_SIZE_PG = "dbPoolSize.pg";

  public ServiceEnvironmentProperties() {
    this.init();
  }

  /**
   * 初始化环境中的属性配置，Windows开发环境中不会初始化
   *
   * @author spike.wang
   * @date 2022/4/15 10:05
   */
  private void init() {
    PlatformEnum currentPlatform = SystemInfo.getCurrentPlatform();
    if (currentPlatform == PlatformEnum.WINDOWS) {
      //开发环境下不加载环境中的配置
      return;
    }
    this.loadFromEnvp();

    this.loadLogTopicPartitionCount();

    this.loadDbPoolSize();
  }

  /**
   * 从Envp程序加载敏感信息环境变量
   *
   * @author spike.wang
   * @date 2023/5/30 14:32
   */
  private void loadFromEnvp() {
    String envPropertiesString = RuntimeUtil.execForStr(StandardCharsets.UTF_8, "/aas/srv/config/envp").trim();
    try {
      this.load(new StringReader(envPropertiesString));
    } catch (IOException e) {
      throw new IllegalStateException("加载环境中的配置属性失败", e);
    }
  }

  /**
   * 从kafka中读取日志相关主题的分区数配置信息
   *
   * @author spike.wang
   * @date 2023/5/30 14:32
   */
  private void loadLogTopicPartitionCount() {
    String logTopicDescribe = RuntimeUtil.execForStr(StandardCharsets.UTF_8, "/aas/srv/kafka/bin/kafka-topics.sh",
        "--bootstrap-server",
        "127.0.0.1:55004", "--topic", "log.*", "--describe");

    Pattern pattern = Pattern.compile("^|\\nTopic: (.*?)\\s+.*?PartitionCount:\\s*(\\d+)");
    Matcher matcher = pattern.matcher(logTopicDescribe);

    while (matcher.find()) {
      String topicName = matcher.group(1);
      String partitionCountString = matcher.group(2);
      Integer partitionCount = NumberUtil.parseInt(partitionCountString, 1);
      this.put(KAFKA_CONCURRENCY_PREFIX + topicName, partitionCount);
    }
  }


  /**
   * 加载数据库连接池相关属性
   *
   * @author spike.wang
   * @date 2023/8/8 11:15
   */
  private void loadDbPoolSize() {
    int processorCount = RuntimeUtil.getProcessorCount();
    //PG连接池的最大大小，最小不小于HikariCP的默认大小，最大不超过处理器个数
    int pgPoolSize = Math.max(processorCount, 10);

    this.put(PROPERTY_DB_POOL_SIZE_PG, pgPoolSize);
  }

}
