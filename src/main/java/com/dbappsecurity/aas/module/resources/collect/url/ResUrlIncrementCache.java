package com.dbappsecurity.aas.module.resources.collect.url;

import cn.hutool.core.collection.CollUtil;
import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.UrlCollectingConfig;
import com.dbappsecurity.aas.event.ResUrlDeleteEvent;
import com.dbappsecurity.aas.module.resources.entity.ResPersistResultVO;
import com.dbappsecurity.aas.module.resources.entity.ResPersistenceStatus;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * URL资源增量缓存统一控制
 *
 * @author spike.wang
 * @ClassName ResUrlIncrementCache.java
 * @createTime 2024/2/20 16:59:00
 */
@Slf4j
@Component
public class ResUrlIncrementCache {

  /**
   * 缓存持久化状态对象，用于任务锁定和前端状态查询
   */
  @Getter
  private final ResPersistenceStatus resPersistenceStatus;

  /**
   * 引用：URL ID与增量集合的对应关系
   */
  private final AtomicReference<Map<Long, ResUrlIncrement>> resUrlIncrementCacheRef;

  private final UrlCollectingConfig urlCollectingConfig;

  /**
   * 手动触发入库时后台执行任务的执行器
   */
  private final TaskExecutor taskExecutor;

  private final ResUrlIncrementPersistService resUrlIncrementPersistService;

  public ResUrlIncrementCache(AppConfig appConfig,
      @Qualifier(TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME) TaskExecutor taskExecutor,
      ResUrlIncrementPersistService resUrlIncrementPersistService) {
    this.taskExecutor = taskExecutor;
    this.urlCollectingConfig = appConfig.getUrlCollecting();
    this.resUrlIncrementPersistService = resUrlIncrementPersistService;
    this.resPersistenceStatus = new ResPersistenceStatus();
    this.resUrlIncrementCacheRef = new AtomicReference<>();
    this.rebuildIncrementCache();
  }


  /**
   * 创建新的缓存集合，替换掉已有的集合，并返回旧的集合
   *
   * @return java.util.Map<java.lang.Long, com.dbappsecurity.aas.module.resources.collect.url.ResUrlIncrement>
   * 替换之前的集合
   *
   * @author spike.wang
   * @date 2024/3/13 1:00
   */
  private Map<Long, ResUrlIncrement> rebuildIncrementCache() {
    return this.resUrlIncrementCacheRef.getAndSet(new ConcurrentHashMap<>());
  }

  /**
   * 根据URL ID获取URL缓存。获取时缓存即加锁成功，外层使用后必须释放
   *
   * @param urlId URL ID
   *
   * @return com.dbappsecurity.aas.module.resources.collect.url.ResUrlIncrement 对应的URL增量缓存
   *
   * @author spike.wang
   * @date 2024/3/13 1:01
   */
  public ResUrlIncrement get(Long urlId) {
    ResUrlIncrement resUrlIncrement;
    do {
      Map<Long, ResUrlIncrement> incrementMap = this.resUrlIncrementCacheRef.get();
      resUrlIncrement = incrementMap.computeIfAbsent(urlId, ResUrlIncrement::new);
    } while (!resUrlIncrement.markForUse());

    return resUrlIncrement;
  }

  /**
   * 定时任务：定期入库URL缓存
   *
   * @author spike.wang
   * @date 2024/3/13 1:01
   */
  @Scheduled(cron = "#{@appConfig.getUrlCollecting().getPersistenceTaskCron()}")
  public void autoPersist() {
    //任务锁定成功，说明当前任务可以执行
    boolean startLockSuccess = this.resPersistenceStatus.lockForPersistence();
    if (!startLockSuccess) {
      log.info("URL资源缓存入库正在执行中，本次任务退出");
      return;
    }

    log.info("URL资源自动入库开始");
    try {
      this.persist();
    } catch (Exception e) {
      log.warn("URL资源缓存自动入库出现未知异常", e);
    } finally {
      this.resPersistenceStatus.unlockAfterPersistence();
    }
    log.info("URL资源自动入库结束");
  }

  /**
   * 手动入库触发，触发成功后在后台入库
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResPersistResultVO 手动触发结果
   *
   * @author spike.wang
   * @date 2024/3/13 1:08
   */
  public ResPersistResultVO manualPersist() {
    int estimatedCount = CollUtil.size(this.resUrlIncrementCacheRef.get());
    log.info("URL资源手动入库预计将入库{}条", estimatedCount);

    boolean startLockSuccess = this.resPersistenceStatus.lockForPersistence();
    if (!startLockSuccess) {
      return new ResPersistResultVO()
          .setResPersistStart(false)
          .setResPersistDescription("资源缓存正在入库中，请等待入库完成");
    }

    log.info("URL资源缓存手动入库开始");
    this.taskExecutor.execute(() -> {
      try {
        this.persist();
        log.info("URL资源缓存手动入库结束");
      } catch (Exception e) {
        log.warn("URL资源缓存手动入库出现未知异常", e);
      } finally {
        this.resPersistenceStatus.unlockAfterPersistence();
      }
    });

    return new ResPersistResultVO()
        .setResPersistStart(true)
        .setResPersistEstimatedCount(estimatedCount);
  }

