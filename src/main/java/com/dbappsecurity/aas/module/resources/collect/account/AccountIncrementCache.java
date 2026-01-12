package com.dbappsecurity.aas.module.resources.collect.account;

import cn.hutool.core.collection.CollUtil;
import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.dbappsecurity.aas.config.AccountCollectingConfig;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.ResAccountDeleteEvent;
import com.dbappsecurity.aas.module.resources.entity.ResPersistResultVO;
import com.dbappsecurity.aas.module.resources.entity.ResPersistenceStatus;
import com.dbappsecurity.aas.module.resources.service.ResAccountPersonRelateService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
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
 * 账号资源增量缓存中心
 *
 * @author spike.wang
 * @ClassName AccountIncrementCache.java
 * @createTime 2024/3/21 13:56:00
 */
@Slf4j
@Component
public class AccountIncrementCache {

  private final AccountIncrementPersistService accountIncrementPersistService;

  private final AccountCollectingConfig accountCollectingConfig;

  private final ResAccountPersonRelateService resAccountPersonRelateService;

  /**
   * 缓存持久化状态对象，用于任务锁定和前端状态查询
   */
  @Getter
  private final ResPersistenceStatus resPersistenceStatus;

  /**
   * 引用：账号资源ID与增量缓存的对应关系
   */
  private final AtomicReference<Map<Long, AccountIncrement>> resAccountIncrementCacheRef;

  /**
   * 手动触发入库时后台执行任务的执行器
   */
  private final TaskExecutor taskExecutor;


  public AccountIncrementCache(AccountIncrementPersistService accountIncrementPersistService, AppConfig appConfig,
      ResAccountPersonRelateService resAccountPersonRelateService,
      @Qualifier(TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME) TaskExecutor taskExecutor) {
    this.accountIncrementPersistService = accountIncrementPersistService;
    this.accountCollectingConfig = appConfig.getAccountCollecting();
    this.resAccountPersonRelateService = resAccountPersonRelateService;
    this.taskExecutor = taskExecutor;

    this.resPersistenceStatus = new ResPersistenceStatus();
    this.resAccountIncrementCacheRef = new AtomicReference<>();
    this.rebuildIncrementCache();
  }

  /**
   * 创建新的缓存集合，替换掉已有的集合，并返回旧的集合
   *
   * @return java.util.Map<java.lang.Long,
      * com.dbappsecurity.aas.module.resources.collect.account.AccountIncrement> 替换之前的集合
   *
   * @author spike.wang
   * @date 2024/3/13 1:00
   */
  private Map<Long, AccountIncrement> rebuildIncrementCache() {
    return this.resAccountIncrementCacheRef.getAndSet(new ConcurrentHashMap<>());
  }

  /**
   * 根据账号ID获取账号缓存。获取时缓存即加锁成功，外层使用后必须释放
   *
   * @param accountId 账号ID
   *
   * @return com.dbappsecurity.aas.module.resources.collect.account.AccountIncrement 对应的账号增量缓存
   *
   * @author spike.wang
   * @date 2024/3/13 1:01
   */
  public AccountIncrement get(Long accountId) {
    AccountIncrement accountIncrement;
    do {
      Map<Long, AccountIncrement> incrementMap = this.resAccountIncrementCacheRef.get();
      accountIncrement = incrementMap.computeIfAbsent(accountId, AccountIncrement::new);
    } while (!accountIncrement.markForUse());

    return accountIncrement;
  }


  /**
   * 定时任务：定期入库账号缓存
   *
   * @author spike.wang
   * @date 2024/3/13 1:01
   */
  @Scheduled(cron = "#{@appConfig.getAccountCollecting().getPersistenceTaskCron()}")
  public void autoPersist() {
    //任务锁定成功，说明当前任务可以执行
    boolean startLockSuccess = this.resPersistenceStatus.lockForPersistence();
    if (!startLockSuccess) {
      log.info("账号资源缓存入库正在执行中，本次任务退出");
      return;
    }

    log.info("账号资源自动入库开始");
    try {
      this.persist();
    } catch (Exception e) {
      log.warn("账号资源缓存自动入库出现未知异常", e);
    } finally {
      this.resPersistenceStatus.unlockAfterPersistence();
    }
    log.info("账号资源自动入库结束");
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
    int estimatedCount = CollUtil.size(this.resAccountIncrementCacheRef.get());
    log.info("账号资源手动入库预计将入库{}条", estimatedCount);

    boolean startLockSuccess = this.resPersistenceStatus.lockForPersistence();
    if (!startLockSuccess) {
      return new ResPersistResultVO()
          .setResPersistStart(false)
          .setResPersistDescription("资源缓存正在入库中，请等待入库完成");
    }

    log.info("账号资源缓存手动入库开始");
    this.taskExecutor.execute(() -> {
      try {
        this.persist();
        log.info("账号资源缓存手动入库结束");
      } catch (Exception e) {
        log.warn("账号资源缓存手动入库出现未知异常", e);
      } finally {
        this.resPersistenceStatus.unlockAfterPersistence();
      }
    });

    return new ResPersistResultVO()
        .setResPersistStart(true)
        .setResPersistEstimatedCount(estimatedCount);
  }

