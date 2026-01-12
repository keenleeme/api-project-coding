package com.dbappsecurity.aas.module.schedule.core;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLog;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLogOperateClassEnum;
import com.dbappsecurity.aas.module.schedule.mapper.ScheduleJobMapper;
import com.dbappsecurity.aas.module.schedule.service.ScheduleJobLogService;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.TriggerContext;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

/**
 * 定时任务管理实现类
 *
 * @author stream.shen
 * @ClassName ScheduledJobKeeperImpl.java
 * @createTime 2023/2/21 17:04:00
 */
@Slf4j
@Component
public class ScheduledJobKeeperImpl implements ScheduledJobKeeper {

  private final ScheduleJobMapper scheduleJobMapper;

  private final ScheduleJobLogService scheduleJobLogService;

  private final ReentrantLock lock = new ReentrantLock();

  private final ThreadPoolTaskScheduler threadPoolTaskScheduler;

  private final Map<String, ScheduledFuture<?>> scheduledFutureMap = new ConcurrentHashMap<>();

  public ScheduledJobKeeperImpl(ScheduleJobMapper scheduleJobMapper, ScheduleJobLogService scheduleJobLogService) {
    this.scheduleJobMapper = scheduleJobMapper;
    this.scheduleJobLogService = scheduleJobLogService;
    ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
    //设置线程池线程数量
    scheduler.setPoolSize(20);
    //设置线程池线程名称前缀
    scheduler.setThreadNamePrefix("scheduled_job_executor_");
    //设置线程池关闭时等待所有任务完成
    scheduler.setWaitForTasksToCompleteOnShutdown(true);
    //设置任务最大执行超时时间
    scheduler.setAwaitTerminationSeconds(60 * 10);
    //线程池初始化
    scheduler.initialize();
    this.threadPoolTaskScheduler = scheduler;
  }

  @Override
  public boolean start(String key, ScheduleJob scheduleJob) {
    this.lock.lock();
    log.info(">>> >>> >>> 开始启动定时任务{} <<< <<< <<<", key);
    try {
      if (this.isStart(key)) {
        log.info(">>> >>> >>> 当前任务{}已经启动 <<< <<< <<<", key);
        return false;
      }
      scheduleJob = Optional.ofNullable(scheduleJob).orElse(this.getScheduleJobByKey(key));
      if (ObjectUtil.isNull(scheduleJob)) {
        log.info("获取定时任务配置对象(scheduleJob)失败，启动定时任务{}失败",key);
        return false;
      }
      this.doStartJob(scheduleJob);
      scheduleJob.setScheduleJobStatus(EnableStatusEnum.ENABLE);
      scheduleJobMapper.updateById(scheduleJob);
      ScheduleJobLog scheduleJobLog = new ScheduleJobLog();
      scheduleJobLog.setScheduleJobBeanName(key);
      scheduleJobLog.setScheduleJobId(scheduleJob.getScheduleJobId());
      scheduleJobLog.setScheduleJobLogOperateClass(ScheduleJobLogOperateClassEnum.START);
      scheduleJobLog.setScheduleJobExecResult(1);
      scheduleJobLog.setScheduleJobExecDetail("");
      scheduleJobLog.setScheduleJobExecStartTime(LocalDateTime.now());
      scheduleJobLog.setScheduleJobExecEndTime(LocalDateTime.now());
      scheduleJobLog.setScheduleJobExecMillis(0L);
      scheduleJobLogService.save(scheduleJobLog);
    } catch (Exception e) {
      log.error("启动定时任务{}异常", key, e);
      return false;
    } finally {
      this.lock.unlock();
      log.info(">>> >>> >>> 结束启动定时任务{} <<< <<< <<<", key);
    }
    return true;
  }

  @Override
  public boolean stop(String key,Boolean mayInterruptRunning) {
    log.info(">>> >>> >>> 开始停止定时任务{} <<< <<< <<<", key);
    boolean isStartedFlag = this.scheduledFutureMap.containsKey(key);
    if (isStartedFlag) {
      ScheduledFuture<?> scheduledFuture = this.scheduledFutureMap.get(key);
      boolean isCanceled = scheduledFuture.cancel(mayInterruptRunning == null || mayInterruptRunning);
      log.info("定时任务cancel返回结果：{}", isCanceled);
      this.scheduledFutureMap.remove(key);
      ScheduleJob scheduleJob = this.getScheduleJobByKey(key);
      scheduleJob.setScheduleJobStatus(EnableStatusEnum.DISABLE);
      scheduleJobMapper.updateById(scheduleJob);
      ScheduleJobLog scheduleJobLog = new ScheduleJobLog();
      scheduleJobLog.setScheduleJobBeanName(key);
      scheduleJobLog.setScheduleJobId(getScheduleJobByKey(key).getScheduleJobId());
      scheduleJobLog.setScheduleJobLogOperateClass(ScheduleJobLogOperateClassEnum.STOP);
      scheduleJobLog.setScheduleJobExecResult(1);
      scheduleJobLog.setScheduleJobExecDetail("");
      scheduleJobLog.setScheduleJobExecStartTime(LocalDateTime.now());
      scheduleJobLog.setScheduleJobExecEndTime(LocalDateTime.now());
      scheduleJobLog.setScheduleJobExecMillis(0L);
      scheduleJobLogService.save(scheduleJobLog);
    } else {
      log.info("当前任务{}不存在", key);
    }
    log.info(">>> >>> >>> 结束停止定时任务{} <<< <<< <<<", key);
    return isStartedFlag;
  }

