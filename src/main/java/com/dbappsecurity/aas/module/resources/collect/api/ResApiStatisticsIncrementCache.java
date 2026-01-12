package com.dbappsecurity.aas.module.resources.collect.api;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.config.ApiCollectingConfig;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.ResApiDeleteEvent;
import com.dbappsecurity.aas.event.ResApiMergeEvent;
import com.dbappsecurity.aas.event.ResApiToUrlEvent;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.resources.collect.common.CacheRandomExpiry;
import com.dbappsecurity.aas.module.resources.entity.ResAggUrlToApiEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiActiveEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog;
import com.dbappsecurity.aas.module.resources.entity.ResApiLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResPersistenceStatus;
import com.dbappsecurity.aas.module.resources.entity.ResUrlStatisticsAggBO;
import com.dbappsecurity.aas.module.resources.service.ResApiDataTagHitLogService;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.dbappsecurity.aas.module.resources.service.ResApiUrlBridge;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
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
import java.util.stream.Collectors;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * API统计缓存管理
 *
 * @author stream.shen
 * @ClassName ResApiStatisticsIncrementCache.java
 * @createTime 2024/11/8 17:51:00
 */
@Data
@Slf4j
@Component
public class ResApiStatisticsIncrementCache {

  private final ResPersistenceStatus incrementCacheRefLock;

  private final ResApiDataTagHitLogService resApiDataTagHitLogService;

  private final ResApiIncrementPersistService resApiIncrementPersistService;

  private final ResApiService resApiService;

  private final ApiCollectingConfig apiCollectingConfig;

  private final ResApiUrlBridge resApiUrlBridge;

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

  private final Cache<Long, Long> apiDeletedIdCaching;

  /**
   * 预计需要更新入库的API主键ID集合
   */
  private final AtomicReference<Set<Long>> resApiIdToBeUpdateCacheRef;

  private final DictIpService dictIpService;

  private final ApiCollector apiCollector;

  public ResApiStatisticsIncrementCache(ResApiDataTagHitLogService resApiDataTagHitLogService,
      ResApiIncrementPersistService resApiIncrementPersistService, ResApiService resApiService, AppConfig appConfig, ResApiUrlBridge resApiUrlBridge,
      DictIpService dictIpService, ApiCollector apiCollector) {
    this.resApiDataTagHitLogService = resApiDataTagHitLogService;
    this.resApiIncrementPersistService = resApiIncrementPersistService;
    this.resApiService = resApiService;
    this.apiCollectingConfig = appConfig.getApiCollecting();
    this.resApiUrlBridge = resApiUrlBridge;
    this.dictIpService = dictIpService;
    this.apiCollector = apiCollector;
    this.resApiIncrementCacheRef = new AtomicReference<>(null);
    this.resApiIncrementCacheRef.getAndSet(new ConcurrentHashMap<>());
    this.resApiIdToBeUpdateCacheRef = new AtomicReference<>(null);
    this.resApiIdToBeUpdateCacheRef.getAndSet(ConcurrentHashMap.newKeySet());
    this.apiIdMergeMapping = Caffeine.newBuilder()
        //过期时间在匹配服务的过期时间基础上再加1小时，尽量保证最后一批缓存到的数据入库时能读到映射关系
        .expireAfterAccess(ApiMatchService.CACHE_EXPIRE_DURATION.plusHours(1L))
        .build();
    this.apiToUrlMapping = Caffeine.newBuilder()
        //过期时间在匹配服务的过期时间基础上再加1小时，尽量保证最后一批缓存到的数据入库时能读到映射关系
        .expireAfterAccess(ApiMatchService.CACHE_EXPIRE_DURATION.plusHours(1L))
        .build();
    this.incrementCacheRefLock = new ResPersistenceStatus();
    this.apiDeletedIdCaching = Caffeine.newBuilder()
        .expireAfter(new CacheRandomExpiry<>().setExpireAfterCreateMaxTime(Duration.ofMinutes(15)))
        .build();
  }

  public ResApiIncrement get(Long resApiId) {
    if(resApiId == null){
      return null;
    }
    ResApiIncrement resApiIncrement;
    do {
      Map<Long, ResApiIncrement> cacheMapping = this.resApiIncrementCacheRef.get();
      resApiIncrement = cacheMapping.computeIfAbsent(resApiId, ResApiIncrement::new);
    } while (!resApiIncrement.markForUse());

    return resApiIncrement;
  }

  /**
   * 持久化API资源增量缓存数据到数据库
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/11 14:14
  */
  public void persist(int shieldNum){
    
    if(this.resApiIncrementCacheRef.get().size() <= shieldNum){
      return;
    }
    
    if(!this.incrementCacheRefLock.lockForPersistence()){
      //已经有程序在判断是否需要入库
     return;
    }

    if(this.resApiIncrementCacheRef.get().size() <= shieldNum){
      this.incrementCacheRefLock.unlockAfterPersistence();
      return;
    }

    //把空集合替代掉原有的缓存集合，把旧的缓存集合拿来入库
    Map<Long,ResApiIncrement> persistingCache = this.rebuildResApiIncrementCache();
    this.incrementCacheRefLock.unlockAfterPersistence();

    int expectedSinkCount = persistingCache.size();
    log.info("API增量数据即将入库{}条",expectedSinkCount);
    long startTime = System.currentTimeMillis();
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
    log.info("API增量入库耗时{}ms，成功入库{}条数据",System.currentTimeMillis() - startTime,expectedSinkCount-persistingCache.size());
  }

