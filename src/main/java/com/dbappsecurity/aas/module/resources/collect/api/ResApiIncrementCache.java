package com.dbappsecurity.aas.module.resources.collect.api;

import cn.hutool.core.collection.CollUtil;
import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.dbappsecurity.aas.config.ApiCollectingConfig;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResApiDeleteEvent;
import com.dbappsecurity.aas.event.ResApiMergeEvent;
import com.dbappsecurity.aas.event.ResApiToUrlEvent;
import com.dbappsecurity.aas.module.resources.ResApiRiskFragilityCountRefreshEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog;
import com.dbappsecurity.aas.module.resources.entity.ResApiLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResPersistResultVO;
import com.dbappsecurity.aas.module.resources.entity.ResPersistenceStatus;
import com.dbappsecurity.aas.module.resources.service.ResApiDataTagHitLogService;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.dbappsecurity.aas.module.resources.service.ResApiUrlBridge;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;

/**
 * API增量信息缓存管理
 *
 * @author spike.wang
 * @ClassName ResApiIncrementCache.java
 * @createTime 2024/1/18 14:12:00
 */
@Slf4j
@Component
public class ResApiIncrementCache {


  private final ResApiService resApiService;

  private final ResApiDataTagHitLogService resApiDataTagHitLogService;

  private final ResApiIncrementPersistService resApiIncrementPersistService;

  private final ResApiUrlBridge resApiUrlBridge;

  /**
   * 缓存持久化状态对象，用于任务锁定和前端状态查询
   */
  @Getter
  private final ResPersistenceStatus resPersistenceStatus;

  /**
   * API合并对应关系缓存，记录了从哪个API ID合并到了哪个API ID
   */
  private final Cache<Long, Long> apiIdMergeMapping;

  /**
   * API被转成URL的对应关系缓存，记录了从哪个API ID转成了哪个URL ID
   */
  private final Cache<Long, Long> apiToUrlMapping;

  /**
   * API缓存集合的引用，解决一边使用一边替换集合的缓存一致性问题
   */
  private final AtomicReference<Map<Long, ResApiIncrement>> resApiIncrementCacheRef;

  private final ApiCollectingConfig apiCollectingConfig;

  /**
   * 手动触发缓存入库时的线程执行器
   */
  private final TaskExecutor taskExecutor;


  public ResApiIncrementCache(ResApiService resApiService, ResApiDataTagHitLogService resApiDataTagHitLogService,
      ResApiIncrementPersistService resApiIncrementPersistService,
      ResApiUrlBridge resApiUrlBridge,
      AppConfig appConfig,
      @Qualifier(TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME) TaskExecutor taskExecutor) {
    this.resApiService = resApiService;
    this.resApiDataTagHitLogService = resApiDataTagHitLogService;
    this.resApiIncrementPersistService = resApiIncrementPersistService;
    this.resApiUrlBridge = resApiUrlBridge;
    this.taskExecutor = taskExecutor;
    this.apiCollectingConfig = appConfig.getApiCollecting();
    this.resPersistenceStatus = new ResPersistenceStatus();
    this.resApiIncrementCacheRef = new AtomicReference<>(null);
    this.rebuildResApiIncrementCache();
    this.apiIdMergeMapping = Caffeine.newBuilder()
        //过期时间在匹配服务的过期时间基础上再加1小时，尽量保证最后一批缓存到的数据入库时能读到映射关系
        .expireAfterAccess(ApiMatchService.CACHE_EXPIRE_DURATION.plusHours(1L))
        .build();
    this.apiToUrlMapping = Caffeine.newBuilder()
        //过期时间在匹配服务的过期时间基础上再加1小时，尽量保证最后一批缓存到的数据入库时能读到映射关系
        .expireAfterAccess(ApiMatchService.CACHE_EXPIRE_DURATION.plusHours(1L))
        .build();
  }


