package com.dbappsecurity.aas.module.resources.collect.app;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.config.AppCollectingConfig;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResAppDefinitionChangeEvent;
import com.dbappsecurity.aas.event.ResAppNewEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelation;
import com.dbappsecurity.aas.module.resources.entity.ResAppIpPortRelation;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ResAppHashKeyRelationService;
import com.dbappsecurity.aas.module.resources.service.ResAppMergeRecordKeeper;
import com.dbappsecurity.aas.module.resources.service.ResAppService;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Striped;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

/**
 * App资源收集器
 *
 * @author stream.shen
 * @ClassName AppCollectV3.java
 * @createTime 2024/11/12 9:33:00
 */
@Slf4j
@Component
public class AppCollector {

  private final ResAppService resAppService;

  private final ResAppHashKeyRelationService resAppHashKeyRelationService;

  private final AppCollectingConfig appCollectingConfig;

  private final LoadingCache<Long, Long> insertAppFilterCache;

  private final BlockingQueue<Pair<ResApp, ResAppIpPortRelation>> toBeInsertResAppAndRelationCacheQueue;

  private final BlockingQueue<ResAppHashKeyRelation> toBeInsertResAppIdHashKeyCacheQueue;

  private final ScheduledExecutorService insertResAppScheduledExecutorService;

  private final Snowflake snowflake;

  private final ResAppMergeRecordKeeper resAppMergeRecordKeeper;

  private final AppHashKeyMatcher appHashKeyMatcher;

  // 使用Guava Striped Lock优化本地锁性能，避免创建大量锁对象
  private final Striped<Lock> stripedLocks = Striped.lock(256);

  // 添加正在处理的hashKey缓存，避免重复处理
  private final ConcurrentHashMap<Long, Long> processingHashKeys = new ConcurrentHashMap<>();

  public AppCollector(ResAppService resAppService, ResAppHashKeyRelationService resAppHashKeyRelationService,
      AppConfig appConfig, Snowflake snowflake, ResAppMergeRecordKeeper resAppMergeRecordKeeper,
      AppHashKeyMatcher appHashKeyMatcher) {
    this.resAppService = resAppService;
    this.resAppHashKeyRelationService = resAppHashKeyRelationService;
    this.appCollectingConfig = appConfig.getAppCollecting();
    this.snowflake = snowflake;
    this.resAppMergeRecordKeeper = resAppMergeRecordKeeper;
    this.appHashKeyMatcher = appHashKeyMatcher;
    this.toBeInsertResAppIdHashKeyCacheQueue = new LinkedBlockingQueue<>(
        this.appCollectingConfig.getInsertCacheBlockingQueueCapacity());
    this.toBeInsertResAppAndRelationCacheQueue = new LinkedBlockingQueue<>(
        this.appCollectingConfig.getInsertCacheBlockingQueueCapacity());
    this.insertResAppScheduledExecutorService = this
        .initInsertResAppScheduledExecutorService(this.appCollectingConfig.getInsertPeriodInterval());
    this.insertAppFilterCache = this.buildInsertAppFilterCache();
  }

  private LoadingCache<Long, Long> buildInsertAppFilterCache() {
    return Caffeine.newBuilder()
        .expireAfterAccess(10L, TimeUnit.MINUTES)
        .maximumSize(100_000L)
        .build(key -> {
          ResApp resApp = new LambdaQueryChainWrapper<>(this.resAppService.getBaseMapper())
              .select(ResApp::getAppId)
              .eq(ResApp::getAppId, key)
              .one();
          if (resApp == null) {
            return null;
          } else {
            return Long.parseLong(resApp.getAppId());
          }
        });
  }

  private boolean isExistsInDbOrCache(Long appId) {
    try {
      Long localAppId = this.insertAppFilterCache.get(appId);
      if (localAppId != null) {
        return true;
      } else {
        // 如果键不存在则写入并返回null，如果键已经存在则返回关联的值
        Long existingValue = this.insertAppFilterCache.asMap().putIfAbsent(appId, appId);
        // 第一次成功插入需要返回false 确保应用新增
        return existingValue != null;
      }
    } catch (Exception e) {
      log.warn("检查应用是否存在时发生异常,appId-{}", appId, e);
      return false;
    }
  }