  /**
   * 入库单条API缓存
   *
   * @param resApiIncrement API增量缓存
   *
   * @return boolean true - 缓存入库成功，false - 缓存入库失败
   * @throws
   * @author stream.shen
   * @date 2024/11/11 14:04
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
    //API生命周期打标配置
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

  /**
   *
   * 持久化缓存Map，Map为缓存全量集合。单条API的缓存持久化完成后则从集合中删除
   *
   * @param persistingCache 缓存全量Map
   * @param retryTimes      当前重试次数，用于输出日志
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/11 14:03
  */
  private void persistCacheMap(Map<Long, ResApiIncrement> persistingCache, int retryTimes) {
    //上次入库日志输出时间，输出进度一分钟一次
    long lastLogPrintTime = System.currentTimeMillis();
    Iterator<Entry<Long, ResApiIncrement>> cacheEntryIterator = persistingCache.entrySet().iterator();
    while (cacheEntryIterator.hasNext()) {
      ResApiIncrement resApiIncrement = cacheEntryIterator.next().getValue();
      if(this.apiDeletedIdCaching.getIfPresent(resApiIncrement.getApiId())!=null){
        log.info("API资源增量数据{}已被删除，不执行入库",resApiIncrement.getApiId());
        cacheEntryIterator.remove();
        continue;
      }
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
   * 重新构建apiId与增量缓存对应关系引用，并返回上个引用
   *
   * @return java.util.Map<java.lang.Long,com.dbappsecurity.aas.module.resources.collect.api.ResApiIncrement>
   * @throws
   * @author stream.shen
   * @date 2024/11/11 13:59
  */
  private Map<Long, ResApiIncrement> rebuildResApiIncrementCache() {
    return this.resApiIncrementCacheRef.getAndSet(new ConcurrentHashMap<>());
  }

  public Integer getEstimatedCount(){
    return this.resApiIdToBeUpdateCacheRef.getAndSet(ConcurrentHashMap.newKeySet()).size();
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
      this.apiDeletedIdCaching.put(Long.valueOf(deleteApiId),0L);
      ResApiIncrement removed = resApiIncrementCache.remove(Long.valueOf(deleteApiId));
      if (removed != null) {
        deleteCount++;
      }
    }
    log.info("API缓存服务已处理API删除事件，内存中共删除{}条API", deleteCount);
  }

  /**
   * 记录活跃API主键ID
   *
   * @param event	API活跃事件
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/20 13:05
  */
  @EventListener(ResApiActiveEvent.class)
  public void onResApiUpdate(ResApiActiveEvent event){
    if(event.getApiId() != null){
      this.resApiIdToBeUpdateCacheRef.get().add(event.getApiId());
    }
  }

  /**
   * 聚合URL转API数据
   *
   * @param event	CK资源统计URL转API事件类
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/12/4 14:17
  */
  @EventListener(ResAggUrlToApiEvent.class)
  public void onUrlToApi(ResAggUrlToApiEvent event){
    Long apiId = event.getApiId();
    ResUrlStatisticsAggBO aggBO = event.getAggBO();
    ResApiIncrement resApiIncrement = this.get(apiId);
    try {
      if(resApiIncrement!=null){
        //更新请求数据标签名称
        resApiIncrement.addReqDataTagNames(aggBO.getReqDataTagName());
        //更新返回数据标签名称
        resApiIncrement.addRspDataTagNames(aggBO.getRspDataTagName());
        //刷新活跃时间
        resApiIncrement.refreshActiveTime(aggBO.getLastActiveTime());
        //更新API类型
        resApiIncrement.addApiTypes(aggBO.getUrlType());
        //更新API类型策略主键ID
        // resApiIncrement.addApiTypeIds(aggBO.getApiTypeId());
        //递增API访问次数
        resApiIncrement.increaseApiVisitNum(aggBO.getUrlVisitNum());
        //累加去重数据量
        // resApiIncrement.addDataTagData(aggBO.getDataTagHitDetails());
        //更新API的content-type
        Set<String> contentTypes = aggBO.getUrlContentType().stream()
            .map(this.getApiCollector()::parseSubContentType)
            .filter(CharSequenceUtil::isNotBlank)
            .collect(
                Collectors.toSet());
        resApiIncrement.addContentTypes(contentTypes);
        // 解析部署域
        Set<String> apiDestDomainSet = aggBO.getDip().stream()
            .flatMap(el->this.getDictIpService().getDomainListByDictIp(el).stream())
            .filter(CharSequenceUtil::isNotBlank).collect(Collectors.toSet());
        resApiIncrement.addApiDestDomain(apiDestDomainSet);
        // 解析访问域
        Set<String> apiSrcDomainSet = aggBO.getSip().stream()
            .flatMap(el->this.getDictIpService().getDomainListByDictIp(el).stream())
            .filter(CharSequenceUtil::isNotBlank).collect(Collectors.toSet());
        resApiIncrement.addApiSrcDomain(apiSrcDomainSet);
        // 是否为扫描类资产，如果 rspSuccess = 1，则不是扫描类资产
        if(aggBO.getRspSuccess() == 1){
          resApiIncrement.setNotScanningAsset();
        }
      }else {
        log.warn("聚合URL转API-获取不到API资源增量信息对象，丢弃该数据：{}", JSONObject.toJSONString(event));
      }
    }catch (Exception e){
      log.warn("聚合URL数据到API资源实时收集的增量信息对象异常",e);
    }finally {
      if(resApiIncrement != null){
        resApiIncrement.release();
      }
    }

  }

}
