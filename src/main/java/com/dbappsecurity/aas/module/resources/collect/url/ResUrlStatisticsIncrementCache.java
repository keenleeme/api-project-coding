package com.dbappsecurity.aas.module.resources.collect.url;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.UrlCollectingConfig;
import com.dbappsecurity.aas.event.ResUrlDeleteEvent;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.resources.collect.common.CacheRandomExpiry;
import com.dbappsecurity.aas.module.resources.entity.ResAggApiToUrlEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApiStatisticsAggBO;
import com.dbappsecurity.aas.module.resources.entity.ResPersistenceStatus;
import com.dbappsecurity.aas.module.resources.entity.ResUrlActiveEvent;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * URL统计缓存管理
 *
 * @author stream.shen
 * @ClassName ResUrlStatisticsIncrementCache.java
 * @createTime 2024/11/12 16:07:00
 */
@Data
@Slf4j
@Component
public class ResUrlStatisticsIncrementCache {

  private final ResPersistenceStatus incrementCacheRefLock;

  private final ResUrlIncrementPersistService resUrlIncrementPersistService;

  private final UrlCollectingConfig urlCollectingConfig;

  /**
   * 引用：URL ID与增量集合的对应关系
   */
  private final AtomicReference<Map<Long, ResUrlIncrement>> resUrlIncrementCacheRef;

  private final UrlMatchService urlMatchService;

  private final Cache<Long, Long> urlDeletedIdCaching;

  /**
   * 预计需要更新入库的URL主键ID集合
   */
  private final AtomicReference<Set<Long>> resUrlIdToBeUpdateCacheRef;

  private final DictIpService dictIpService;

  private final UrlCollectorV3 urlCollectorV3;

  public ResUrlStatisticsIncrementCache(AppConfig appConfig,ResUrlIncrementPersistService resUrlIncrementPersistService,
      UrlMatchService urlMatchService, DictIpService dictIpService, UrlCollectorV3 urlCollectorV3) {
    this.resUrlIncrementPersistService = resUrlIncrementPersistService;
    this.urlMatchService = urlMatchService;
    this.dictIpService = dictIpService;
    this.urlCollectorV3 = urlCollectorV3;
    this.resUrlIncrementCacheRef = new AtomicReference<>();
    this.rebuildIncrementCache();
    this.urlCollectingConfig = appConfig.getUrlCollecting();
    this.incrementCacheRefLock = new ResPersistenceStatus();
    this.urlDeletedIdCaching = Caffeine.newBuilder()
        .expireAfter(new CacheRandomExpiry<>().setExpireAfterCreateMaxTime(Duration.ofMinutes(15)))
        .build();
    this.resUrlIdToBeUpdateCacheRef = new AtomicReference<>(null);
    this.resUrlIdToBeUpdateCacheRef.getAndSet(ConcurrentHashMap.newKeySet());
  }

  /**
   * 持久化URL资源增量缓存数据到数据库
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/11 14:14
   */
  public void persist(int shieldNum){

    if(this.resUrlIncrementCacheRef.get().size() <= shieldNum){
      return;
    }

    if(!this.incrementCacheRefLock.lockForPersistence()){
      //已经有程序在判断是否需要入库
      return;
    }

    if(this.resUrlIncrementCacheRef.get().size() <= shieldNum){
      this.incrementCacheRefLock.unlockAfterPersistence();
      return;
    }

    //重建URL缓存集合，旧集合拿来入库
    Map<Long, ResUrlIncrement> persistingCache = this.rebuildIncrementCache();
    this.incrementCacheRefLock.unlockAfterPersistence();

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
      if(this.urlDeletedIdCaching.getIfPresent(resUrlIncrement.getUrlId())!=null){
        log.info("URL资源增量数据{}已被删除，不执行入库",resUrlIncrement.getUrlId());
        cacheEntryIterator.remove();
        continue;
      }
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
    if(urlId == null){
      return null;
    }
    ResUrlIncrement resUrlIncrement;
    do {
      Map<Long, ResUrlIncrement> incrementMap = this.resUrlIncrementCacheRef.get();
      resUrlIncrement = incrementMap.computeIfAbsent(urlId, ResUrlIncrement::new);
    } while (!resUrlIncrement.markForUse());

    return resUrlIncrement;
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

  public Integer getEstimatedCount(){
    return this.resUrlIdToBeUpdateCacheRef.getAndSet(ConcurrentHashMap.newKeySet()).size();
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
      this.urlDeletedIdCaching.put(Long.valueOf(deleteUrlId),0L);
      ResUrlIncrement removed = incrementMap.remove(Long.valueOf(deleteUrlId));
      if (removed != null) {
        deleteCount++;
      }
    }
    log.info("URL缓存服务已完成URL资源删除事件处理，从内存中共删除{}条URL资源缓存", deleteCount);
  }

  /**
   * 记录活跃URL主键ID
   *
   * @param event	URL活跃事件
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/20 13:05
   */
  @EventListener(ResUrlActiveEvent.class)
  public void onResUrlUpdate(ResUrlActiveEvent event){
    if(event.getUrlId() != null){
      this.resUrlIdToBeUpdateCacheRef.get().add(event.getUrlId());
    }
  }

  /**
   * 聚合API转URL数据
   *
   * @param event	CK资源统计URL转API事件类
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/12/4 14:14
  */
  @EventListener(ResAggApiToUrlEvent.class)
  public void onApiToUrl(ResAggApiToUrlEvent event){
    Long urlId = event.getUrlId();
    ResApiStatisticsAggBO aggBO = event.getAggBO();
    ResUrlIncrement resUrlIncrement = this.get(urlId);
    try {
      if(resUrlIncrement!=null){
        resUrlIncrement.addReqDataTagNames(aggBO.getReqDataTagName());
        resUrlIncrement.addRspDataTagNames(aggBO.getRspDataTagName());
        resUrlIncrement.refreshActiveTime(aggBO.getLastActiveTime());
        resUrlIncrement.increaseUrlVisitNum(aggBO.getApiVisitNum());
        Set<String> contentTypes = aggBO.getApiContentType().stream()
            .flatMap(el->this.getUrlCollectorV3()
                .parseContentType(el).stream())
            .filter(CharSequenceUtil::isNotBlank).collect(Collectors.toSet());
        resUrlIncrement.addContentTypes(contentTypes);
        resUrlIncrement.addUrlTypes(aggBO.getApiType());
        List<String> destDomainList = aggBO.getDip().stream()
            .flatMap(el->this.getDictIpService().getDomainListByDictIp(el).stream())
            .filter(CharSequenceUtil::isNotBlank)
            .collect(Collectors.toList());
        resUrlIncrement.addDestDomain(destDomainList);
        List<String> srcDomainList = aggBO.getSip().stream()
            .flatMap(el->this.getDictIpService().getDomainListByDictIp(el).stream())
            .filter(CharSequenceUtil::isNotBlank)
            .collect(Collectors.toList());
        resUrlIncrement.addSrcDomain(srcDomainList);
        resUrlIncrement.addSip(aggBO.getSip());
        resUrlIncrement.addRspCodes(aggBO.getRspCode());
      }else {
        log.warn("聚合API转URL-获取不到URL资源增量信息对象，丢弃该数据：{}", JSONObject.toJSONString(event));
      }
    }catch (Exception e){
      log.warn("聚合API数据到URL资源实时收集的增量信息对象异常",e);
    }finally {
      if(resUrlIncrement != null){
        resUrlIncrement.release();
      }
    }
  }

}