  /**
   * 重新构建API ID与增量缓存的对应关系引用，并返回上个引用
   *
   * @return java.util.Map<java.lang.Long, com.dbappsecurity.aas.module.resources.collect.api.ResApiIncrement>
   * 上个引用
   *
   * @author spike.wang
   * @date 2024/1/19 14:15
   */
  private Map<Long, ResApiIncrement> rebuildResApiIncrementCache() {
    return this.resApiIncrementCacheRef.getAndSet(new ConcurrentHashMap<>());
  }

  /**
   * API合并后的事件处理，把合并前后的API ID记录下映射关系
   *
   * @param resApiMergeEvent API合并事件
   *
   * @author spike.wang
   * @date 2024/3/12 16:00
   */
  @EventListener(ResApiMergeEvent.class)
  public void onResApiMerge(ResApiMergeEvent resApiMergeEvent) {
    Collection<String> mergedApiIdList = resApiMergeEvent.getMergedApiIdList();
    String mergeToApiId = resApiMergeEvent.getMergeToApiId();
    Long mergeToApiIdLong = Long.valueOf(mergeToApiId);
    for (String mergedApiId : mergedApiIdList) {
      Long mergeFromApiId = Long.valueOf(mergedApiId);
      if (mergeFromApiId.equals(mergeToApiIdLong)) {
        log.warn("API合并事件中，{}同时出现在合并来源与合并目标中", mergeFromApiId);
        continue;
      }
      this.apiIdMergeMapping.put(mergeFromApiId, mergeToApiIdLong);
    }
  }

  /**
   * API转URL后的事件处理，把API对应的URL ID记录下映射关系
   *
   * @param resApiToUrlEvent API转URL事件
   *
   * @author spike.wang
   * @date 2024/3/12 19:23
   */
  @EventListener(ResApiToUrlEvent.class)
  public void onResApiToUrl(ResApiToUrlEvent resApiToUrlEvent) {
    Map<String, String> apiUrlIdMapping = resApiToUrlEvent.getApiUrlIdMapping();
    for (Entry<String, String> mappingEntry : apiUrlIdMapping.entrySet()) {
      Long apiId = Long.valueOf(mappingEntry.getKey());
      Long urlId = Long.valueOf(mappingEntry.getValue());
      this.apiToUrlMapping.put(apiId, urlId);
    }
  }

  /**
   * API删除事件处理，从内存中删除此API的缓存（暂未考虑此条API刚刚正在入库或者API匹配服务尚未更新数据又匹配到了这条ID的情况，这些情况实际不会入库，后续如果多了再考虑）
   *
   * @param resApiDeleteEvent API删除事件
   *
   * @author spike.wang
   * @date 2024/4/12 15:00
   */
  @EventListener(ResApiDeleteEvent.class)
  public void onResApiDelete(ResApiDeleteEvent resApiDeleteEvent) {
    Collection<String> deleteApiIds = resApiDeleteEvent.getDeleteApiIds();
    Map<Long, ResApiIncrement> resApiIncrementCache = this.resApiIncrementCacheRef.get();
    int deleteCount = 0;
    for (String deleteApiId : deleteApiIds) {
      ResApiIncrement removed = resApiIncrementCache.remove(Long.valueOf(deleteApiId));
      if (removed != null) {
        deleteCount++;
      }
    }
    log.info("API缓存服务已处理API删除事件，内存中共删除{}条API", deleteCount);
  }

  /**
   * 程序关闭时的事件处理，退出时立即入库内存中所有的API增量数据
   *
   * @author spike.wang
   * @date 2024/3/12 19:24
   */
  @Order(EventListenerOrders.CLOSE_SINK_ALL_RES)
  // @EventListener(ContextClosedEvent.class)
  public void onShutdown() {
    log.info("程序退出时立即入库内存中所有的API增量数据");
    try {
      this.persist();
      log.info("程序退出时已把内存中API增量数据入库完成");
    } catch (Exception e) {
      log.warn("程序退出时内存中API增量数据入库出现异常", e);
    }
  }

