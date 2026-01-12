package com.dbappsecurity.aas.module.resources.collect.api;

import cn.hutool.core.collection.CollUtil;
import com.dbappsecurity.aas.event.ApiCacheReadyEvent;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResApiDeleteEvent;
import com.dbappsecurity.aas.event.ResApiMergeEvent;
import com.dbappsecurity.aas.event.ResApiToUrlEvent;
import com.dbappsecurity.aas.event.ResAppMergeApiEndEvent;
import com.dbappsecurity.aas.event.ResAppMergeApiStartEvent;
import com.dbappsecurity.aas.event.ResAppMergeEndEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * API匹配服务
 *
 * @author spike.wang
 * @ClassName ApiMatchService.java
 * @createTime 2023/4/20 0:02:00
 */
@Slf4j
@Service
public class ApiMatchService {

  /**
   * 缓存过期时间
   */
  public static final Duration CACHE_EXPIRE_DURATION = Duration.ofDays(1L);

  /**
   * 未匹配到API时的ID
   */
  public static final long NO_MATCH_API_ID = 0L;

  private final ResApiService resApiService;

  private final Long2LongOpenHashMap apiHashIdCache;

  private final Map<ApiMaskCacheKey, Set<Long>> appApiMaskCache;

  private final Lock apiHashIdCacheReadLock;

  private final Lock apiHashIdCacheWriteLock;

  public ApiMatchService(ResApiService resApiService) {
    this.resApiService = resApiService;
    this.apiHashIdCache = new Long2LongOpenHashMap(5000000);
    this.apiHashIdCache.defaultReturnValue(NO_MATCH_API_ID);
    ReentrantReadWriteLock apiIdHashCacheRWLock = new ReentrantReadWriteLock();
    this.apiHashIdCacheReadLock = apiIdHashCacheRWLock.readLock();
    this.apiHashIdCacheWriteLock = apiIdHashCacheRWLock.writeLock();
    this.appApiMaskCache = new ConcurrentHashMap<>(100000);
  }



  @EventListener(ApplicationStartedEvent.class)
  public void onApplicationStarted() {
    log.info("开始初始化API Hash全量缓存");
    this.buildApiHashIdCache(null, null, this.apiHashIdCache);
    log.info("API Hash全量缓存初始化完毕，缓存数量{}", this.apiHashIdCache.size());

    log.info("开始初始化API Mask缓存");
    this.buildApiMaskCache(null, null, this.appApiMaskCache);
    log.info("API Mask缓存加载完成，应用数量{}", this.appApiMaskCache.size());

    EventPublisher.publishEvent(new ApiCacheReadyEvent(""));
  }


  public void buildApiMaskCache(List<String> apiIds, List<String> appIds, Map<ApiMaskCacheKey, Set<Long>> cache) {
    this.resApiService.getBaseMapper().streamAllResApiMask(apiIds, appIds, resultContext -> {
      ResApi resApi = resultContext.getResultObject();
      Map<String, String> apiPathSegments = resApi.getApiPathSegments();
      ApiMaskCacheKey cacheKey = new ApiMaskCacheKey()
          .setAppId(resApi.getAppId())
          .setHttpMethod(resApi.getApiMethod())
          .setApiSegmentsLength(CollUtil.size(apiPathSegments));

      Long mask = resApi.getApiSegmentsMask();
      cache.compute(cacheKey, (k, v) -> {
        if (v == null) {
          v = ConcurrentHashMap.newKeySet(4);
        }
        v.add(mask);

        return v;
      });
    });
  }

  public void buildApiHashIdCache(List<String> apiIds, List<String> appIds, Long2LongOpenHashMap cache) {
    this.resApiService.getBaseMapper().streamAllResApiHashId(apiIds, appIds, resultContext -> {
      ResApi resApi = resultContext.getResultObject();
      cache.put(resApi.getApiHash().longValue(), Long.parseLong(resApi.getApiId()));
    });
  }


  private Set<Long> getApiMaskList(String appId, String httpMethod, int apiSegmentsLength) {
    ApiMaskCacheKey cacheKey = new ApiMaskCacheKey();
    cacheKey.setAppId(appId)
        .setHttpMethod(httpMethod)
        .setApiSegmentsLength(apiSegmentsLength);

    return this.appApiMaskCache.get(cacheKey);
  }


