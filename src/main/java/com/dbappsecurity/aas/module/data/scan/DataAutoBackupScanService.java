package com.dbappsecurity.aas.module.data.scan;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.cron.pattern.CronPatternBuilder;
import cn.hutool.cron.pattern.Part;
import com.dbappsecurity.aas.event.ConfigImportEvent;
import com.dbappsecurity.aas.module.data.entity.DataLocalBackupConfig;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import com.dbappsecurity.aas.module.data.service.DataConfigService;
import com.dbappsecurity.aas.module.data.service.DataPartitionService;
import com.dbappsecurity.aas.module.data.service.DataTaskService;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

/**
 * 数据自动备份扫描服务
 *
 * @author spike.wang
 * @ClassName DataAutoBackupScanService.java
 * @createTime 2022/8/3 10:47:00
 */
@Slf4j
@Service
public class DataAutoBackupScanService {

  private final DataConfigService dataConfigService;

  private final DataPartitionService dataPartitionService;

  private final DataTaskService dataTaskService;

  /**
   * 定时任务执行Scheduler
   */
  private final TaskScheduler taskScheduler;

  /**
   * 数据自动备份定时任务的Future，用于重新加载任务时取消旧任务使用
   */
  private ScheduledFuture<?> autoBackupFuture;

  private final Lock autoBackupLock;

  public DataAutoBackupScanService(DataConfigService dataConfigService, DataPartitionService dataPartitionService,
      DataTaskService dataTaskService, TaskScheduler taskScheduler) {
    this.dataConfigService = dataConfigService;
    this.dataPartitionService = dataPartitionService;
    this.dataTaskService = dataTaskService;
    this.taskScheduler = taskScheduler;
    this.autoBackupLock = new ReentrantLock();
  }

  /**
   * 初始化数据自动备份定时任务，取消旧的定时任务。此任务会在服务启动时执行，以及修改自动备份配置时执行
   *
   * @author spike.wang
   * @date 2022/8/8 16:04
   */
  @EventListener({ApplicationStartedEvent.class, DataLocalBackupConfig.class, ConfigImportEvent.class})
  public void initScheduleTask() {
    if (this.autoBackupFuture != null) {
      this.autoBackupFuture.cancel(false);
    }
    DataLocalBackupConfig backupConfig = this.dataConfigService.getDataLocalBackupConfig();
    if (backupConfig.getDataLocalBackupEnable() != 1) {
      //自动备份未启用，直接放弃
      return;
    }
    //把自动备份的执行时间转为定时任务的cron表达式
    String executeTimeExpression = backupConfig.getDataLocalBackupExecuteTime();

    CronTrigger cronTrigger;
    try {
      cronTrigger = this.buildCronTrigger(executeTimeExpression);
    } catch (Exception e) {
      log.warn("数据定时备份任务表达式{}解析失败，定时任务不再执行", executeTimeExpression, e);
      return;
    }
    this.autoBackupFuture = this.taskScheduler.schedule(this::runAutoBackup, cronTrigger);
    log.info("数据自动备份定时任务已设置");
  }

  /**
   * 根据定时任务表达式构建定时任务触发器
   *
   * @param executeTimeExpression 定时任务表达式配置
   *
   * @return org.springframework.scheduling.support.CronTrigger 定时任务触发器
   *
   * @author spike.wang
   * @date 2022/8/8 16:11
   */
  private CronTrigger buildCronTrigger(String executeTimeExpression) {
    LocalTime executeTime = LocalTime.parse(executeTimeExpression, DataLocalBackupConfig.EXECUTE_TIME_FORMATTER);
    int hour = executeTime.getHour();
    int minute = executeTime.getMinute();
    String cronExpression = CronPatternBuilder.of()
        .setValues(Part.SECOND, 0)
        .setValues(Part.MINUTE, minute)
        .setValues(Part.HOUR, hour)
        .build();
    log.info("数据定时备份定时任务构建出的表达式为：{}", cronExpression);

    return new CronTrigger(cronExpression);
  }

  /**
   * 执行自动备份
   *
   * @author spike.wang
   * @date 2022/8/8 16:12
   */
  private void runAutoBackup() {
    autoBackupLock.lock();
    try {
      log.info("数据自动备份开始扫描");
      DataLocalBackupConfig backupConfig = this.dataConfigService.getDataLocalBackupConfig();
      if (backupConfig.getDataLocalBackupEnable() != 1) {
        log.info("数据自动备份开关未开启，任务退出");
        return;
      }

      Integer beforeDays = backupConfig.getDataLocalBackupBeforeDays();
      //从最早到晚，获取未备份的日期列表
      List<DataPartition> unBackupPartitions = this.dataPartitionService.getUnBackupPartitions(beforeDays);
      if (CollUtil.isEmpty(unBackupPartitions)) {
        log.info("{}天之前没有未备份的数据列表，任务退出", beforeDays);
        return;
      }
      log.info("数据自动备份共需处理{}天的数据", unBackupPartitions.size());
      for (DataPartition unBackupPartition : unBackupPartitions) {
        this.dataTaskService.createAutoTask(unBackupPartition, DataTaskTypeEnum.BACKUP, "数据自动备份");
      }
      log.info("数据自动备份扫描完成");
    } finally {
      autoBackupLock.unlock();
    }
  }

}
