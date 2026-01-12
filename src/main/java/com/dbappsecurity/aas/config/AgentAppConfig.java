package com.dbappsecurity.aas.config;

import java.time.Duration;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent相关应用配置
 *
 * @author spike.wang
 * @ClassName AgentAppConfig.java
 * @createTime 2023/10/19 16:23:00
 */
@Data
@Accessors(chain = true)
public class AgentAppConfig {

  /**
   * 默认配置文件路径
   */
  private String defaultConfigPath;

  /**
   * 采集信息的Redis库序号
   */
  private Integer redisDbIndex;

  /**
   * 是否开启Redis采集任务
   */
  private Boolean enableSample;

  /**
   * 采集Redis的时间间隔（秒），用于拼接cron表达式
   */
  private Integer sampleIntervalSeconds;

  /**
   * 命令下发之后多久之内禁止agent状态随着Redis中的状态更新
   */
  private Duration redisStateBlockTimeAfterCommand;
}