  /**
   * 获取某个API的增量缓存，操作完成后需要主动释放
   *
   * @param resApiId API资源的ID
   *
   * @return com.dbappsecurity.aas.module.resources.collect.api.ResApiIncrement API增量缓存
   *
   * @author spike.wang
   * @date 2024/1/19 14:18
   */
  public ResApiIncrement get(Long resApiId) {
    ResApiIncrement resApiIncrement;
    do {
      Map<Long, ResApiIncrement> cacheMapping = this.resApiIncrementCacheRef.get();
      resApiIncrement = cacheMapping.computeIfAbsent(resApiId, ResApiIncrement::new);
    } while (!resApiIncrement.markForUse());

    return resApiIncrement;
  }

  /**
   * 定时任务：缓存持久化。任务时间配置由配置文件配置。定时任务与手动不会同时跑
   *
   * @author spike.wang
   * @date 2024/3/12 19:25
   */
  // @Scheduled(cron = "#{@appConfig.getApiCollecting().getPersistenceTaskCron()}")
  public void autoPersist() {
    //任务锁定成功，说明当前任务可以执行
    boolean startLockSuccess = this.resPersistenceStatus.lockForPersistence();
    if (!startLockSuccess) {
      log.info("API资源缓存入库正在执行中，本次任务退出");
      return;
    }

    log.info("API资源自动入库开始");
    try {
      this.persist();
    } catch (Exception e) {
      log.warn("API资源缓存自动入库出现未知异常", e);
    } finally {
      EventPublisher.publishEventAsync(new ResApiRiskFragilityCountRefreshEvent());
      this.resPersistenceStatus.unlockAfterPersistence();
    }
    log.info("API资源自动入库结束");
  }

  /**
   * API增量缓存手动触发入库。入库为异步入库，不会在触发的方法的线程上跑
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResPersistResultVO 手动触发结果
   *
   * @author spike.wang
   * @date 2024/3/12 19:34
   */
  public ResPersistResultVO manualPersist() {
    int estimatedCount = CollUtil.size(this.resApiIncrementCacheRef.get());
    log.info("API资源手动入库预计将入库{}条", estimatedCount);

    boolean startLockSuccess = this.resPersistenceStatus.lockForPersistence();
    if (!startLockSuccess) {
      return new ResPersistResultVO()
          .setResPersistStart(false)
          .setResPersistDescription("资源缓存正在入库中，请等待入库完成");
    }

    log.info("API资源缓存手动入库开始");
    this.taskExecutor.execute(() -> {
      try {
        this.persist();
        log.info("API资源缓存手动入库结束");
      } catch (Exception e) {
        log.warn("API资源缓存手动入库出现未知异常", e);
      } finally {
        EventPublisher.publishEventAsync(new ResApiRiskFragilityCountRefreshEvent());
        this.resPersistenceStatus.unlockAfterPersistence();
      }
    });

    return new ResPersistResultVO()
        .setResPersistStart(true)
        .setResPersistEstimatedCount(estimatedCount);
  }