  private ScheduledExecutorService initInsertResAppScheduledExecutorService(Long period) {
    log.info("应用资源收集-初始化新增定时任务-开始");
    ThreadFactory threadFactory = new ThreadFactoryBuilder().setNamePrefix("res-app-insert-")
        .setDaemon(true)
        .setUncaughtExceptionHandler((t, e) -> log.warn("应用资源收集-新增入库未知异常", e)).build();
    ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(1, threadFactory);
    scheduledExecutorService
        .scheduleAtFixedRate(this::insertResAppIncrementCache, 3L, period, TimeUnit.MINUTES);
    log.info("应用资源收集-初始化新增定时任务-结束");
    return scheduledExecutorService;
  }

  public String collectApp(AbstractLogEvent logEvent) {

    if (Boolean.FALSE.equals(this.appCollectingConfig.getEnable())) {
      // 收集开关关闭
      return null;
    }

    if (CharSequenceUtil.isAllBlank(logEvent.getAppMainClass(), logEvent.getAppSubClass())) {
      log.info("{}日志{}中的应用主类型和子类型都为空，跳过APP资源收集", logEvent.getLogType().getTypeCode(),
          logEvent.getId());
      return null;
    }

    if (CharSequenceUtil.isBlank(logEvent.getDip())) {
      log.info("{}日志{}中的目的IP为空，跳过APP资源收集", logEvent.getLogType(), logEvent.getId());
      return null;
    }

    if (ObjectUtil.isNull(logEvent.getDport())) {
      log.info("{}日志{}中的目的Port为空，跳过APP资源收集", logEvent.getLogType(), logEvent.getId());
      return null;
    }

    try {
      // 1. 使用应用匹配器进行匹配
      AppMatchResult matchResult = appHashKeyMatcher.matchApp(logEvent);
    
      if (matchResult.isFound()) {
        // 找到匹配的应用，直接返回
        log.debug("应用收集-匹配到现有应用: {}", matchResult.getAppId());
        logEvent.setAppId(matchResult.getAppId());
        return matchResult.getAppId().toString();
      }
    
      // 2. 未找到匹配的应用，需要创建新应用
      Long hashKey = matchResult.getHashKey();
      if (hashKey == null) {
        log.warn("应用收集-无法生成hashKey，跳过处理");
        return null;
      }

      String rawKey = matchResult.getRawKey();
      if(CharSequenceUtil.isEmpty(rawKey)){
        log.warn("应用收集-无法生成rawKey，跳过处理");
        return null;
      }
    
      // 3. 使用本地锁控制相同hashKey的并发处理
      // 3. 设置logEvent的相关信息
      String appId = processNewAppWithLocalLock(logEvent, hashKey,rawKey);
      logEvent.setAppId(Long.parseLong(appId));
      logEvent.setAppHashKey(hashKey);
      return appId;
    
    } catch (Exception e) {
      log.error("应用收集-处理异常", e);
      return null;
    }
  }
  
  /**
   * 使用本地锁处理新应用创建
   */
  private String processNewAppWithLocalLock(AbstractLogEvent logEvent, Long hashKey, String rawKey) {
    // 1. 快速检查是否正在处理相同的hashKey
    Long existingAppId = processingHashKeys.get(hashKey);
    if (existingAppId != null) {
      log.debug("应用收集-hashKey正在处理中，直接返回: {}", existingAppId);
      return existingAppId.toString();
    }
    
    // 2. 获取或创建锁对象
    Lock lock = stripedLocks.get(hashKey);
    lock.lock();
    try {
      // 4. 双重检查：再次检查是否已经被其他线程处理
      AppMatchResult doubleCheckResult = appHashKeyMatcher.matchApp(logEvent);
      if (doubleCheckResult.isFound()) {
        log.debug("应用收集-双重检查发现应用已存在: {}", doubleCheckResult.getAppId());
        return doubleCheckResult.getAppId().toString();
      }

      // 5. 检查是否正在处理
      existingAppId = processingHashKeys.get(hashKey);
      if (existingAppId != null) {
        return existingAppId.toString();
      }

      // 6. 创建新应用
      return createNewApp(logEvent, hashKey, rawKey);

    } finally {
      // 7. 释放锁
      lock.unlock();
    }
  }
  