  @Override
  public boolean restart(String key,Boolean mayInterruptRunning, ScheduleJob scheduleJob) {
    this.stop(key,mayInterruptRunning);
    return this.start(key, scheduleJob);
  }

  @EventListener(ApplicationStartedEvent.class)
  @Override
  public void initAllJob() {
    log.info(">>> >>> >>> 开始初始化全部定时任务 <<< <<< <<<");
    List<ScheduleJob> scheduleJobList = new LambdaQueryChainWrapper<>(this.scheduleJobMapper)
        .eq(ScheduleJob::getScheduleJobStatus, EnableStatusEnum.ENABLE).list();
    for (ScheduleJob scheduleJob : scheduleJobList) {
      String key = scheduleJob.getScheduleJobBeanName();
      if(this.isStart(key)){
        this.restart(key,true,scheduleJob);
      }else {
        this.start(key,scheduleJob);
      }
    }
    log.info(">>> >>> >>> 初始化全部定时任务完毕 <<< <<< <<<");
  }

  /**
   * 根据定时任务bean名称获取对应的{@link ScheduleJob}
   *
   * @param key	定时任务bean名称
   * @return com.dbappsecurity.aas.module.schedule.entity.ScheduleJob
   * @throws
   * @author stream.shen
   * @date 2023/2/24 19:00
  */
  private ScheduleJob getScheduleJobByKey(String key) {
    return new LambdaQueryChainWrapper<>(scheduleJobMapper).eq(
        ScheduleJob::getScheduleJobBeanName, key).one();
  }

  /**
   * 启动指定定时任务
   *
   * @param scheduleJob	定时任务实体对象
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/2/24 19:01
  */
  private void doStartJob(ScheduleJob scheduleJob) {
    if (ObjectUtil.isNull(scheduleJob)) {
      return;
    }
    String key = scheduleJob.getScheduleJobBeanName();
    if (CharSequenceUtil.isBlank(key)) {
      log.info("定时任务bean名称为空，忽略当前定时任务启动");
    }
    String cron = scheduleJob.getScheduleJobCron();
    if (!CronExpression.isValidExpression(cron)) {
      log.info("定时任务cron表达式-{}无效，忽略当前定时任务启动", cron);
    }
    try {
      IScheduledJob iScheduledJob = SpringUtil.getBean(key, IScheduledJob.class);
      ScheduledFuture<?> scheduledFuture = this.threadPoolTaskScheduler.schedule(iScheduledJob,
          (TriggerContext triggerContext) -> new CronTrigger(cron).nextExecution(triggerContext));
      this.scheduledFutureMap.put(key, scheduledFuture);
    } catch (Exception e) {
      log.error("定时任务 {} 启动异常。", scheduleJob, e);
      throw e;
    }
  }

  /**
   * 判断指定定时任务是否已经启动
   * 
   * @param key	定时任务bean名称
   * @return boolean
   * @throws 
   * @author stream.shen
   * @date 2023/2/24 19:02 
  */
  private boolean isStart(String key) {
    if (this.scheduledFutureMap.containsKey(key)) {
      return !this.scheduledFutureMap.get(key).isCancelled();
    } else {
      return false;
    }
  }

  /**
   * 定时清除过期定时任务记录日志
   * <br>
   * <ul>
   *   <li>1.每天凌晨00:00:00执行</li>
   *   <li>2.删除30天以前的定时任务记录日志</li>
   * </ul>
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/2/27 19:20
   */
  @Scheduled(cron = "0 0 0 * * ? ")
  public void clearScheduleJobLog() {
    log.info(">>> >>> >>> 开始删除定时任务记录日志 <<< <<< <<<");
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(new Date());
    calendar.add(Calendar.DAY_OF_YEAR, -10);
    Wrapper<ScheduleJobLog> deleteWrapper = new LambdaQueryChainWrapper<>(this.scheduleJobLogService.getBaseMapper())
        .lt(ScheduleJobLog::getCreateTime, LocalDateTimeUtil.of(calendar.getTime()))
        .getWrapper();
    int count = this.scheduleJobLogService.getBaseMapper().delete(deleteWrapper);
    log.info(">>> >>> >>> 删除定时任务记录日志结束，共删除{}条记录日志 <<< <<< <<<", count);
  }

}
