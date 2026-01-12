package com.dbappsecurity.aas.module.schedule.core;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLog;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLogOperateClassEnum;
import com.dbappsecurity.aas.module.schedule.service.ScheduleJobLogService;
import com.dbappsecurity.aas.module.schedule.service.ScheduleJobService;
import com.dbappsecurity.aas.module.system.alarm.service.SystemAlarmService;
import java.util.Arrays;
import java.util.Date;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.aspectj.MethodInvocationProceedingJoinPoint;
import org.springframework.stereotype.Component;

/**
 * 定时任务执行日志记录切面
 *
 * @author stream.shen
 * @ClassName ReturningAdviceJobAspect.java
 * @createTime 2023/2/24 17:35:00
 */
@Slf4j
@Aspect
@Component
public class ReturningAdviceJobAspect {

  private final ScheduleJobService scheduleJobService;

  private final ScheduleJobLogService scheduleJobLogService;

  private final SystemAlarmService systemAlarmService;

  public ReturningAdviceJobAspect(ScheduleJobService scheduleJobService, ScheduleJobLogService scheduleJobLogService,
      SystemAlarmService systemAlarmService) {
    this.scheduleJobService = scheduleJobService;
    this.scheduleJobLogService = scheduleJobLogService;
    this.systemAlarmService = systemAlarmService;
  }

  @Around(value = "execution(public * com.dbappsecurity.aas.module.schedule.core.IScheduledJob.run()) ||"
      + "execution(public * com.dbappsecurity.aas.module.aidsc.sync.AidscResApiSyncJob.run())")
  public Object aroundAdvice2(ProceedingJoinPoint point) {
    Object object = null;
    ScheduleJobLog jobLog = new ScheduleJobLog().setScheduleJobLogOperateClass(ScheduleJobLogOperateClassEnum.EXEC);
    long startTime = System.currentTimeMillis();
    String scheduleJobBeanName = ((MethodSignature) ((MethodInvocationProceedingJoinPoint) point).getSignature()).getMethod()
        .getDeclaringClass().getSimpleName();
    scheduleJobBeanName = CharSequenceUtil.lowerFirst(scheduleJobBeanName);

    try {
      log.info(">>> >>> >>> 开始执行定时任务{} <<< <<< <<<", scheduleJobBeanName);
      object = point.proceed();
      //定时任务执行详情
      jobLog.setScheduleJobExecDetail("成功");
      //定时任务执行结果：0-失败 1-成功
      jobLog.setScheduleJobExecResult(1);
    } catch (ScheduledJobResultException jobResultException) {
      //定时任务执行详情
      jobLog.setScheduleJobExecDetail(jobResultException.getResultDetail());
      //定时任务执行结果：0-失败 1-成功
      jobLog.setScheduleJobExecResult(jobResultException.getResultState());
      //定时任务异常是否写入系统告警
      jobLog.setWriteSystemAlarm(jobResultException.isWriteSystemAlarm());
    } catch (Throwable throwable) {
      //定时任务执行详情
      jobLog.setScheduleJobExecDetail(throwable.getMessage() + "\nStackTrace:" + Arrays.toString(throwable.getStackTrace()));
      //定时任务执行结果：0-失败 1-成功
      jobLog.setScheduleJobExecResult(0);
    } finally {
      long endTime = System.currentTimeMillis();
      long offsetTime = endTime - startTime;
      //定时任务bean对象名称
      jobLog.setScheduleJobBeanName(scheduleJobBeanName);
      //定时任务开始执行时间
      jobLog.setScheduleJobExecStartTime(LocalDateTimeUtil.of(new Date(startTime)));
      //定时任务结束执行时间
      jobLog.setScheduleJobExecEndTime(LocalDateTimeUtil.of(new Date(endTime)));
      //定时任务执行耗时
      jobLog.setScheduleJobExecMillis(offsetTime);
      //定时任务主键ID
      jobLog.setScheduleJobId(this.getScheduleId(scheduleJobBeanName));
      scheduleJobLogService.getBaseMapper().insert(jobLog);
      systemAlarmService.monitorScheduledTaskLogs(jobLog);
      log.info(">>> >>> >>> 执行定时任务{}结束 <<< <<< <<<", scheduleJobBeanName);
    }
    return object;
  }

  private String getScheduleId(String scheduleJobBeanName) {
    //这里可以直接用one()查询，scheduleJobBeanName在数据库中设置了唯一键
    ScheduleJob job = new LambdaQueryChainWrapper<>(this.scheduleJobService.getBaseMapper()).eq(
        ScheduleJob::getScheduleJobBeanName, scheduleJobBeanName).one();
    return job != null ? job.getScheduleJobId() : "-1";
  }

}
