package com.dbappsecurity.aas.module.schedule.core;

import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;

/**
 * 定时任务同一时间多次执行异常类
 *
 * @author stream.shen
 * @ClassName ScheduleJobMultipleRunsException.java
 * @createTime 2023/4/23 19:10:00
 */
public class ScheduleJobMultipleRunsException extends ScheduledJobResultException {
  public ScheduleJobMultipleRunsException(ScheduleJob scheduleJob) {
    super(0, "当前定时任务正在运行，不可同时多个运行", scheduleJob);
  }

}
