package com.dbappsecurity.aas.module.resources.merge.url;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.service.ResUrlService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import lombok.extern.slf4j.Slf4j;

/**
 * 应用合并-URL合并缓存持有器
 *
 * @author zhen.li
 * @ClassName ResAppMergeUrlCacheHolder.java
 * @createTime 2024/3/22 17:19:00
 */
@Slf4j
public class ResAppMergeUrlCacheHolder {

  private final String mergedAppId;

  /**
   * URL合并缓存map
   * <br>
   * key：GET-/api/v1/user/info 或 GET-/api/v/user/{p} value：合并后的缓存对象
   */
  private final Map<String, ResAppMergeUrlCache> resUrlPathCacheMap;

  /**
   * URL化简配置map
   * <br>
   * key：GET-/api/v1/user/{p} value：URL参数化简配置
   */
  private final Map<String, List<ApiParamConfig>> resUrlSimpleConfigMap;

  private final Lock urlCacheReadLock;

  private final Lock urlCacheWriteLock;

  private final ResUrlService resUrlService;

  public ResAppMergeUrlCacheHolder(String mergedAppId) {
    this.mergedAppId = mergedAppId;
    this.resUrlPathCacheMap = new ConcurrentHashMap<>();
    this.resUrlSimpleConfigMap = new ConcurrentHashMap<>();
    ReentrantReadWriteLock reentrantLock = new ReentrantReadWriteLock();
    this.urlCacheReadLock = reentrantLock.readLock();
    this.urlCacheWriteLock = reentrantLock.writeLock();
    this.resUrlService = SpringUtil.getBean("resUrlService");
  }

  public ResAppMergeUrlCache get(ResUrl resUrl) {
    ResAppMergeUrlCache urlCache;
    if (CollUtil.isNotEmpty(resUrl.getApiParamConfig())) {
      String path = buildUrlPathCache(resUrl.getApiPathSegments(), resUrl.getApiParamConfig());
      String apiPathCacheKey = resUrl.getHttpMethod() + "-" + path;
      resUrl.setUrlPath(path);
      // 写入到URL化简配置缓存中
      // 如果化简配置不存在说明一定还没有加入到合并缓存中 也不可能是接入合并缓存中并且已经写入数据库的情况
      // 因此化简配置不存在在配置缓存中 直接构造一个空的URL合并缓存
      // true已经存在缓存配置 false不存在在缓存配置
      AtomicBoolean flag = new AtomicBoolean(true);
      this.resUrlSimpleConfigMap.computeIfAbsent(apiPathCacheKey, s -> {
        flag.set(false);
        return resUrl.getApiParamConfig();
      });
      if (flag.get()) {
        // 已经存在配置缓存 但是不存在在合并缓存 已经被写入数据库过 需要从数据库加载
        do {
          urlCache = this.resUrlPathCacheMap.computeIfAbsent(apiPathCacheKey,
              s -> this.queryAndWrapResUrl(resUrl, this.mergedAppId));
        } while (urlCache != null && !urlCache.waitLock());
        return urlCache;
      }
      // 不存在配置缓存中 当前 URL资源 一定在合并缓存中查询不到 数据库中也不会存在
      return null;
    }
    // 遍历URL合并配置集合 得到化简后的 url_path
    String urlPathCacheKey = resUrl.getHttpMethod() + "-" + resUrl.getUrlPath();
    for (Entry<String, List<ApiParamConfig>> entry : this.resUrlSimpleConfigMap.entrySet()) {
      // 只有配置的请求方式一样才进行化简配置
      if (CharSequenceUtil.startWith(entry.getKey(), resUrl.getHttpMethod())) {
        String urlPathTemp = buildUrlPathCache(resUrl.getApiPathSegments(), entry.getValue());
        String urlPathCacheKeyTemp = resUrl.getHttpMethod() + "-" + urlPathTemp;
        if (CharSequenceUtil.equals(urlPathCacheKeyTemp, entry.getKey())) {
          urlPathCacheKey = urlPathCacheKeyTemp;
          // 如果化简后的URL路径同配置对应的URL路径相同 则直接忽略后面的配置匹配
          resUrl.setApiParamConfig(entry.getValue());
          resUrl.setUrlPath(urlPathTemp);
          break;
        }
      }
    }
    do {
      // 已经存在配置缓存 但是不存在在合并缓存 已经被写入数据库过 需要从数据库加载
      urlCache = this.resUrlPathCacheMap.computeIfAbsent(urlPathCacheKey,
          s -> this.queryAndWrapResUrl(resUrl, this.mergedAppId));
    } while (urlCache != null && !urlCache.waitLock());
    return urlCache;
  }

