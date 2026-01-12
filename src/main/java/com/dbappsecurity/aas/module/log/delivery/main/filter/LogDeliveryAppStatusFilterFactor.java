package com.dbappsecurity.aas.module.log.delivery.main.filter;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.thread.ThreadUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.event.ResAppMergeEvent;
import com.dbappsecurity.aas.event.ResAppNewEvent;
import com.dbappsecurity.aas.event.ResAppUpdateEvent;
import com.dbappsecurity.aas.module.log.delivery.main.config.LogDeliveryFilterDetail;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ResAppMergeRecordKeeper;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.github.benmanes.caffeine.cache.Scheduler;
import java.time.Duration;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 日志外送数据过滤因子-应用状态
 *
 * @author stream.shen
 * @ClassName LogDeliveryProtoAppFactor.java
 * @createTime 2025/8/20 16:22:00
 */
@Slf4j
@Component
public class LogDeliveryAppStatusFilterFactor implements ILogDeliveryFilterFactor {

  private final LoadingCache<Long, String> appIdAppStatusCache;

  private final ResAppMergeRecordKeeper resAppMergeRecordKeeper;

  public LogDeliveryAppStatusFilterFactor(ResAppMergeRecordKeeper resAppMergeRecordKeeper) {
    this.resAppMergeRecordKeeper = resAppMergeRecordKeeper;
    this.appIdAppStatusCache = this.initAppIdAppStatusCache();
  }

  /**
   * 初始化应用状态缓存
   *
   * @return com.github.benmanes.caffeine.cache.LoadingCache<java.lang.Long,java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2025/8/21 10:59
  */
  private LoadingCache<Long, String> initAppIdAppStatusCache(){
    return Caffeine.newBuilder()
        //设置缓存初始大小
        .initialCapacity(5000)
        //设置缓存容量上限
        .maximumSize(100_000)
        //设置调度程序 主动清理过期缓存
        .scheduler(Scheduler.systemScheduler())
        //设置缓存过期事件 默认设置15分钟 远大于应用新增缓存定时入库事件 防止查询不到应用状态
        .expireAfterAccess(Duration.ofMinutes(15))
        //设置应用状态加载机制
        .build(this::loadAppStatus);
  }

  /**
   * 加载应用状态
   *
   * @param appId	应用主键ID
   * @return java.lang.String 应用状态 {@link com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum}
   * @throws
   * @author stream.shen
   * @date 2025/8/21 10:59
  */
  private String loadAppStatus(Long appId){
    ResApp resApp = this.resAppMergeRecordKeeper.getResAppById(appId);
    if(resApp == null){
      log.warn("日志外送数据过滤因子-应用状态-根据appId-{}获取不到应用资产，返回空字符串",appId);
      return "";
    }
    return resApp.getAppStatus().getValue();
  }

  /**
   * 应用合并事件监听，失效被合并的应用状态缓存
   *
   * @param resAppMergeEvent	应用合并事件
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/8/21 11:26
  */
  @EventListener(ResAppMergeEvent.class)
  public void onAppMergeEvent(ResAppMergeEvent resAppMergeEvent){
    List<String> fromAppIds = resAppMergeEvent.getFromAppIds();
    if(CollectionUtil.isEmpty(fromAppIds)){
      return;
    }
    this.appIdAppStatusCache.invalidateAll(fromAppIds.stream().mapToLong(Long::parseLong).boxed().toList());
  }

  /**
   * 应用更新事件监听，失效被更新的应用状态缓存
   *
   * @param resAppUpdateEvent	应用更新事件
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/8/21 13:16
  */
  @EventListener(ResAppUpdateEvent.class)
  public void onAppUpdateEvent(ResAppUpdateEvent resAppUpdateEvent){
    List<Long> updateAppIds = resAppUpdateEvent.getAppIds();
    if(CollectionUtil.isEmpty(updateAppIds)){
      return;
    }
    this.appIdAppStatusCache.invalidateAll(updateAppIds);
  }

  /**
   * 应用新增事件监听 新增应用状态缓存
   *
   * @param resAppNewEvent	应用新增事件
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/8/21 14:24
  */
  @EventListener(ResAppNewEvent.class)
  public void onAppNewEvent(ResAppNewEvent resAppNewEvent){
    if(resAppNewEvent != null && resAppNewEvent.getAppId() != null && resAppNewEvent.getAppId() != 0){
      this.appIdAppStatusCache.put(resAppNewEvent.getAppId(), ResStatusEnum.UNIDENTIFIED.getValue());
    }
  }

  @Override
  public Boolean match(AbstractLogEvent abstractLogEvent, LogDeliveryFilterDetail logDeliveryFilterDetail) {
    Long appId = abstractLogEvent.getAppId();
    if(appId == null || appId == 0){
      log.warn("日志外送数据过滤因子-应用状态-获取不到appId无法进行应用状态过滤，返回true");
      return true;
    }
    List<String> appStatusConfig = logDeliveryFilterDetail.getAppStatus();
    if(CollectionUtil.isEmpty(appStatusConfig)){
      log.warn("日志外送数据过滤因子-应用状态-应用状态过滤配置异常，返回true，{}", JSONObject.toJSONString(logDeliveryFilterDetail));
      return true;
    }
    String appStatus = this.appIdAppStatusCache.get(appId);
    return CollectionUtil.contains(appStatusConfig,appStatus);
  }

}