  /**
   * 把API资源增加到API匹配缓存中
   *
   * @param resApi API资源
   *
   * @author spike.wang
   * @date 2025-11-24 10:35
   */
  public boolean addResApi(ResApi resApi) {
    Long apiIdLong = Long.valueOf(resApi.getApiId());
    boolean isCurrentApi;
    this.apiHashIdCacheWriteLock.lock();
    try {
      long existingId = this.apiHashIdCache.get(resApi.getApiHash().longValue());
      if (existingId == this.apiHashIdCache.defaultReturnValue()) {
        isCurrentApi = true;
        this.apiHashIdCache.put(resApi.getApiHash(), apiIdLong);
      } else {
        isCurrentApi = false;
      }
    } finally {
      this.apiHashIdCacheWriteLock.unlock();
    }
    if (!isCurrentApi) {
      //不是当前线程的resApi，直接主动退出
      return false;
    }
    //当前线程的resApi设置成功，保存mask
    Long mask = resApi.getApiSegmentsMask();
    if (mask != null && mask != -1) {
      ApiMaskCacheKey cacheKey = new ApiMaskCacheKey()
          .setAppId(resApi.getAppId())
          .setHttpMethod(resApi.getApiMethod())
          .setApiSegmentsLength(resApi.getApiPathSegments().size());
      this.appApiMaskCache.compute(cacheKey, (k, v) -> {
        if (v == null) {
          v = ConcurrentHashMap.newKeySet(4);
        }
        v.add(mask);
        return v;
      });
    }

    return true;
  }


  public void removeApiHashCache(Long apiHash) {
    if (apiHash != null) {
      this.apiHashIdCacheWriteLock.lock();
      try {
        this.apiHashIdCache.remove(apiHash);
      } finally {
        this.apiHashIdCacheWriteLock.unlock();
      }
    }
  }

  /**
   * 匹配API信息，获取API ID。如果结果为空则无此API
   *
   * @param appId           应用ID
   * @param httpMethod      HTTP方法
   * @param apiPathSegments API段信息
   * @param reqUrl          请求URL，用于在API段信息异常的情况下解析
   *
   * @return java.lang.Long API ID，如果为空则说明无此API
   *
   * @author spike.wang
   * @date 2024/3/11 23:50
   */
  public Long getApiId(String appId, String httpMethod, Map<String, String> apiPathSegments,
      String reqUrl){

    ApiHashBuilder apiHashBuilder = new ApiHashBuilder();

    long apiId = this.getApiIdNoParam(appId, httpMethod, reqUrl, apiHashBuilder);

    if (apiId == NO_MATCH_API_ID) {
      //开始匹配带参数的哈希，哈希构建器设为从0开始
      apiHashBuilder.clearPosition();
      apiId = this.getApiIdHasParam(appId, httpMethod, apiPathSegments, apiHashBuilder);
    }

    return apiId == NO_MATCH_API_ID ? null : apiId;
  }


  private long getApiIdNoParam(String appId, String httpMethod,
      String reqUrl, ApiHashBuilder apiHashBuilder) {
    apiHashBuilder.putString(appId)
        .putString(httpMethod)
        .putString(reqUrl);

    long apiHashNoParam = apiHashBuilder.getHash();

    this.apiHashIdCacheReadLock.lock();
    try {
      return this.apiHashIdCache.get(apiHashNoParam);
    } finally {
      this.apiHashIdCacheReadLock.unlock();
    }
  }


  private long getApiIdHasParam(String appId, String httpMethod, Map<String, String> apiPathSegments,
      ApiHashBuilder apiHashBuilder) {
    Set<Long> apiMaskSet = this.getApiMaskList(appId, httpMethod, apiPathSegments.size());
    if (CollUtil.isEmpty(apiMaskSet)) {
      return NO_MATCH_API_ID;
    }

    byte[][] apiPartBytes = new byte[apiPathSegments.size()][];

    apiHashBuilder.putString(appId)
        .putString(httpMethod)
        .putString(String.valueOf(apiPathSegments.size()));

    int positionBeforePath = apiHashBuilder.getPosition();

    for (long mask : apiMaskSet) {
      apiHashBuilder.restorePosition(positionBeforePath);
      apiHashBuilder.putString(String.valueOf(mask));

      for (int i = 0; i < apiPathSegments.size(); i++) {
        boolean thisPartIsParam = ((mask >> i) & 1) == 0;
        if (!thisPartIsParam) {
          byte[] bytesObThisPart = apiPartBytes[i];
          if (bytesObThisPart == null) {
            bytesObThisPart = apiPathSegments.get(String.valueOf(i)).getBytes(StandardCharsets.UTF_8);
            apiPartBytes[i] = bytesObThisPart;
          }
          apiHashBuilder.putSlash()
              .putBytes(bytesObThisPart);
        }
      }

      long hash = apiHashBuilder.getHash();
      long apiId;
      this.apiHashIdCacheReadLock.lock();
      try {
        apiId = this.apiHashIdCache.get(hash);
      } finally {
        this.apiHashIdCacheReadLock.unlock();
      }
      if (apiId != NO_MATCH_API_ID) {
        return apiId;
      }
    }

    return NO_MATCH_API_ID;
  }