  /**
   * 缓存持久化任务入口
   *
   * @author spike.wang
   * @date 2024/3/12 19:51
   */
  private void persist() {
    //把空集合替代掉原有的缓存集合，把旧的缓存集合拿来入库
    Map<Long, ResApiIncrement> persistingCache = this.rebuildResApiIncrementCache();
    log.info("API增量数据即将入库{}条", persistingCache.size());
    //一次入库出现异常后不会主动等待，而是主动放弃等下次重试。重试次数在配置文件中
    Integer maxRetryTimes = this.apiCollectingConfig.getPersistenceMaxRetryTimes();
    for (
        int i = 0;
      //重试次数没有达到最大，且缓存集合中依旧有数据，则继续重试
        i < maxRetryTimes && !persistingCache.isEmpty();
        i++
    ) {
      this.persistCacheMap(persistingCache, i + 1);
    }

    if (!persistingCache.isEmpty()) {
      //如果缓存集合中依然有数据，说明重试次数已经达到最大了，主动丢弃数据
      for (ResApiIncrement droppedResApiIncrement : persistingCache.values()) {
        log.warn(
            "API增量数据本次入库结束，内存中的API增量数据{}仍未入库，但重试次数已达最大（{}次），主动丢弃数据避免无限重试占用内存。"
                + "应用ID {}，HTTP方法{}，最后一条路径{}",
            droppedResApiIncrement.getApiId(), maxRetryTimes, droppedResApiIncrement.getDebugAppId(),
            droppedResApiIncrement.getDebugHttpMethod(), droppedResApiIncrement.getDebugReqUrl());
      }
    }
  }

  /**
   * 持久化缓存Map，Map为缓存全量集合。单条API的缓存持久化完成后则从集合中删除
   *
   * @param persistingCache 缓存全量Map
   * @param retryTimes      当前重试次数，用于输出日志
   *
   * @author spike.wang
   * @date 2024/3/12 20:02
   */
  private void persistCacheMap(Map<Long, ResApiIncrement> persistingCache, int retryTimes) {
    //上次入库日志输出时间，输出进度一分钟一次
    long lastLogPrintTime = System.currentTimeMillis();
    Iterator<Entry<Long, ResApiIncrement>> cacheEntryIterator = persistingCache.entrySet().iterator();
    while (cacheEntryIterator.hasNext()) {
      ResApiIncrement resApiIncrement = cacheEntryIterator.next().getValue();
      //持久化是否完成
      boolean persistFinish;
      try {
        //缓存入库
        persistFinish = this.persistResApiIncrement(resApiIncrement);
      } catch (Exception e) {
        log.warn("API资源增量数据{}入库第{}次尝试出现异常", resApiIncrement.getApiId(), retryTimes, e);
        persistFinish = false;
      }
      if (persistFinish) {
        cacheEntryIterator.remove();
        if (retryTimes > 1) {
          log.info("API资源增量数据{}入库在第{}次尝试成功", resApiIncrement.getApiId(), retryTimes);
        }
      }
      //当前时间，只要距离上次输出超过了1分钟就打一次日志并重置时间，实现一分钟打一次的效果
      long now = System.currentTimeMillis();
      if (now - lastLogPrintTime > 60_000L) {
        log.info("API增量数据入库剩余{}条", persistingCache.size());
        lastLogPrintTime = now;
      }
    }
  }