  private ResAppMergeUrlCache queryAndWrapResUrl(ResUrl resUrl, String mergedAppId) {
    ResUrl dbResUrl = new LambdaQueryChainWrapper<>(resUrlService.getBaseMapper()).eq(ResUrl::getHttpMethod,
            resUrl.getHttpMethod()).eq(ResUrl::getUrlPath, resUrl.getUrlPath()).eq(ResUrl::getAppId, mergedAppId)
        .last("LIMIT 1").one();
    if (dbResUrl == null) {
      return null;
    }
    return new ResAppMergeUrlCache(dbResUrl);
  }

  public synchronized void sinkAllResAppMergeUrlCache() {
    log.info("应用合并-URL合并-缓存的URL合并数据入库 开始");
    Iterator<ResAppMergeUrlCache> iterator = this.resUrlPathCacheMap.values().iterator();

    int urlSinkCount = 0;
    while (iterator.hasNext()) {
      ResAppMergeUrlCache resAppMergeUrlCache = iterator.next();
      this.sinkResAppMergeUrlCache(resAppMergeUrlCache);
      ++urlSinkCount;
    }

    if (urlSinkCount > 0) {
      log.info("应用合并-URL合并-缓存的合并URL入库{}条", urlSinkCount);
    }

    log.info("应用合并-URL合并-缓存的URL合并数据入库 结束");
  }

  private void sinkResAppMergeUrlCache(ResAppMergeUrlCache resAppMergeUrlCache) {
    try {
      prepareBeforeSink(resAppMergeUrlCache);
      this.sinkResApi(resAppMergeUrlCache);
    } catch (Exception e) {
      log.error("应用合并-URL合并-刷新缓存到数据库异常，忽略当前缓存，缓存详细信息为：{}", resAppMergeUrlCache, e);
    } finally {
      this.resUrlPathCacheMap.remove(resAppMergeUrlCache.getUrlPathCacheKey());
      resAppMergeUrlCache.releaseLock();
    }
  }

  private void sinkResApi(ResAppMergeUrlCache resAppMergeUrlCache) {
    try {
      this.resUrlService.updateById(resAppMergeUrlCache);
      if (CollUtil.isNotEmpty(resAppMergeUrlCache.getUrlIdMergeSourceSet())) {
        // 删除旧的URL合并数据
        log.info("应用合并-URL合并-删除旧的URL合并数据，URL合并数据详细信息为：{}", resAppMergeUrlCache.getUrlIdMergeSourceSet());
        this.resUrlService.removeBatchByIds(resAppMergeUrlCache.getUrlIdMergeSourceSet());
      }
    } catch (Exception e) {
      log.error("应用合并-URL合并-URL合并数据更新入库失败", e);
    }
  }

  private void prepareBeforeSink(ResAppMergeUrlCache resAppMergeUrlCache) {
    resAppMergeUrlCache.waitLock();
    resAppMergeUrlCache.getCacheAvailable().set(false);
    resAppMergeUrlCache.hookBeforeSave();
  }

  public static String buildUrlPathCache(Map<String, String> apiPathSegments, List<ApiParamConfig> apiParamConfigs) {
    if (CollUtil.isEmpty(apiPathSegments)) {
      return StrPool.SLASH;
    }

    Map<String, String> commonApiPathSegments = new HashMap<>(apiPathSegments);
    List<Integer> paramIndexList = new ArrayList<>();
    if (CollUtil.isNotEmpty(apiParamConfigs)) {
      for (ApiParamConfig apiParamConfig : apiParamConfigs) {
        // 统一合并参数配置，替换参数统一用param加下标命名
        Integer apiParamIndex = apiParamConfig.getApiParamIndex();
        commonApiPathSegments.put(String.valueOf(apiParamIndex), "param" + apiParamIndex);
        paramIndexList.add(apiParamIndex);
      }
    }

    List<String> apiPathList = new ArrayList<>(commonApiPathSegments.size());
    for (Entry<String, String> entry : commonApiPathSegments.entrySet()) {
      String value = entry.getValue();
      if (paramIndexList.contains(Integer.valueOf(entry.getKey()))) {
        value = "{" + value + "}";
      }
      apiPathList.add(value);
    }

    return StrPool.SLASH + CollUtil.join(apiPathList, StrPool.SLASH);
  }

  public void acquireReadLock() {
    this.urlCacheReadLock.lock();
  }

  public void releaseReadLock() {
    this.urlCacheReadLock.unlock();
  }

  public void acquireWriteLock() {
    this.urlCacheWriteLock.lock();
  }

  public void releaseWriteLock() {
    this.urlCacheWriteLock.unlock();
  }

}
