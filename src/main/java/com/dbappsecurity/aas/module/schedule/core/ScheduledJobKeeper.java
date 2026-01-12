package com.dbappsecurity.aas.module.schedule.core;

import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;

/**
 * 定时任务管理接口
 *
 * @author stream.shen
 * @ClassName ScheduledJobKeeper.java
 * @createTime 2023/2/21 16:54:00
 */
public interface ScheduledJobKeeper {

  /**
   * 启动定时任务
   * 
   * @param key	定时任务名称
   * @param job 定时任务实体对象
   * @return boolean
   * @throws 
   * @author stream.shen
   * @date 2023/2/27 9:31 
  */
  boolean start(String key, ScheduleJob job);

  /**
   * 停止定时任务
   * 
   * @param key	定时任务名称
   * @param mayInterruptRunning 是否立即中断定时任务标识：true-立即中断 false-不立即中断(已经运行的定时任务继续执行)
   * @return boolean
   * @throws 
   * @author stream.shen
   * @date 2023/2/27 9:35 
  */
  boolean stop(String key,Boolean mayInterruptRunning);

  /**
   * 重启定时任务
   * 
   * @param key	定时任务名称
   * @param mayInterruptRunning 是否立即中断定时任务标识：true-立即中断 false-不立即中断(已经运行的定时任务继续执行)
   * @param job	定时任务实体对象
   * @return boolean
   * @throws 
   * @author stream.shen
   * @date 2023/2/27 9:35 
  */
  boolean restart(String key,Boolean mayInterruptRunning, ScheduleJob job);

  /**
   * 初始化全部启用的定时任务
   * 
   * @return void
   * @throws 
   * @author stream.shen
   * @date 2023/2/27 9:39
  */
  void initAllJob();

}