  /**
   * 入库单条API缓存
   *
   * @param resApiIncrement API增量缓存
   *
   * @return boolean true - 缓存入库成功，false - 缓存入库失败
   *
   * @author spike.wang
   * @date 2024/3/12 20:05
   */
  public boolean persistResApiIncrement(ResApiIncrement resApiIncrement) {
    boolean lockSuccess;
    try {
      //此条缓存可能当前仍然被消费线程引用使用，此时加个超大信号量，如果信号量持有成功，则说明此条缓存已经被消费线程释放
      //最大等待500ms，超时了则说明消费线程需要的时间比较长，暂时忽略此条，等待下次入库
      lockSuccess = resApiIncrement.markForPersist(500L, TimeUnit.MILLISECONDS);
    } catch (InterruptedException e) {
      log.warn("API增量缓存入库等待缓存使用完毕时被中断，已忽略", e);
      Thread.currentThread().interrupt();
      lockSuccess = false;
    }

    if (!lockSuccess) {
      log.debug("API {} 增量缓存入库时仍在使用，等下个循环", resApiIncrement.getApiId());
      return false;
    }

    //开始根据API ID查找API，API可能会被合并，合并的情况下API ID会被指向新的。因此这里使用引用来包裹API ID，实现可更新的效果
    AtomicReference<Long> apiIdRef = new AtomicReference<>(resApiIncrement.getApiId());
    ResApi resApi = this.getExistingOrMergedResApi(apiIdRef);
    if (resApi == null) {
      //根据API ID没找到API资源，可能这个API已经不是API，而是URL。找一下如果是URL则走URL入库
      Long urlId = this.apiToUrlMapping.getIfPresent(apiIdRef.get());
      if (urlId != null) {
        //API被转成了URL，走URL入库
        log.info("API增量缓存 {} 转移到URL {} 入库", apiIdRef.get(), urlId);
        return this.resApiUrlBridge.persistApiToUrl(resApiIncrement, urlId);
      }
      //根据API ID没找到API资源，可能出现意外，该打的日志都打了，下次循环再重试
      return false;
    }

    //找到了API资源，更新一下缓存的API ID
    resApiIncrement.setApiId(apiIdRef.get());

    if (!resApiIncrement.isResApiPersisted()) {
      //API资源本身没有被入库过，则入库
      boolean persistSuccess = this.persistResApi(resApiIncrement, resApi);
      if (!persistSuccess) {
        return false;
      }
      resApiIncrement.setResApiPersisted(true);
    }

    if (!resApiIncrement.isDataTagHitPersisted()) {
      //API去重数据没有入库过，则入库
      boolean persistSuccess = this.persistDataTagHitLog(resApiIncrement, apiIdRef.get());
      if (!persistSuccess) {
        return false;
      }
      resApiIncrement.setDataTagHitPersisted(true);
    }

    return true;
  }

  /**
   * API资源本身入库
   *
   * @param resApiIncrement 当前处理的API增量缓存
   * @param resApi          从库中找到的API资源
   *
   * @return boolean true - API资源本身入库完成，false - API资源本身未入库，可能出现冲突
   *
   * @author spike.wang
   * @date 2024/3/12 20:13
   */
  private boolean persistResApi(ResApiIncrement resApiIncrement, ResApi resApi) {
    //API生命周期打标配置x
    ResApiLifeCycleConfig resApiLifeCycleConfig = this.resApiService.getResApiLifeCycleConfig();
    //把库中的API资源与内存中的缓存合并，生成可供入库的API资源
    ResApi updateResApiEntity = resApiIncrement.mergeUpdateResApi(resApi, resApiLifeCycleConfig);
    //API资源写库。写库失败如果有数据库异常则直接往外抛，抛到处理单条缓存的入口处
    boolean persistSuccess = this.resApiIncrementPersistService.persistResApi(updateResApiEntity);
    if (!persistSuccess) {
      log.warn("API {} 增量信息入库时无法更新成功，可能API合并一直未结束", resApi.getApiId());
      return false;
    }
    log.debug("API {} 增量信息已入库", resApi.getApiId());

    return true;
  }

  /**
   * 入库API的去重数据对象
   *
   * @param resApiIncrement 当前正在处理的API增量缓存
   * @param apiId           此条API的ID
   *
   * @return boolean true - 入库成功，false - 入库出现意外，可能数据被其他线程更新
   *
   * @author spike.wang
   * @date 2024/3/12 20:20
   */
  private boolean persistDataTagHitLog(ResApiIncrement resApiIncrement, Long apiId) {
    ResApi resApi = this.getExistingOrMergedResApi(new AtomicReference<>(apiId), ResApi.API_ID,
        ResApi.API_NO_REPEAT_DATA_VOLUME, ResApi.UPDATE_TIME);
    if (resApi == null) {
      //API入库了，但入库到去重数据时找不到这条API了，该打的日志都打了，直接放弃，进入下一次循环
      return false;
    }

    String apiIdString = resApi.getApiId();
    //库中的数据
    ResApiDataTagHitLog existingDataTagHitLog = this.resApiDataTagHitLogService.getOrBuildByResApiId(apiIdString);
    //用来拼接更新条件的API。此API只用于更新去重数据量字段
    ResApi updateDataNumApi = new ResApi()
        .setApiId(apiIdString)
        .setUpdateTime(resApi.getUpdateTime());
    //把库中的去重数据和内存中的合并，并生成去重数据总量
    ResApiDataTagHitLog updateResApiEntity = resApiIncrement.mergeDataTagHitDetail(existingDataTagHitLog,
        updateDataNumApi);
    //去重数据相关入库
    boolean persistSuccess = this.resApiIncrementPersistService.persistDataTagHitLog(updateResApiEntity,
        updateDataNumApi);
    if (!persistSuccess) {
      log.warn("API {} 去重数据信息无法更新成功，可能API合并一直未结束", apiIdString);
      return false;
    }
    log.debug("API {} 去重数据信息已入库", apiIdString);

    return true;
  }

