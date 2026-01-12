package com.dbappsecurity.aas.module.agent.service;

import com.dbappsecurity.aas.config.AgentAppConfig;
import com.dbappsecurity.aas.config.AppConfig;
import java.time.LocalDateTime;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Agent性能数据采样时间相关服务
 *
 * @author spike.wang
 * @ClassName AgentMetricTimeService.java
 * @createTime 2023/10/27 15:33:00
 */
@Slf4j
@Service
public class AgentMetricTimeService {

  private final AgentAppConfig agentAppConfig;

  /**
   * 最近采样时间
   */
  @Setter
  private long latestSampleTime;


  public AgentMetricTimeService(AppConfig appConfig) {
    this.agentAppConfig = appConfig.getAgent();
  }

  /**
   * 获取最后一次应该采样的时间。
   *
   * 如果当前时间距离上次采样时间已经超过了2个采样周期，说明已经很久没有采到数据了，此时认为最近没有数据，返回时间戳0
   *
   * @return long 最后一次应该采样的时间戳
   *
   * @author spike.wang
   * @date 2023/10/27 15:42
   */
  public long getLatestSampleTime() {
    //采样周期
    Integer sampleIntervalSeconds = this.agentAppConfig.getSampleIntervalSeconds();
    long now = System.currentTimeMillis();
    if (now - this.latestSampleTime > (sampleIntervalSeconds * 1000 * 2)) {
      //上次采样距今已经超过了2个采样周期，则认为无数据，返回0
      return 0L;
    }
    return latestSampleTime;
  }

  /**
   * 构建采样定时任务cron表达式
   *
   * @return java.lang.String 构建出来的采样定时任务时间表达式
   *
   * @author spike.wang
   * @date 2023/11/1 15:44
   */
  public String getSampleCronExpression() {
    return this.agentAppConfig.getEnableSample() ?
        "0/" + this.agentAppConfig.getSampleIntervalSeconds() + " * * * * *"
        : Scheduled.CRON_DISABLED;
  }

  /**
   * 获取当前采样时间，时间与定时时间对齐。
   *
   * 如：采样时间为10秒一次，在当前分钟内应该在10秒、20秒、30秒等时间分别跑一次，
   * 但因为系统卡顿等原因，跑到这个任务时，当前系统时间已经为11秒了，这里就强制对齐成这次采集应该跑的时间，即当前分钟的10秒。解决数据采集不均匀的问题
   *
   * @return java.time.LocalDateTime 对齐之后的当前采样时间
   *
   * @author spike.wang
   * @date 2023/11/1 15:48
   */
  public LocalDateTime getCurrentAlignedSampleTime() {
    LocalDateTime now = LocalDateTime.now();
    //如果有系统卡顿，一般情况下只会到秒级别卡顿，这里只需要修正秒及以下的时间单位即可
    int second = now.getSecond();
    Integer sampleIntervalSeconds = this.agentAppConfig.getSampleIntervalSeconds();
    // 假如sampleIntervalSeconds为10，假如当前秒为1，则结果为0，假如当前秒为11，则结果为10，假如当前秒为20，则结果为20
    // 只需修正秒的部分即可，和getSampleCronExpression()拼接出来的cron表达式的逻辑相同
    second = (second / sampleIntervalSeconds) * sampleIntervalSeconds;

    //修正秒，修正纳秒重置为0（纳秒部分包含了毫秒）
    return now.withSecond(second).withNano(0);
  }


}
