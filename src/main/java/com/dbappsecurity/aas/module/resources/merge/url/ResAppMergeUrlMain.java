package com.dbappsecurity.aas.module.resources.merge.url;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResAppMergeUrlEndEvent;
import com.dbappsecurity.aas.event.ResAppMergeUrlStartEvent;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.service.ResUrlService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 应用合并-URL合并主逻辑
 *
 * @author zhen.li
 * @ClassName ResAppMergeUrlMain.java
 * @createTime 2024/3/22 15:06:00
 */
@Slf4j
@Component
public class ResAppMergeUrlMain {

  /**
   * 合并后的应用主键ID
   */
  private String mergedAppId;

  /**
   * 需要被合并的应用主键ID集合
   */
  private final Set<String> toBeMergedAppIdSet;

  /**
   * 正在从数据库中读取数据标识
   */
  private final AtomicBoolean dataProducingFlag;

  /**
   * 正在执行API合并标识
   */
  private final AtomicBoolean executingFlag;

  private final ResUrlService resUrlService;

  private ResAppMergeUrlCacheHolder resAppMergeUrlCacheHolder;

  private ResAppMergeUrlHandler resAppMergeUrlHandler;

  public ResAppMergeUrlMain(ResUrlService resUrlService) {
    this.resUrlService = resUrlService;
    this.toBeMergedAppIdSet = new HashSet<>();
    this.dataProducingFlag = new AtomicBoolean(false);
    this.executingFlag = new AtomicBoolean(false);
  }

  /**
   * 合并逻辑
   * <p>
   * 1.URL资源合并是把未包含API参数配置的URL合并到配置了参数化的URL资源上（此类URL资源是从API移动过来的）
   * 2.根据被合并的应用主键ID集合查询出所有配置了参数化的URL资源（apiParamConfig 不为空）
   * 3.遍历参数化的URL资源，集合内部是否可以合并
   * </p>
   *
   * @param mergedAppId        合并后的应用主键ID
   * @param toBeMergedAppIdSet 需要被合并的应用主键ID集合
   *
   * @author zhen.li
   * @date 2024/3/22 15:16
   */
  public void merge(String mergedAppId, Set<String> toBeMergedAppIdSet) {
    //发布合并开始事件，让这些应用下不要新增URL
    EventPublisher.publishEvent(new ResAppMergeUrlStartEvent(toBeMergedAppIdSet, mergedAppId));
    try {
      // 判断是否正在执行API合并
      if (!executingFlag.compareAndSet(false, true)) {
        log.info("应用合并-URL合并-正在执行中，请稍后再试");
        return;
      }
      log.info("应用合并-URL合并-开始");
      // 设置合并相关参数
      this.setParameters(mergedAppId, toBeMergedAppIdSet);
      // 读取数据并进行数据处理
      this.dataProcess();
      // 从队列中获取数据并进行数据处理
      this.resAppMergeUrlHandler.dataHandler();
      log.info("应用合并-URL合并-结束");
    } catch (Exception e) {
      log.error("应用合并-URL合并-异常", e);
    } finally {
      // 将应用合并URL资源合并缓存数据入库
      if (ObjectUtil.isNotNull(this.resAppMergeUrlCacheHolder)) {
        this.resAppMergeUrlCacheHolder.sinkAllResAppMergeUrlCache();
      }
      // 清空合并相关参数
      this.clearParameters();
      //发布合并结束事件，让这些应用下可以继续新增URL
      EventPublisher.publishEvent(new ResAppMergeUrlEndEvent(toBeMergedAppIdSet, mergedAppId));
    }

  }

