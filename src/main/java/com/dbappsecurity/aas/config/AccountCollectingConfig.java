package com.dbappsecurity.aas.config;

import lombok.Data;

/**
 * 账号收集配置
 *
 * @author spike.wang
 * @ClassName AccountCollectingConfig.java
 * @createTime 2024/2/18 20:49:00
 */
@Data
public class AccountCollectingConfig {

  /**
   * 是否收集账号资源
   */
  private Boolean enable;

  /**
   * 持久化定时任务cron表达式
   */
  private String persistenceTaskCron;

  /**
   * 持久化时最大重试次数
   */
  private Integer persistenceMaxRetryTimes;

  /**
   * 缓存最大的数量
   */
  private Integer maxCacheCount;

}
