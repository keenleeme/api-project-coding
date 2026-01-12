package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.event.ResAppMergeEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppMergeRecordLog;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeRecordLogMapper;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.github.benmanes.caffeine.cache.Scheduler;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 应用资产合并记录管理类
 *
 * @author stream.shen
 * @ClassName ResAppMergeRecordKeeper.java
 * @createTime 2025/8/21 10:42:00
 */
@Slf4j
@Component
public class ResAppMergeRecordKeeper {

  private final Snowflake snowflake;

  private final ResAppService resAppService;

  private final ResAppMergeRecordLogMapper resAppMergeRecordLogMapper;

  /**
   * 应用ID合并缓存，缓存从哪个应用合并到哪个应用
   */
  private final LoadingCache<Long, Long> appIdMergeCache;

  public ResAppMergeRecordKeeper(Snowflake snowflake, ResAppService resAppService, ResAppMergeRecordLogMapper resAppMergeRecordLogMapper) {
    this.snowflake = snowflake;
    this.resAppService = resAppService;
    this.resAppMergeRecordLogMapper = resAppMergeRecordLogMapper;
    this.appIdMergeCache = Caffeine.newBuilder()
        .scheduler(Scheduler.systemScheduler())
        //过期时间直接设置为超长1天 保证最后一批缓存到的数据入库时能读到映射关系
        .expireAfterAccess(Duration.ofDays(1))
        .build(this::loadTargetAppId);
  }

  /**
   * 根据应用ID获取已有的或者被合并的应用。查找时，先从数据库中找对应的应用，如果找不到，则从内存中找合并关系，再根据合并到的应用ID找对应的应用
   *
   * @param appId 应用ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApp 数据库中的应用，或者被合并之后的应用，如果找不到则为null
   *
   * @author spike.wang
   * @date 2024/3/18 11:52
   */
  public ResApp getResAppById(Long appId){
    //要搜索的应用被合并到了哪个应用ID
    Long appIdBeforeUpdate = appId;

    //检查过的ID列表，如果一个ID出现在了这里面，说明曾经检查过，不需要再检查了。避免合并关系出现循环
    Set<Long> checkedIdSet = new HashSet<>();
    ResApp resApp;
    do {
      // 根据应用ID找对应的应用资源，只要找到了则直接终止循环
      resApp = this.resAppService.getById(appId);
      if (resApp == null) {
        //记录下曾经出现过的API ID，避免循环
        checkedIdSet.add(appId);
        //根据应用ID找他是不是被合并了，如果被合并了则找他对应哪条应用ID，内存中不存在将会从数据库中查询合并记录
        Long mergeToAppId = this.appIdMergeCache.get(appId);
        if (mergeToAppId != null && !checkedIdSet.contains(mergeToAppId)) {
          //有合并记录，且没有循环的情况下，更新为合并到的ID，继续找
          appId = mergeToAppId;
        } else {
          //只有当待搜索的应用ID非空时，才进行下一轮搜索。如果根据当前的ID找不到应用资源，且没有合并记录，则直接终止搜索
          break;
        }
      }
    } while (resApp == null);

    if (resApp != null) {
      //找到了应用记录
      if (Objects.equals(appIdBeforeUpdate, appId)) {
        // 找到了应用记录且未发生合并（大部分情况，只需要打debug日志即可）
        log.debug("应用资源增量入库时根据ID {} 已找到对应的应用资源", appIdBeforeUpdate);
      } else {
        // 找到了应用记录且发生了合并
        log.info("应用资源增量入库时ID {} 被合并到 {}", appIdBeforeUpdate, appId);
      }
    } else if (Objects.equals(appIdBeforeUpdate, appId)) {
      // 应用没有发生合并，且没有找到应用记录
      log.warn("应用资源增量入库时根据ID {} 未找到对应的应用资源，且没有找到内存和数据库中的合并关系",
          appIdBeforeUpdate);
    } else {
      // 应用发生了合并，且没有找到应用记录
      log.warn(
          "应用资源增量入库时，根据ID {} 找到了合并到的新ID {}，但此ID在数据库中没有找到记录，"
              + "且内存和数据库中也没有找到更深一层的合并关系",
          appIdBeforeUpdate, appId);
    }

    return resApp;
  }