  /**
   * 账号资源删除事件处理，从内存中删除这些账号对应的缓存。此处暂未考虑仍在使用中的极限情况下账号资源未删除得问题，后续遇到了再说
   *
   * @param resAccountDeleteEvent 账号资源删除事件
   *
   * @author spike.wang
   * @date 2024/4/15 16:39
   */
  @EventListener(ResAccountDeleteEvent.class)
  public void onAccountDelete(ResAccountDeleteEvent resAccountDeleteEvent) {
    Collection<String> deleteAccountIds = resAccountDeleteEvent.getDeleteAccountIds();
    Map<Long, AccountIncrement> incrementMap = this.resAccountIncrementCacheRef.get();
    int deleteCount = 0;
    for (String deleteAccountId : deleteAccountIds) {
      Long deleteAccountIdLong = Long.valueOf(deleteAccountId);
      AccountIncrement removed = incrementMap.remove(deleteAccountIdLong);
      if (removed != null) {
        deleteCount++;
      }
    }
    log.info("账号缓存服务完成账号删除事件的处理，内存中删除了{}条缓存", deleteCount);
  }


  /**
   * 程序关闭时的事件处理，退出时立即入库内存中所有的账号增量数据
   *
   * @author spike.wang
   * @date 2024/3/12 19:24
   */
  @Order(EventListenerOrders.CLOSE_SINK_ALL_RES)
  @EventListener(ContextClosedEvent.class)
  public void onShutdown() {
    log.info("程序退出时立即入库内存中所有的账号增量数据");
    try {
      this.persist();
      log.info("程序退出时已把内存中账号增量数据入库完成");
    } catch (Exception e) {
      log.warn("程序退出时内存中账号增量数据入库出现异常", e);
    }
  }

  /**
   * 账号资源入库任务总入口
   *
   * @author spike.wang
   * @date 2024/3/13 1:09
   */
  private void persist() {
    //重建账号缓存集合，旧集合拿来入库
    Map<Long, AccountIncrement> persistingCache = this.rebuildIncrementCache();
    log.info("账号增量数据即将入库{}条", persistingCache.size());
    //遍历一次缓存集合，即为一次尝试，此为最大重试次数
    Integer maxRetryTimes = this.accountCollectingConfig.getPersistenceMaxRetryTimes();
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
      for (AccountIncrement droppedAccountIncrement : persistingCache.values()) {
        log.warn(
            "账号增量数据本次入库结束，内存中的账号增量数据{}仍未入库，但重试次数已达最大（{}次），主动丢弃数据避免无限重试占用内存。"
                + "应用ID {}，账号值{}",
            droppedAccountIncrement.getAccountId(), maxRetryTimes, droppedAccountIncrement.getDebugAppId(),
            droppedAccountIncrement.getDebugAccountValue());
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
  private void persistCacheMap(Map<Long, AccountIncrement> persistingCache, int retryTimes) {
    //上次入库日志输出时间，输出进度一分钟一次
    long lastLogPrintTime = System.currentTimeMillis();
    Iterator<Entry<Long, AccountIncrement>> cacheEntryIterator = persistingCache.entrySet().iterator();
    List<Long> successAccountIds = new ArrayList<>(persistingCache.size());
    while (cacheEntryIterator.hasNext()) {
      AccountIncrement accountIncrement = cacheEntryIterator.next().getValue();
      boolean persistFinish;
      try {
        persistFinish = this.accountIncrementPersistService.persistResAccountIncrement(accountIncrement);
      } catch (Exception e) {
        log.warn("账号资源增量数据{}入库第{}次尝试出现异常", accountIncrement.getAccountId(), retryTimes, e);
        persistFinish = false;
      }
      if (persistFinish) {
        successAccountIds.add(accountIncrement.getAccountId());
        cacheEntryIterator.remove();
        if (retryTimes > 1) {
          log.info("账号资源增量数据{}入库在第{}次尝试成功", accountIncrement.getAccountId(), retryTimes);
        }
      }
      //当前时间，只要距离上次输出超过了1分钟就打一次日志并重置时间，实现一分钟打一次的效果
      long now = System.currentTimeMillis();
      if (now - lastLogPrintTime > 60_000L) {
        log.info("账号增量数据入库剩余{}条", persistingCache.size());
        lastLogPrintTime = now;
      }
    }
    if (!successAccountIds.isEmpty()) {
      try {
        int relateSaveCount = this.resAccountPersonRelateService.batchSaveAccountPersonRelateIgnoreConflict(
            successAccountIds);
        log.debug("账号资源增量数据关联人员信息新增{}条", relateSaveCount);
      } catch (Exception e) {
        log.warn("账号资源增量数据关联人员信息入库出现异常，丢失{}条", successAccountIds.size(), e);
      }
    }
  }

}