  private void dataProcess() {
    log.info("应用合并-URL合并-从数据库中加载待合并的URL 开始");
    this.dataProducingFlag.set(true);
    long urlCountWithoutConfig = 0L;
    long pageSize = 1000;
    try {
      // 获取所有配置了参数化的URL资源，带参数的URL资源是从API移动过来的，数量不会太多，所以直接查询
      List<ResUrl> resUrlListWithConfig = this.getResUrlListWithConfig();
      // 将参数化配置的URL资源，添加到处理队列中
      resUrlListWithConfig.forEach(resUrl -> resAppMergeUrlHandler.addToQueue(resUrl));
      log.info("应用合并-URL合并-从数据库中共计查询到 {} 条配置了参数化URL",
          CollUtil.isNotEmpty(resUrlListWithConfig) ? resUrlListWithConfig.size() : 0);

      // 获取所有未配置参数配置的URL资源
      List<ResUrl> resUrlList;
      for (String appId : this.toBeMergedAppIdSet) {
        long maxId = Long.MIN_VALUE;
        while (!(resUrlList = this.getResUrlListWithoutConfig(appId, pageSize, maxId)).isEmpty()) {
          for (ResUrl resUrl : resUrlList) {
            maxId = Math.max(maxId, Long.parseLong(resUrl.getUrlId()));
            resAppMergeUrlHandler.addToQueue(resUrl);
            urlCountWithoutConfig++;
          }
        }
      }
    } catch (Exception e) {
      log.error("应用合并-URL合并-从数据读取数据异常", e);
    } finally {
      this.dataProducingFlag.set(false);
    }

    log.info("应用合并-URL合并-从数据库中加载待合并的URL 结束，共计查询到 {} 条无参数化URL", urlCountWithoutConfig);
  }

  private List<ResUrl> getResUrlListWithConfig() {
    return new LambdaQueryChainWrapper<>(this.resUrlService.getBaseMapper())
        .in(ResUrl::getAppId, toBeMergedAppIdSet)
        .and(
            el -> el.ne(ResUrl::getApiParamConfig, "[]").or().isNotNull(ResUrl::getApiParamConfig))
        .list();
  }

  private List<ResUrl> getResUrlListWithoutConfig(String appId, Long pageSize, Long fromId) {
    QueryWrapper<ResUrl> queryWrapper = new QueryWrapper<ResUrl>()
        .gt(ResUrl.URL_ID, fromId)
        .eq(ResUrl.APP_ID, appId);
    queryWrapper.and(el -> el.eq(ResUrl.API_PARAM_CONFIG, "[]").or().isNull(ResUrl.API_PARAM_CONFIG));
    queryWrapper.orderByAsc(ResUrl.URL_ID).last(" LIMIT " + pageSize);
    return this.resUrlService.list(queryWrapper);
  }

  private void setParameters(String mergedAppId, Set<String> toBeMergedAppIdSet) {
    if (CharSequenceUtil.isBlank(mergedAppId)) {
      throw new IllegalArgumentException("合并后的应用主键ID不能为空");
    }

    if (CollUtil.isEmpty(toBeMergedAppIdSet)) {
      throw new IllegalArgumentException("需要被合并的应用主键ID集合不能为空");
    }

    this.mergedAppId = mergedAppId;
    this.toBeMergedAppIdSet.addAll(toBeMergedAppIdSet);
    this.resAppMergeUrlCacheHolder = new ResAppMergeUrlCacheHolder(this.mergedAppId);
    this.resAppMergeUrlHandler = new ResAppMergeUrlHandler(this.mergedAppId, this.resAppMergeUrlCacheHolder);
  }

  private void clearParameters() {
    log.info("应用合并-URL合并-清空合并相关参数 开始");
    this.mergedAppId = null;
    this.toBeMergedAppIdSet.clear();
    this.resAppMergeUrlCacheHolder = null;
    this.resAppMergeUrlHandler = null;
    this.executingFlag.set(false);
    log.info("应用合并-URL合并-清空合并相关参数 结束");
  }

  @EventListener(ContextClosedEvent.class)
  public void onShutdown() {
    //等待所有的消费数据从数据库读取完毕
    while (this.dataProducingFlag.get());
    if(this.resAppMergeUrlCacheHolder != null){
      //所有URL合并缓存入库
      this.resAppMergeUrlCacheHolder.sinkAllResAppMergeUrlCache();
    }
  }

}