  /**
   * 根据API ID，从数据库中找到对应的API资源，如果未找到，则顺着内存中的合并信息往下找。拿到合并信息之后，优先找数据库中的API资源，如果没找到则根据新ID继续找合并信息
   *
   * @param apiIdRef 要查找的API ID的引用。如果发生了API合并，导致API被指向新的ID，此引用可能会被更新。
   * @param columns  要查出的列名，为空则查全部列
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApi 此API ID对应的API资源或合并到的API资源
   *
   * @author spike.wang
   * @date 2024/1/21 19:23
   */
  private ResApi getExistingOrMergedResApi(AtomicReference<Long> apiIdRef, String... columns) {
    //要搜索的API被合并到了哪个API ID
    Long apiIdBeforeUpdate = apiIdRef.get();

    //检查过的ID列表，如果一个ID出现在了这里面，说明曾经检查过，不需要再检查了。避免合并关系出现循环
    Set<Long> checkedIdSet = new HashSet<>();
    ResApi resApi;
    do {
      // 根据API ID找对应的API资源，只要找到了则直接终止循环
      resApi = this.resApiService.getByIdWithSelectiveColumns(apiIdRef.get(), columns);
      if (resApi == null) {
        //记录下曾经出现过的API ID，避免循环
        checkedIdSet.add(apiIdRef.get());
        //根据API ID找他是不是被合并了，如果被合并了则找他对应哪条API ID
        Long mergeToApiId = this.apiIdMergeMapping.getIfPresent(apiIdRef.get());
        if (mergeToApiId != null && !checkedIdSet.contains(mergeToApiId)) {
          //有合并记录，且没有循环的情况下，更新API ID，继续往后找
          apiIdRef.set(mergeToApiId);
        } else {
          //只有当待搜索的API ID非空时，才进行下一轮搜索。如果根据当前的ID找不到API资源，且没有合并记录，则直接终止搜索
          break;
        }
      }
    } while (resApi == null);

    if (resApi != null) {
      //找到了API记录
      if (Objects.equals(apiIdBeforeUpdate, apiIdRef.get())) {
        // 找到了API记录且未发生合并（大部分情况，只需要打debug日志即可）
        log.debug("API资源增量入库时根据ID {} 已找到对应的API资源", apiIdBeforeUpdate);
      } else {
        // 找到了API记录且发生了合并
        log.info("API资源增量入库时ID {} 被合并到 {}", apiIdBeforeUpdate, apiIdRef.get());
      }
    } else if (Objects.equals(apiIdBeforeUpdate, apiIdRef.get())) {
      // API没有发生合并，且没有找到API记录
      log.warn("API资源增量入库时根据ID {} 未找到对应的API资源，且没有找到内存中的合并关系",
          apiIdBeforeUpdate);
    } else {
      // API发生了合并，且没有找到API记录
      log.warn(
          "API资源增量入库时，根据ID {} 找到了合并到的新ID {}，但此ID在数据库中没有找到记录，"
              + "且内存中也没有找到更深一层的合并关系",
          apiIdBeforeUpdate, apiIdRef.get());
    }

    return resApi;
  }


}
