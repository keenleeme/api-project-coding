package com.dbappsecurity.aas.module.resources.merge.url;

import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.service.ResUrlService;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * 应用合并-URL合并处理器
 *
 * @author zhen.li
 * @ClassName ResAppMergeUrlHandler.java
 * @createTime 2024/3/25 14:44:00
 */
@Slf4j
public class ResAppMergeUrlHandler {

  private final String mergedAppId;

  /**
   * 应用合并-URL合并缓存持有器
   */
  private final ResAppMergeUrlCacheHolder resAppMergeUrlCacheHolder;

  private final List<ResUrl> resUrlLinkedList;

  private final ResUrlService resUrlService;

  public ResAppMergeUrlHandler(String mergedAppId, ResAppMergeUrlCacheHolder resAppMergeUrlCacheHolder) {
    this.mergedAppId = mergedAppId;
    this.resAppMergeUrlCacheHolder = resAppMergeUrlCacheHolder;
    this.resUrlService = SpringUtil.getBean("resUrlService");
    this.resUrlLinkedList = Collections.synchronizedList(new LinkedList<>());
  }

  public void addToQueue(ResUrl resUrl) {
    resUrlLinkedList.add(resUrl);
  }

  public void dataHandler() {
    log.info("URL合并队列数量：{}", resUrlLinkedList.size());
    for (ResUrl resUrl : resUrlLinkedList) {
      // 开启虚拟线程，执行URL合并操作
      log.debug("开始处理URL：{}", resUrl.getAppId() + "-" + resUrl.getHttpMethod() + "-" + resUrl.getUrlPath());
      this.acceptResUrl(resUrl);
    }
  }

  private void acceptResUrl(ResUrl resUrl) {
    ResAppMergeUrlCache urlCache;
    try {
      urlCache = this.getOrBuildResAppMergeUrlCache(resUrl);
    } catch (Exception e) {
      log.error("应用合并-URL合并-处理URL异常", e);
      return;
    }

    try {
      urlCache.combineResApi(resUrl);
    } catch (Exception e) {
      log.error("应用合并-URL合并-合并URL资源到缓存异常", e);
    } finally {
      urlCache.releaseLock();
    }
  }

  private ResAppMergeUrlCache getOrBuildResAppMergeUrlCache(ResUrl resUrl) {
    ResAppMergeUrlCache resAppMergeUrlCache;
    this.resAppMergeUrlCacheHolder.acquireReadLock();
    try {
      resAppMergeUrlCache = this.resAppMergeUrlCacheHolder.get(resUrl);
    } finally {
      this.resAppMergeUrlCacheHolder.releaseReadLock();
    }

    if (resAppMergeUrlCache == null) {
      this.resAppMergeUrlCacheHolder.acquireWriteLock();
      try {
        resAppMergeUrlCache = this.resAppMergeUrlCacheHolder.get(resUrl);
        if (resAppMergeUrlCache == null) {
          this.buildRiskApiByResApi(resUrl);
          resAppMergeUrlCache = this.resAppMergeUrlCacheHolder.get(resUrl);
        }
      } finally {
        this.resAppMergeUrlCacheHolder.releaseWriteLock();
      }
    }
    return resAppMergeUrlCache;
  }

  private void buildRiskApiByResApi(ResUrl resUrl) {
    ResUrl newResUrl = new ResUrl()
        .setUrlName(resUrl.getUrlName())
        .setUrlPath(resUrl.getUrlPath())
        .setApiPathSegments(resUrl.getApiPathSegments())
        .setApiParamConfig(resUrl.getApiParamConfig())
        .setAppId(this.mergedAppId)
        .setDiscoverTime(resUrl.getDiscoverTime())
        .setLastActiveTime(resUrl.getLastActiveTime())
        .setHttpMethod(resUrl.getHttpMethod())
        .setUrlVisitNum(0L)
        .setApiNoRepeatDataVolume(0L)
        .setUrlContentType(resUrl.getUrlContentType())
        .setApiLifeCycle(resUrl.getApiLifeCycle())
        .setRspDataTagName("")
        .setReqDataTagName("")
        .setUrlType("")
        .setUrlDestDomain("")
        .setUrlSrcDomain("");

    this.resUrlService.save(newResUrl);
  }

}
