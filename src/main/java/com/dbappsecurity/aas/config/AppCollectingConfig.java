package com.dbappsecurity.aas.config;

import java.time.Duration;
import lombok.Data;

/**
 * 应用收集配置
 *
 * @author spike.wang
 * @ClassName AppCollectingConfig.java
 * @createTime 2024/2/18 20:49:00
 */
@Data
public class AppCollectingConfig {

  /**
   * 是否收集应用资源
   */
  private Boolean enable;

  /**
   * 待新增APP缓存队列最大容量上限
   */
  private Integer insertCacheBlockingQueueCapacity;

  /**
   * 待新增APP新增入库定时间隔(单位：分钟)
   */
  private Long insertPeriodInterval;

  /**
   * 待新增APP批量入库最大上限
   */
  private Integer insertBatchMaxSize;

  /**
   * CK数据统计定时任务cron表达式
   */
  private String statisticsTaskCron;

  /**
   * CK数据统计范围结束时间向前偏移量
   */
  private Duration statisticsOffsetDuration;

  /**
   * CK数据统计有界阻塞队列容量
   */
  private Integer statisticsBoundedBlockingQueueCapacity;

  /**
   * CK数据库统计二次聚合线程池最大线程数量
   */
  private Integer statisticsAggMaximumThreadPoolSize;

  /**
   * CK数据库统计二次聚合线程任务拉取消费数据最大数量
   */
  private Integer statisticsAggTaskPullMaximumSize;

  /**
   * CK数据库统计二次聚合线程任务拉取超时时间
   */
  private Duration statisticsAggTaskPullTimeout;

  /**
   * CK数据库统计持久化模式 单线程-single 多线程分批-batch
   */
  private String statisticsPersistenceModel;

  /**
   * CK数据库统计持久化触发阈值 只有在多线程分批持久化下有用
   */
  private Integer statisticsPersistenceTriggerShieldNum;

  /**
   * CK数据库统计持久化触发校验频率因子 因子越大校验的频率越低
   * 该数值应合理数值 如果高于实际执行时能达到的最大增量缓存数量 则分批持久化无效
   */
  private Integer statisticsPersistenceTriggerShieldCheckFrequency;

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