  /**
   * URL资源删除事件处理，把内存中这些URL增量缓存删除。暂不考虑一边匹配一边入库的极限情况，实际这种数据入不了库，等问题严重了再处理
   *
   * @param resUrlDeleteEvent URL资源删除事件
   *
   * @author spike.wang
   * @date 2024/4/15 16:47
   */
  @EventListener(ResUrlDeleteEvent.class)
  public void onResUrlDelete(ResUrlDeleteEvent resUrlDeleteEvent) {
    Collection<String> deleteUrlIds = resUrlDeleteEvent.getDeleteUrlIds();
    Map<Long, ResUrlIncrement> incrementMap = this.resUrlIncrementCacheRef.get();
    int deleteCount = 0;
    for (String deleteUrlId : deleteUrlIds) {
      ResUrlIncrement removed = incrementMap.remove(Long.valueOf(deleteUrlId));
      if (removed != null) {
        deleteCount++;
      }
    }
    log.info("URL缓存服务已完成URL资源删除事件处理，从内存中共删除{}条URL资源缓存", deleteCount);
  }

  /**
   * 程序关闭时的事件处理，退出时立即入库内存中所有的URL增量数据
   *
   * @author spike.wang
   * @date 2024/3/12 19:24
   */
  @Order(EventListenerOrders.CLOSE_SINK_ALL_RES)
  @EventListener(ContextClosedEvent.class)
  public void onShutdown() {
    log.info("程序退出时立即入库内存中所有的URL增量数据");
    try {
      this.persist();
      log.info("程序退出时已把内存中URL增量数据入库完成");
    } catch (Exception e) {
      log.warn("程序退出时内存中URL增量数据入库出现异常", e);
    }
  }

  /**
   * URL资源入库任务总入口
   *
   * @author spike.wang
   * @date 2024/3/13 1:09
   */
  private void persist() {
    //重建URL缓存集合，旧集合拿来入库
    Map<Long, ResUrlIncrement> persistingCache = this.rebuildIncrementCache();
    log.info("URL增量数据即将入库{}条", persistingCache.size());
    //遍历一次缓存集合，即为一次尝试，此为最大重试次数
    Integer maxRetryTimes = this.urlCollectingConfig.getPersistenceMaxRetryTimes();
    for (
        int i = 0;
      //再次重试的条件：缓存集合非空，并且还没达到最大重试次数
        i < maxRetryTimes && !persistingCache.isEmpty();
        i++
    ) {
      this.persistCacheMap(persistingCache, i + 1);
    }

    if (!persistingCache.isEmpty()) {
      //重试之后，集合仍然非空，说明次数已达最大
      for (ResUrlIncrement droppedResUrlIncrement : persistingCache.values()) {
        log.warn(
            "URL增量数据本次入库结束，内存中的URL增量数据{}仍未入库，但重试次数已达最大（{}次），主动丢弃数据避免无限重试占用内存。"
                + "应用ID {}，HTTP方法{}，最后一条URL路径{}",
            droppedResUrlIncrement.getUrlId(), maxRetryTimes, droppedResUrlIncrement.getDebugAppId(),
            droppedResUrlIncrement.getDebugHttpMethod(), droppedResUrlIncrement.getDebugReqUrl());
      }
    }
  }

  /**
   * 入库整个缓存集合，是一次重试的单元
   *
   * @param persistingCache 缓存集合
   * @param retryTimes      当前重试的次数，用于日志打印
   *
   * @author spike.wang
   * @date 2024/3/13 1:17
   */
  private void persistCacheMap(Map<Long, ResUrlIncrement> persistingCache, int retryTimes) {
    //上次入库日志输出时间，输出进度一分钟一次
    long lastLogPrintTime = System.currentTimeMillis();
    Iterator<Entry<Long, ResUrlIncrement>> cacheEntryIterator = persistingCache.entrySet().iterator();
    while (cacheEntryIterator.hasNext()) {
      ResUrlIncrement resUrlIncrement = cacheEntryIterator.next().getValue();
      boolean persistFinish;
      try {
        persistFinish = this.resUrlIncrementPersistService.persistResUrlIncrement(resUrlIncrement);
      } catch (Exception e) {
        log.warn("URL资源增量数据{}入库第{}次尝试出现异常", resUrlIncrement.getUrlId(), retryTimes, e);
        persistFinish = false;
      }
      if (persistFinish) {
        cacheEntryIterator.remove();
        if (retryTimes > 1) {
          log.info("URL资源增量数据{}入库在第{}次尝试成功", resUrlIncrement.getUrlId(), retryTimes);
        }
      }
      //当前时间，只要距离上次输出超过了1分钟就打一次日志并重置时间，实现一分钟打一次的效果
      long now = System.currentTimeMillis();
      if (now - lastLogPrintTime > 60_000L) {
        log.info("URL增量数据入库剩余{}条", persistingCache.size());
        lastLogPrintTime = now;
      }
    }
  }


}