  /**
   * 从内存中获取应用合并后的appId，如果appId不存在对应合并记录则返回appId，
   * 如果存在合并记录返回合并后最新的合并记录
   *
   * @param appId 后端上报上来的应用主键ID
   * @return java.lang.Long 实际和当前pg数据库中对应的应用主键ID
   * @throws
   * @author stream.shen
   * @date 2025/8/20 11:40
  */
  public Long getResAppIdInCache(Long appId){
    Long targetAppId = appId;
    Long srcAppId = appId;
    while (srcAppId != null){
      targetAppId = srcAppId;
      //使用getIfPresent方法只查询内存中的记录，避免查询数据库，
      // 因为合并作为少数情况，绝大部分appId都不应该需要查询数据库中的合并记录
      srcAppId = this.appIdMergeCache.getIfPresent(srcAppId);
    }
    return targetAppId;
  }


  /**
   * 从内存和数据库中获取应用合并后的appId，如果appId不存在对应合并记录则返回appId，
   * 如果存在合并记录返回合并后最新的合并记录
   *
   * @param appId 后端上报上来的应用主键ID
   * @return java.lang.Long
   * @throws
   * @author stream.shen
   * @date 2025/9/5 18:05
  */
  public Long getResAppId(Long appId){
    Long targetAppId = appId;
    Long srcAppId = appId;
    while (srcAppId != null){
      targetAppId = srcAppId;
      srcAppId = this.appIdMergeCache.get(srcAppId);
    }
    return targetAppId;
  }


  /**
   * 应用合并事件监听
   *
   * @param resAppMergeEvent 应用合并事件
   *
   * @return void
   *
   * @author stream.shen
   * @date 2025/7/9 15:45
   */
  @EventListener( value = ResAppMergeEvent.class)
  public void resAppMerge(ResAppMergeEvent resAppMergeEvent) {
    log.info("应用合并-更新合并记录开始");
    List<String> fromAppIds = resAppMergeEvent.getFromAppIds();
    String appId = resAppMergeEvent.getToAppId();
    if (CollectionUtil.isEmpty(fromAppIds)) {
      log.info("应用合并-合并来源应用ID集合(fromAppIds)为空，退出程序");
      return;
    }
    if (CharSequenceUtil.isBlank(appId)) {
      log.info("应用合并-合并目标应用ID(appId)为空，退出程序");
      return;
    }

    //应用合并事件处理，把合并前后的应用ID记录到内存中
    for (String fromAppId : fromAppIds) {
      if (fromAppId.equals(appId)) {
        log.warn("应用合并事件中，{}同时出现在了来源于目的中", fromAppId);
        continue;
      }
      this.appIdMergeCache.put(Long.valueOf(fromAppId), Long.valueOf(appId));
    }

    // 添加应用合并记录
    Long mergeEventId = snowflake.nextId();
    LocalDateTime mergeEventTime = LocalDateTime.now();
    List<ResAppMergeRecordLog> resAppMergeRecordLogs = new ArrayList<>();
    for (String fromAppId : fromAppIds) {
      ResAppMergeRecordLog mergeRecordLog = new ResAppMergeRecordLog();
      mergeRecordLog.setAppMergeEventId(mergeEventId)
          .setAppMergeTime(mergeEventTime)
          .setSrcAppId(Long.valueOf(fromAppId))
          .setTargetAppId(Long.valueOf(appId));
      resAppMergeRecordLogs.add(mergeRecordLog);
    }
    if(CollectionUtil.isNotEmpty(resAppMergeRecordLogs)){
      this.resAppMergeRecordLogMapper.insert(resAppMergeRecordLogs);
    }
    log.info("应用合并-更新合并记录结束");
  }

  /**
   * 从数据库中加载合并记录
   *
   * @param srcAppId	合并来源appId
   * @return java.lang.Long 合并目的appId
   * @throws
   * @author stream.shen
   * @date 2025/8/21 10:46
  */
  private Long loadTargetAppId(Long srcAppId){
    //expireAfterAccess中已经设置了超长过期时间 基本上可以查询到合并关系 这里在重写 loadingCache逻辑 应对未知情况
    List<ResAppMergeRecordLog> resAppMergeRecordLogList = new LambdaQueryChainWrapper<>(this.resAppMergeRecordLogMapper)
        .select(ResAppMergeRecordLog::getTargetAppId)
        .eq(ResAppMergeRecordLog::getSrcAppId,srcAppId)
        .orderByDesc(ResAppMergeRecordLog::getAppMergeTime)
        .list();
    if(CollectionUtil.isEmpty(resAppMergeRecordLogList)){
      return null;
    }else if(CollectionUtil.size(resAppMergeRecordLogList)==1){
      return resAppMergeRecordLogList.getFirst().getTargetAppId();
    }else {
      log.warn("应用合并记录数据查询异常，appId-{}查询到多条合并记录-{}，取最近合并记录数据返回",srcAppId, JSONObject.toJSONString(resAppMergeRecordLogList));
      return resAppMergeRecordLogList.getFirst().getTargetAppId();
    }
  }

}
