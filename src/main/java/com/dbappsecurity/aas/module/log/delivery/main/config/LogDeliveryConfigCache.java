package com.dbappsecurity.aas.module.log.delivery.main.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.dbappsecurity.aas.event.ConfigImportEvent;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryEvent;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf;
import com.dbappsecurity.aas.module.log.delivery.info.service.LogDeliveryInfService;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTask;
import com.dbappsecurity.aas.module.log.delivery.task.service.LogDeliveryTaskService;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

/**
 * 日志外送配置缓存
 *
 * @author spike.wang
 * @ClassName LogDeliveryConfigCache.java
 * @createTime 2022/5/27 15:35:00
 */
@Slf4j
@Service
public class LogDeliveryConfigCache {


  private final LogDeliveryInfService logDeliveryInfService;


  private final LogDeliveryTaskService logDeliveryTaskService;

  private final Lock cacheLock;

  private final TaskScheduler lazyCloseScheduler;

  private List<LogDeliveryTaskInstance> taskInstanceListCache;

  public LogDeliveryConfigCache(
      LogDeliveryInfService logDeliveryInfService,
      LogDeliveryTaskService logDeliveryTaskService,
      TaskScheduler taskScheduler) {
    this.logDeliveryInfService = logDeliveryInfService;
    this.logDeliveryTaskService = logDeliveryTaskService;
    this.cacheLock = new ReentrantLock();
    this.lazyCloseScheduler = taskScheduler;
  }


  @SuppressWarnings("java:S2093") //构建出来的日志外送客户端不需要关闭，等缓存清空时延迟关闭
  public List<LogDeliveryTaskInstance> getTaskInstanceList() {
    if (this.taskInstanceListCache == null) {
      this.cacheLock.lock();
      try {
        if (this.taskInstanceListCache == null) {
          List<LogDeliveryTask> taskList = this.logDeliveryTaskService.list();
          this.taskInstanceListCache = taskList.stream()
              .map(task -> {
                String logDeliveryInfId = task.getLogDeliveryInfId();
                LogDeliveryInf interfaceConfig = this.logDeliveryInfService.getById(logDeliveryInfId);

                return new LogDeliveryTaskInstance(task, interfaceConfig);
              })
              .toList();
        }
      } catch (Exception e) {
        log.warn("查询日志外送任务失败，已忽略日志外送的执行");
      } finally {
        this.cacheLock.unlock();
      }
    }

    return this.taskInstanceListCache;
  }

  /**
   * 清理任务缓存，延迟1分钟关闭旧的客户端。在日志外送配置更新后、配置导入后触发。
   *
   * @author spike.wang
   * @date 2024/6/3 10:09
   */
  @EventListener({LogDeliveryEvent.class, ConfigImportEvent.class})
  public void clearTaskCache() {
    this.cacheLock.lock();
    List<LogDeliveryTaskInstance> oldCache;
    try {
      oldCache = this.taskInstanceListCache;
      this.taskInstanceListCache = null;
      log.info("日志外送配置缓存已清空");
    } finally {
      this.cacheLock.unlock();
    }

    if (CollUtil.isNotEmpty(oldCache)) {
      Instant closeTime = Instant.now().plusSeconds(60);
      this.lazyCloseScheduler.schedule(() -> {
        for (LogDeliveryTaskInstance logDeliveryTaskInstance : oldCache) {
          try {
            logDeliveryTaskInstance.close();
            log.info("日志外送任务【{}】已关闭", logDeliveryTaskInstance.getTask().getLogDeliveryTaskName());
          } catch (Exception e) {
            log.warn("日志外送任务【{}】关闭失败，已忽略", logDeliveryTaskInstance.getTask().getLogDeliveryTaskName(), e);
          }
        }
      }, closeTime);

      log.info("日志外送将在{}关闭{}条任务", LocalDateTimeUtil.formatNormal(LocalDateTimeUtil.of(closeTime)), oldCache.size());
    }
  }


}