  /**
   * 安全创建新应用
   */
  private String createNewApp(AbstractLogEvent logEvent, Long hashKey, String rawKey) {
    // 1. 生成新的appId
    Long newAppId = snowflake.nextId();
    
    // 2. 标记正在处理，防止其他线程重复处理
    processingHashKeys.put(hashKey, newAppId);
    
    try {
      // 3. 检查appId是否已存在
      if (isExistsInDbOrCache(newAppId)) {
        log.debug("应用收集-appId已存在: {}", newAppId);
        return newAppId.toString();
      }
      
      // 4. 新应用信息加入队列
      logEvent.setAppId(newAppId);
      Pair<ResApp, ResAppIpPortRelation> resAppResAppIpPortRelationPair = Pair.of(this.buildResAppByLog(logEvent),
          this.buildResAppIpPortRelation(logEvent));
      this.toBeInsertResAppAndRelationCacheQueue.put(resAppResAppIpPortRelationPair);
      this.toBeInsertResAppIdHashKeyCacheQueue.put(this.buildResAppHashKeyRelation(newAppId, hashKey,rawKey));
      
      // 5. 立即更新AppHashKeyMatcher的缓存，避免后续重复处理
      updateMatcherCache(hashKey, newAppId);
      
      // 6. 发布事件
      EventPublisher.publishEvent(new ResAppNewEvent(newAppId));

      log.debug("应用收集-成功创建新应用，appId: {}, hashKey: {}", newAppId, hashKey);
      return newAppId.toString();
      
    } catch (Exception e) {
      log.error("应用收集-创建新应用失败，hashKey: {}", hashKey, e);
      return null;
    } finally {
      // 7. 清理处理标记
      processingHashKeys.remove(hashKey);
    }
  }
  
  /**
   * 更新匹配器缓存
   */
  private void updateMatcherCache(Long hashKey, Long appId) {
    try {
      // 通过AppHashKeyLoader直接更新缓存
      AppMatchInfo matchInfo = new AppMatchInfo();
      matchInfo.setAppId(appId);
      matchInfo.setHashKey(hashKey);
      
      // 假设AppHashKeyLoader有updateCache方法
      appHashKeyMatcher.getAppHashKeyLoader().updateCache(hashKey, matchInfo);
      
    } catch (Exception e) {
      log.warn("应用收集-更新匹配器缓存失败，hashKey: {}, appId: {}", hashKey, appId, e);
    }
  }
  
  /**
   * 根据日志信息构建应用哈希值与应用ID的管理关系
   * 
   * @param appId 应用ID
   * @param hashKey 哈希值
   * @param rawKey 哈希原始字符串
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelation
   * @throws
   * @author stream.shen
   * @date 2025/7/14 9:34
   */
  private ResAppHashKeyRelation buildResAppHashKeyRelation(Long appId, Long hashKey, String rawKey) {
    ResAppHashKeyRelation resAppHashKeyRelation = new ResAppHashKeyRelation();
    resAppHashKeyRelation.setHashKey(String.valueOf(hashKey));
    resAppHashKeyRelation.setRawKey(rawKey);
    resAppHashKeyRelation.setAppId(String.valueOf(appId));
    return resAppHashKeyRelation;
  }

