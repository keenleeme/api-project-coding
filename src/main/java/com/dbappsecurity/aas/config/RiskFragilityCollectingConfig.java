package com.dbappsecurity.aas.config;

import java.time.Duration;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 脆弱性风险收集配置
 *
 * @author spike.wang
 * @ClassName AppCollectingConfig.java
 * @createTime 2024/2/18 20:49:00
 */
@Data
@NoArgsConstructor
public class RiskFragilityCollectingConfig {

  /**
   * 是否收集应用资源
   */
  private Boolean enable;

  /**
   * CK数据统计定时任务cron表达式
   */
  private String statisticsTaskCron;

  /**
   * CK数据统计有界阻塞队列容量
   */
  private Integer statisticsBoundedBlockingQueueCapacity;

  /**
   * CK数据库统计二次聚合线程任务拉取消费数据最大数量
   */
  private Integer statisticsAggTaskPullMaximumSize;

  /**
   * CK数据库统计二次聚合线程任务拉取超时时间
   */
  private Duration statisticsAggTaskPullTimeout;

  /**
   * 持久化时最大重试次数
   */
  private Integer persistenceMaxRetryTimes;

  /**
   * 缓存最大的数量
   */
  private Integer maxCacheCount;

}