  /**
   * API合并时回调，清理缓存
   *
   * @param resApiMergeEvent API合并事件
   *
   * @author spike.wang
   * @date 2024/3/12 0:02
   */
  @EventListener(ResApiMergeEvent.class)
  public void onResApiMerge(ResApiMergeEvent resApiMergeEvent) {
    Collection<String> mergedApiIdList = resApiMergeEvent.getMergedApiIdList();
    String mergeToApiId = resApiMergeEvent.getMergeToApiId();
    String appId = resApiMergeEvent.getAppId();
    this.apiHashIdCacheWriteLock.lock();
    try {
      if (CollUtil.isNotEmpty(mergedApiIdList)) {
        LongOpenHashSet targetIds = new LongOpenHashSet();
        for (String apiIdStr : mergedApiIdList) {
          targetIds.add(Long.parseLong(apiIdStr));
        }
        LongIterator keyIterator = this.apiHashIdCache.keySet().iterator();
        while (keyIterator.hasNext()) {
          long key = keyIterator.nextLong();
          long value = this.apiHashIdCache.get(key);
          if (targetIds.contains(value)) {
            this.apiHashIdCache.put(key, Long.parseLong(mergeToApiId));
          }
        }
      }
      if (mergeToApiId != null) {
        this.buildApiHashIdCache(List.of(mergeToApiId), null, this.apiHashIdCache);
      }
    } finally {
      this.apiHashIdCacheWriteLock.unlock();
    }
    if (appId != null) {
      //appApiMaskCache可能会多一些数据，但这些mask列表只会造成计算Hash时多了几次遍历，不影响匹配结果。如果要删除的话预计消耗较大，没必要
      this.buildApiMaskCache(null, List.of(appId), this.appApiMaskCache);
    }
    log.info("API合并事件已清理API匹配缓存");
  }

  /**
   * 应用合并事件处理，合并之后从缓存中删除被合并的缓存
   *
   * @param resAppMergeEndEvent 应用合并事件
   *
   * @author spike.wang
   * @date 2024/3/22 15:46
   */
  @EventListener(ResAppMergeEndEvent.class)
  public void onResAppMerge(ResAppMergeEndEvent resAppMergeEndEvent) {
    String toAppId = resAppMergeEndEvent.getToAppId();
    //fromAppId没有在apiHashIdCache中删除，因为这里无法根据已经删除的app_id找到api_id。旧的app_id实际不会再匹配到，所以旧数据不会干扰
    //apiHashIdCache占用内存一般不多，未来再想办法如何删除旧数据
    if (toAppId != null) {
      this.apiHashIdCacheWriteLock.lock();
      try {
        this.resApiService.getBaseMapper().streamAllResApiHashId(null, List.of(toAppId), resultContext -> {
          ResApi resApi = resultContext.getResultObject();
          this.apiHashIdCache.put(resApi.getApiHash().longValue(), Long.parseLong(resApi.getApiId()));
        });
      } finally {
        this.apiHashIdCacheWriteLock.unlock();
      }
      //appApiMaskCache可能会多一些数据，但这些mask列表只会造成计算Hash时多了几次遍历，不影响匹配结果。如果要删除的话预计消耗较大，没必要
      this.buildApiMaskCache(null, List.of(toAppId), this.appApiMaskCache);
    }
    log.info("应用合并事件已清理API匹配缓存");
  }

  /**
   * 应用合并时合并API开始事件处理，把合并期间涉及到的应用都加锁，阻止新增API
   *
   * @param resAppMergeApiStartEvent 事件对象，包含了这次合并期间的全部应用ID
   *
   * @author spike.wang
   * @date 2024/4/3 15:01
   */
  @EventListener(ResAppMergeApiStartEvent.class)
  public void onResAppMergeApiStart(ResAppMergeApiStartEvent resAppMergeApiStartEvent) {
    //目前暂时无用
  }

  /**
   * 应用合并时合并API结束事件处理，把合并期间涉及到的应用都解锁
   *
   * @param resAppMergeApiEndEvent 事件对象，包含了这次合并期间的全部应用ID
   *
   * @author spike.wang
   * @date 2024/4/3 15:01
   */
  @EventListener(ResAppMergeApiEndEvent.class)
  public void onResAppMergeApiEnd(ResAppMergeApiEndEvent resAppMergeApiEndEvent) {
    //目前暂时无用
  }

  /**
   * API清理时，把涉及到的匹配树标记为过期
   *
   * @param resApiDeleteEvent API删除事件
   *
   * @author spike.wang
   * @date 2024/4/15 11:47
   */
  @EventListener(ResApiDeleteEvent.class)
  public void onResApiDelete(ResApiDeleteEvent resApiDeleteEvent) {
    // this.appApiMaskCache.invalidateAll();
    // this.apiHashIdCache.invalidateAll();
    // log.info("API清理事件已清理API匹配缓存");
    //目前暂时无用
  }

  /**
   * API转URL时，把涉及到的匹配树标记为过期，此路径再有API流量时重新匹配入库。适用于用户把API转到URL之后，又把人工划分删掉让其再次匹配成API的场景
   *
   * @param resApiToUrlEvent API转URL事件
   *
   * @author spike.wang
   * @date 2024/4/25 21:32
   */
  @EventListener(ResApiToUrlEvent.class)
  public void onResApiToUrl(ResApiToUrlEvent resApiToUrlEvent) {
    // this.appApiMaskCache.invalidateAll();
    // this.apiHashIdCache.invalidateAll();
    // log.info("API转URL事件已清理API匹配缓存");
    //目前暂时无用
  }


}