  /**
   * 根据日志信息构建APP资源信息
   *
   * @param logEvent 日志信息
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApp
   *
   * @author stream.shen
   * @date 2023/8/14 21:07
   */
  private ResApp buildResAppByLog(AbstractLogEvent logEvent) {
    // 对域名中的非法字符作特殊处理，先转小写，再替换\u0000和0x00
    String reqDomain = CharSequenceUtil.blankToDefault(StrUtil.toLowerCase(logEvent.getReqDomain()), "")
        .replace("\u0000", "").replace("0x00", "");
    ResApp resApp = new ResApp()
        .setAppId(logEvent.getAppId().toString())
        .setAppIpPort("{" + logEvent.getDip() + StringPool.UNDERSCORE + logEvent.getDport() + "}")
        .setAppName(this.buildAppName(logEvent))
        .setProtoApp(logEvent.getProtoApp())
        .setAppMainClass(logEvent.getAppMainClass())
        .setAppSubClass(logEvent.getAppSubClass())
        .setDiscoverTime(logEvent.getLogLocalTime())
        .setLastActiveTime(logEvent.getLogLocalTime())
        .setAppStatus(ResStatusEnum.UNIDENTIFIED)
        .setReqDataTagName("")
        .setRspDataTagName("")
        .setAppLifeCycle(ResLifeCycleEnum.NEW)
        .setAppDomain(reqDomain)
        .setAppDestDomain("")
        .setAppSrcDomain("")
        .setIsDepartFrontier(0)
        .setIsDepartSecurityDomain(0)
        .setAppVisitNum(0L)
        .setIsScanningAssets(0);

    // 判断应用资源是否为扫描类资产，如果 rsp_success = 0 且 初次入库，则是扫描类资产
    if (logEvent.getRspSuccess() == 0) {
      resApp.setIsScanningAssets(1);
    }
    return resApp;
  }

  /**
   * 根据日志信息构建APP资源同Ip和port关联信息
   *
   * @param logEvent 日志信息
   * @return com.dbappsecurity.aas.module.resources.entity.ResAppIpPortRelation
   * @throws
   * @author stream.shen
   * @date 2025/7/7 15:36
   */
  private ResAppIpPortRelation buildResAppIpPortRelation(AbstractLogEvent logEvent) {
    return new ResAppIpPortRelation()
        .setAppId(logEvent.getAppId().toString())
        .setAppIp(logEvent.getDip())
        .setAppPort(logEvent.getDport());
  }

  /**
   * 根据日志内容构建应用名称
   *
   * @param logEvent 日志对象
   *
   * @return java.lang.String 构建出的应用名称
   *
   * @author stream.shen
   * @date 2023/8/14 21:12
   */
  private String buildAppName(AbstractLogEvent logEvent) {
    if (CharSequenceUtil.isNotBlank(logEvent.getAppName())) {
      return logEvent.getAppName();
    } else {
      // http_192.168.1.1_80
      return logEvent.getProtoApp() + StringPool.UNDERSCORE + logEvent.getDip() + StringPool.UNDERSCORE
          + logEvent.getDport();
    }
  }

  public void insertResAppIncrementCache() {
    this.insertResAppPeriodically();
    this.insertResAppHashKeyPeriodically();
  }

