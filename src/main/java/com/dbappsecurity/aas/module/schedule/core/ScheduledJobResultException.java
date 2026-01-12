package com.dbappsecurity.aas.module.schedule.core;

import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 定时任务执行结果异常类
 * <br>
 * 用于携带定时任务相关信息和执行结果信息给切面{@link ReturningAdviceJobAspect}。
 * @author stream.shen
 * @ClassName ScheduledJobResultException.java
 * @createTime 2023/2/28 20:44:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ScheduledJobResultException extends RuntimeException{
  /**
   * 执行结果标识：0-失败 1-成功
   */
  private final Integer resultState;
  /**
   * 执行结果详情
   */
  private final String resultDetail;
  /**
   * 定时任务配置实体对象
   */
  private final ScheduleJob scheduleJob;

  /**
   * 是否写入系统告警日志:true 写入 false 不写入
   */
  private boolean writeSystemAlarm = true;

  public ScheduledJobResultException(Integer resultState, String resultDetail, ScheduleJob scheduleJob) {
    this.resultState = resultState;
    this.resultDetail = resultDetail;
    this.scheduleJob = scheduleJob;
  }
}
