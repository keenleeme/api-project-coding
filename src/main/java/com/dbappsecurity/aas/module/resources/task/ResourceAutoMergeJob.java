package com.dbappsecurity.aas.module.resources.task;

import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoService;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.resources.entity.AppAutoMergeConfig;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.dbappsecurity.aas.module.resources.handler.AccountPickHandler;
import com.dbappsecurity.aas.module.schedule.core.IScheduledJob;
import com.dbappsecurity.aas.module.schedule.core.ScheduledJobResultException;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 资产合并定时任务
 *
 * @author stream.shen
 * @ClassName ResourceAutoMergeJob.java
 * @createTime 2023/9/1 11:11:00
 */
@Slf4j
@Component
public class ResourceAutoMergeJob implements IScheduledJob {

  private static final AtomicBoolean RESOURCE_AUTO_MERGE_JOB_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);

  private final SystemConfigService systemConfigService;
  private final AppAutoMergeJob appAutoMergeJob;
  private final ApiAutoMergeJob apiAutoMergeJob;
  private final LifeCycleAutoMarkTask lifeCycleAutoMarkTask;
  private final KafkaSender kafkaSender;
  private final HengnaoService hengnaoService;
  // 是否存在执行失败的任务 当定时任务执行结束后，判断是否存在执行失败的任务，如果存在，则立即再次执行该任务
  private final AtomicBoolean exisingExecFailedTask = new AtomicBoolean(false);

  public ResourceAutoMergeJob(SystemConfigService systemConfigService, AppAutoMergeJob appAutoMergeJob, ApiAutoMergeJob apiAutoMergeJob,
      LifeCycleAutoMarkTask lifeCycleAutoMarkTask, KafkaSender kafkaSender, HengnaoService hengnaoService) {
    this.systemConfigService = systemConfigService;
    this.appAutoMergeJob = appAutoMergeJob;
    this.apiAutoMergeJob = apiAutoMergeJob;
    this.lifeCycleAutoMarkTask = lifeCycleAutoMarkTask;
    this.kafkaSender = kafkaSender;
    this.hengnaoService = hengnaoService;
  }

  @Override
  public void exec() throws InterruptedException {
    log.info("资源自动合并定时任务 开始");
    try {
      //TODO 合并时发布应用合并事件和API合并事件
      apiAutoMergeJob.exec();
      AppAutoMergeConfig appAutoMergeConfig = this.systemConfigService.getConfigBean(AppAutoMergeConfig.class);
      if(appAutoMergeConfig.getAppAutoMergeEnable() == 1){
        appAutoMergeJob.exec();
      }
      lifeCycleAutoMarkTask.lifeCycleAutoMark();
    } catch (Exception e) {
      log.warn("资源自动合并定时任务失败", e);
    } finally {
      try {
        kafkaSender.sendMessage(PolicyConfHandler.POLICY_CONF_TOPIC, this.getClassBeanName());
        kafkaSender.sendMessage(AccountPickHandler.ACCOUNT_PICK_TOPIC, this.getClassBeanName());
      } catch (Exception e) {
        log.error("下发Kafka消息给后端异常", e);
      }
    }
    log.info("资源自动合并定时任务 结束");

    try {
      // 根据恒脑配置，判断是否启用AI自动解读API功能
      HengnaoDbConfig hengnaoDbConfig = hengnaoService.getHengnaoDbConfig();
      if (EnableStatusEnum.ENABLE.getValue().equals(hengnaoDbConfig.getAiAutoInterpretationApiEnable())) {
        hengnaoService.execHengnaoJobs();
      } else {
        log.info("AI自动解读API功能未启用，跳过执行恒脑定时任务");
      }
    } catch (Exception e) {
      log.error("API对接恒脑任务执行失败", e);
    }

    // 判断是否存在执行失败的任务，如果存在，则立即再次执行该任务
    if (this.exisingExecFailedTask.get()) {
      try {
        log.info("存在执行失败的任务，立即再次执行该任务");
        this.exec();
      } catch (Exception e) {
        log.error("资源自动合并定时任务再次执行失败", e);
      } finally {
        // 执行完成后，将exisingExecFailedTask设置为false
        this.exisingExecFailedTask.set(false);
      }
    }
  }

  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return RESOURCE_AUTO_MERGE_JOB_SINGLETON_EXECUTION_LOCK;
  }

  @Override
  public void dataDeal(Map<String, Object> data) {
  }

  @Override
  public void run() {
    if (!this.getSingletonExecutionLock().compareAndSet(true, false)) {
      // 获取锁获取失败的时间
      LocalDateTime acquireLockFailTime = LocalDateTime.now();
      log.warn("日期：{} 的资源自动合并任务执行失败，上一次的任务正在运行，不可同时多个运行",
          acquireLockFailTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
      this.exisingExecFailedTask.set(true);
      return;
    }
    try {
      this.exec();
    } catch (ScheduledJobResultException e) {
      throw e;
    } catch (Exception e) {
      throw new ScheduledJobResultException(0, e.getMessage() + "\n" + Arrays.toString(e.getStackTrace()),
          this.getScheduleJob());
    } finally {
      this.getSingletonExecutionLock().set(true);
    }
  }
}