  /**
   * 定时批量新增App资源入库
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/7/7 15:13
   */
  private void insertResAppPeriodically() {
    if (this.toBeInsertResAppAndRelationCacheQueue.isEmpty()) {
      return;
    }

    log.info("应用资源收集-入库新增应用资源到PG数据库-开始");
    List<Pair<ResApp, ResAppIpPortRelation>> toBeSinkList = new ArrayList<>();
    while (!this.toBeInsertResAppAndRelationCacheQueue.isEmpty()) {
      try {
        Queues.drain(this.toBeInsertResAppAndRelationCacheQueue, toBeSinkList,
            this.appCollectingConfig.getInsertBatchMaxSize(), 5, TimeUnit.SECONDS);
      } catch (InterruptedException e) {
        log.warn("应用资源收集-从缓存队列中获取待新增应用资源和应用资源同IpPort关联关系信息被中断");
        Thread.currentThread().interrupt();
        continue;
      }
      int retryTimes = 0;
      while (retryTimes < 3) {
        try {
          long startTime = System.currentTimeMillis();
          // 批量新增应用资源和应用资源关联IpPort关系
          List<ResApp> resApps = toBeSinkList.stream().map(Pair::getFirst)
              .map(el->el.setAppId(this.resAppMergeRecordKeeper.getResAppIdInCache(Long.parseLong(el.getAppId())).toString()))
              .collect(Collectors.toMap(ResApp::getAppId,
              Function.identity(),(existing,replacement)->{
                    Comparator<ResApp> byDiscoverTime = Comparator.comparing(ResApp::getDiscoverTime,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                    boolean compareFlag = byDiscoverTime.compare(existing,replacement) <= 0;
                    if(compareFlag){
                      log.info("应用资源收集-获取到的待新增应用队列中出现appId重复数据，保留发现时间最早数据，丢弃数据{}，保留数据{}",
                          JSONObject.toJSONString(replacement),JSONObject.toJSONString(existing));
                      return existing;
                    }else {
                      log.info("应用资源收集-获取到的待新增应用队列中出现appId重复数据，保留发现时间最早数据，丢弃数据{}，保留数据{}",
                          JSONObject.toJSONString(existing),JSONObject.toJSONString(replacement));
                      return replacement;
                    }
              })).values().stream().toList();
          List<ResAppIpPortRelation> resAppIpPortRelations = toBeSinkList.stream().map(el->{
                ResAppIpPortRelation relation = el.getSecond();
                relation.setAppId(this.resAppMergeRecordKeeper.getResAppIdInCache(Long.parseLong(relation.getAppId())).toString());
                relation.setAppIpPortRelationId(snowflake.nextIdStr());
                return relation;
              }).toList();
          this.resAppService.insertOnConflictDoNothing(resApps, resAppIpPortRelations);
          retryTimes = Integer.MAX_VALUE;
          log.info("应用资源收集-新增应用资源成功写入{}条，耗时{}ms", CollectionUtil.size(toBeSinkList),
              System.currentTimeMillis() - startTime);
        } catch (Exception e) {
          log.warn("应用资源收集-新增应用资源第{}次写入到PG数据库异常", retryTimes + 1, e);
          if (++retryTimes >= 3) {
            log.warn("应用资源收集-新增应用资源写入到PG数据库多次异常，丢弃该数据-{}", JSONObject.toJSONString(toBeSinkList), e);
          }
        }
      }
      toBeSinkList.clear();
    }
    log.info("应用资源收集-入库新增应用资源到PG数据库-结束");
  }

  /**
   * 定时批量新增APP主键ID 和 hash 关联关系表
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/7/14 9:26
   */
  private void insertResAppHashKeyPeriodically() {
    if (this.toBeInsertResAppIdHashKeyCacheQueue.isEmpty()) {
      return;
    }

    log.info("应用资源收集-入库新增应用资源主键ID同hashKey到PG数据库-开始");
    List<ResAppHashKeyRelation> toBeSinkList = new ArrayList<>();
    while (!this.toBeInsertResAppIdHashKeyCacheQueue.isEmpty()) {
      try {
        Queues.drain(this.toBeInsertResAppIdHashKeyCacheQueue, toBeSinkList,
            this.appCollectingConfig.getInsertBatchMaxSize(), 5, TimeUnit.SECONDS);
      } catch (InterruptedException e) {
        log.warn("应用资源收集-从缓存队列中获取待新增应用资源主键ID同hashKey关联关系信息被中断");
        Thread.currentThread().interrupt();
        continue;
      }
      int retryTimes = 0;
      while (retryTimes < 3) {
        try {
          long startTime = System.currentTimeMillis();
          this.resAppHashKeyRelationService.batchInsertOnConflictDoNothing(toBeSinkList);
          retryTimes = Integer.MAX_VALUE;
          log.info("应用资源收集-新增应用资源资源主键ID同hashKey成功写入{}条，耗时{}ms", CollectionUtil.size(toBeSinkList),
              System.currentTimeMillis() - startTime);
        } catch (Exception e) {
          log.warn("应用资源收集-新增应用资源资源主键ID同hashKey第{}次写入到PG数据库异常", retryTimes + 1, e);
          if (++retryTimes >= 3) {
            log.warn("应用资源收集-入库新增应用资源主键ID同hashKey到PG数据库，丢弃该数据-{}", JSONObject.toJSONString(toBeSinkList), e);
          }
        }
      }
      toBeSinkList.clear();
    }
    log.info("应用资源收集-入库新增应用资源主键ID同hashKey到PG数据库-结束");
  }

  @EventListener(ContextClosedEvent.class)
  public void beforeDestroy() {
    this.insertResAppScheduledExecutorService.shutdown();
    this.insertResAppIncrementCache();
  }

  @EventListener(ResAppDefinitionChangeEvent.class)
  public void clearToBeInsertResAppIdHashKeyCacheQueue() {
    this.toBeInsertResAppIdHashKeyCacheQueue.clear();
  }

}
