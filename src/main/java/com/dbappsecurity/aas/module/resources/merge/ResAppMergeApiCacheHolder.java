package com.dbappsecurity.aas.module.resources.merge;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResApiMergeEvent;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditAggService;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorApiApiRelation;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorApiConfig;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorApiConfig.PolicyBehaviorApiDimensionClassEnum;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyIgnoreRuleConfig;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyBehaviorApiApiRelationService;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyBehaviorService;
import com.dbappsecurity.aas.module.resources.entity.AccountPick;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog;
import com.dbappsecurity.aas.module.resources.service.AccountPickService;
import com.dbappsecurity.aas.module.resources.service.ResApiDataTagHitLogService;
import com.dbappsecurity.aas.module.resources.service.ResApiMergeLogService;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleLog;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpPortRelation;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorResApiRelation;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorBodyClassEnum;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorIpPortRelationMapper;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorHandleLogService;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorResApiRelationService;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorService;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyResApiIgnoreRelation;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleLog;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.service.PolicyFragilityService;
import com.dbappsecurity.aas.module.risk.fragility.service.PolicyResApiIgnoreRelationService;
import com.dbappsecurity.aas.module.risk.fragility.service.RiskFragilityHandleLogService;
import com.dbappsecurity.aas.module.risk.fragility.service.RiskFragilityService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 * 应用合并-API合并缓存持有器
 *
 * @author stream.shen
 * @ClassName ResAppMergeApiBOHolder.java
 * @createTime 2023/8/22 17:05:00
 */
@Slf4j
public class ResAppMergeApiCacheHolder {

  private final String mergedAppId;

  private final Set<String> mergedAppIpPortSet;

  /**
   * API合并缓存map
   * <br>
   * key：GET-/api/v1/user/info 或 GET-/api/v/user/{p} value：合并后的缓存对象
   */
  private final Map<String, ResAppMergeApiCache> resApiPathCacheMap;

  /**
   * API化简配置map
   * <br>
   * key：GET-/api/v1/user/{p} value：API参数化简配置
   */
  private final Map<String, List<ApiParamConfig>> resApiSimpleConfigMap;

  private final Lock apiCacheReadLock;

  private final Lock apiCacheWriteLock;

  private final ResApiService resApiService;

  private final ResApiDataTagHitLogService resApiDataTagHitLogService;

  private final PolicyResApiIgnoreRelationService policyResApiIgnoreRelationService;

  private final RiskFragilityService riskFragilityService;

  private final RiskFragilityHandleLogService riskFragilityHandleLogService;

  private final PolicyBehaviorService policyBehaviorService;

  private final PolicyFragilityService policyFragilityService;

  private final PolicyBehaviorApiApiRelationService policyBehaviorApiApiRelationService;

  private final AccountPickService accountPickService;

  private final LogAuditAggService logAuditAggService;

  private final RiskBehaviorResApiRelationService riskBehaviorResApiRelationService;

  private final RiskBehaviorIpPortRelationMapper riskBehaviorIpPortRelationMapper;

  private final RiskBehaviorService riskBehaviorService;

  private final RiskBehaviorHandleLogService riskBehaviorHandleLogService;

  private final ResApiMergeLogService resApiMergeLogService;

  private final Snowflake snowflake;

  public ResAppMergeApiCacheHolder(String mergedAppId, Set<String> mergedAppIpPortSet) {
    this.mergedAppId = mergedAppId;
    this.mergedAppIpPortSet = mergedAppIpPortSet;
    this.riskBehaviorIpPortRelationMapper = SpringUtil.getBean("riskBehaviorIpPortRelationMapper",RiskBehaviorIpPortRelationMapper.class);
    this.riskBehaviorService = SpringUtil.getBean("riskBehaviorService",RiskBehaviorService.class);
    this.riskBehaviorHandleLogService = SpringUtil.getBean("riskBehaviorHandleLogService",RiskBehaviorHandleLogService.class);
    this.snowflake = SpringUtil.getBean("snowflake",Snowflake.class);
    this.resApiPathCacheMap = new ConcurrentHashMap<>();
    this.resApiSimpleConfigMap = new ConcurrentHashMap<>();
    ReentrantReadWriteLock reentrantReadWriteLock = new ReentrantReadWriteLock();
    this.apiCacheReadLock = reentrantReadWriteLock.readLock();
    this.apiCacheWriteLock = reentrantReadWriteLock.writeLock();
    this.resApiService = SpringUtil.getBean("resApiService", ResApiService.class);
    this.resApiDataTagHitLogService = SpringUtil.getBean("resApiDataTagHitLogService",
        ResApiDataTagHitLogService.class);
    this.policyResApiIgnoreRelationService = SpringUtil.getBean("policyResApiIgnoreRelationService",
        PolicyResApiIgnoreRelationService.class);
    this.policyBehaviorService = SpringUtil.getBean("policyBehaviorService", PolicyBehaviorService.class);
    this.policyFragilityService = SpringUtil.getBean("policyFragilityService", PolicyFragilityService.class);
    this.riskFragilityService = SpringUtil.getBean("riskFragilityService", RiskFragilityService.class);
    this.accountPickService = SpringUtil.getBean("accountPickService", AccountPickService.class);
    this.policyBehaviorApiApiRelationService = SpringUtil.getBean("policyBehaviorApiApiRelationService",
        PolicyBehaviorApiApiRelationService.class);
    this.riskFragilityHandleLogService = SpringUtil.getBean("riskFragilityHandleLogService",
        RiskFragilityHandleLogService.class);
    this.logAuditAggService = SpringUtil.getBean("logAuditAggService",
        LogAuditAggService.class);
    this.riskBehaviorResApiRelationService = SpringUtil.getBean("riskBehaviorResApiRelationService",
        RiskBehaviorResApiRelationService.class);
    this.resApiMergeLogService = SpringUtil.getBean("resApiMergeLogService", ResApiMergeLogService.class);
  }

  /**
   * 获取缓存
   * <ul>
   *   <li>1.判断当前resApi是否设置了合并参数</li>
   *   <li>1.1.有配置合并参数，写入配置缓存，并将化简后的api_path作为key写入合并缓存，如果配置缓存中已经存在则不用写入，去获取合并缓存中对应缓存
   *   如果合并缓存中获取不到说明已经被写入到数据库中 从数据库中加载</li>
   *
   *   <li>1.2.没有配置合并参数，遍历配置缓存获得第一个匹配上的api合并配置，得到相应化简后的api，匹配合并缓存</li>
   *   <li>1.2.1.合并缓存中不存在（不存在的原因只能是已经被入库了），则去数据库查询写入缓存中</li>
   *   <li>1.2.2.合并缓存中存在，则直接合并入缓存</li>
   * </ul>
   *
   * @param resApi 待合并的API实例
   *
   * @return com.dbappsecurity.aas.module.resources.merge.ResAppMergeApiCache
   *
   * @author stream.shen
   * @date 2023/8/22 23:54
   */
  public ResAppMergeApiCache get(ResApi resApi) {
    ResAppMergeApiCache apiCache;
    boolean isWithApiParamConfig = isWithApiParamConfig(resApi);
    if (isWithApiParamConfig) {
      String path = buildApiPathCache(resApi.getApiPathSegments(), resApi.getApiParamConfig());
      String apiPathCacheKey = resApi.getApiMethod() + "-" + path;
      resApi.setApiPath(path);
      //写入到api化简配置缓存中
      //如果化简配置不存在说明一定还没有加入到合并缓存中 也不可能是接入合并缓存中并且已经写入数据库的情况
      //因此化简配置不存在在配置缓存中 直接构造一个空的API合并缓存
      AtomicBoolean flag = new AtomicBoolean(true);//true已经存在缓存配置 false不存在在缓存配置
      this.resApiSimpleConfigMap.computeIfAbsent(apiPathCacheKey, s -> {
        flag.set(false);
        return resApi.getApiParamConfig();
      });
      if (flag.get()) {
        //已经存在配置缓存 但是不存在在合并缓存 已经被写入数据库过 需要从数据库加载
        do {
          apiCache = this.resApiPathCacheMap.computeIfAbsent(apiPathCacheKey,
              s -> this.queryAndWrapResApi(resApi, this.mergedAppId));
        } while (apiCache != null && !apiCache.waitLock());
      } else {
        //不存在配置缓存中 当前resApi 一定在合并缓存中查询不到 数据库中也不会存在
        return null;
      }
    } else {
      //遍历api合并配置集合 得到化简后的api_path
      String apiPathCacheKey = resApi.getApiMethod() + "-" + resApi.getApiPath();
      for (Entry<String, List<ApiParamConfig>> entry : this.resApiSimpleConfigMap.entrySet()) {
        //只有配置的请求方式一样才进行化简配置
        if(CharSequenceUtil.startWith(entry.getKey(),resApi.getApiMethod())){
          String apiPathTemp = buildApiPathCache(resApi.getApiPathSegments(), entry.getValue());
          String apiPathCacheKeyTemp = resApi.getApiMethod() + "-" + apiPathTemp;
          if (CharSequenceUtil.equals(apiPathCacheKeyTemp, entry.getKey())) {
            apiPathCacheKey = apiPathCacheKeyTemp;
            //如果化简后的api路径同配置对应的api路径相同 则直接忽略后面的配置匹配
            resApi.setApiParamConfig(entry.getValue());
            resApi.setApiPath(apiPathTemp);
            break;
          }
        }
      }
      do {
        apiCache = this.resApiPathCacheMap.computeIfAbsent(apiPathCacheKey, s -> {
          //已经存在配置缓存 但是不存在在合并缓存 已经被写入数据库过 需要从数据库加载
          return this.queryAndWrapResApi(resApi, this.mergedAppId);
        });
      } while (apiCache != null && !apiCache.waitLock());
    }
    return apiCache;
  }

  public ResAppMergeApiCache put(ResApi resApi,ResApiDataTagHitLog resApiDataTagHitLog){
    String apiPathCacheKey;
    boolean isWithApiParamConfig = isWithApiParamConfig(resApi);
    if (isWithApiParamConfig) {
      String path = buildApiPathCache(resApi.getApiPathSegments(), resApi.getApiParamConfig());
      apiPathCacheKey = resApi.getApiMethod() + "-" + path;
      resApi.setApiPath(path);
      this.resApiSimpleConfigMap.put(apiPathCacheKey,resApi.getApiParamConfig());
    }else {
      apiPathCacheKey = resApi.getApiMethod() + "-" + resApi.getApiPath();
    }
    ResAppMergeApiCache resAppMergeApiCache = new ResAppMergeApiCache(resApi,resApiDataTagHitLog);
    this.resApiPathCacheMap.put(apiPathCacheKey,resAppMergeApiCache);
    return resAppMergeApiCache;
  }

  private ResAppMergeApiCache queryAndWrapResApi(ResApi resApi, String mergedAppId) {
    QueryWrapper<ResApi> queryWrapper = new QueryWrapper<ResApi>()
        .eq(ResApi.API_METHOD, resApi.getApiMethod())
        .eq("md5(" + ResApi.API_PATH + ")", DigestUtil.md5Hex(resApi.getApiPath()))
        .eq(ResApi.APP_ID, mergedAppId)
        .last("LIMIT 1");
    ResApi dbResApi = this.resApiService.getOne(queryWrapper, false);
    if (dbResApi == null) {
      return null;
    } else {
      ResApiDataTagHitLog hitLog = resApiDataTagHitLogService.getOrBuildByResApiId(dbResApi.getApiId());
      return new ResAppMergeApiCache(dbResApi, hitLog);
    }
  }

  /**
   * 构造合并缓存的apiPath
   *
   * @param apiPathSegments apiPathSegments
   * @param apiParamConfigs api合并配置集合 该入参具有副作用 当前方法会对该参数进行修改 修改为统一格式的占位符
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2023/8/23 0:20
   */
  public static String buildApiPathCache(Map<String, String> apiPathSegments, List<ApiParamConfig> apiParamConfigs) {
    if (CollectionUtil.isEmpty(apiPathSegments)) {
      return StringPool.SLASH;
    }
    int length = CollectionUtil.size(apiPathSegments);
    Map<Integer, Void> indexMap = new HashMap<>();
    //不能修改原有的apiPathSegments信息 将第一和加入缓存的resApi的apiPathSegments作为基准保存，后续合入resApi的apiPathSegments全不丢弃
    Map<String, String> localApiPathSegments = new HashMap<>(apiPathSegments);
    if (CollectionUtil.isNotEmpty(apiParamConfigs)) {
      for (ApiParamConfig config : apiParamConfigs) {
        //统一合并参数配置 替换参数统一用param加下标命名
        config.setApiParamName("param" + config.getApiParamIndex());
        indexMap.put(config.getApiParamIndex(), null);
        localApiPathSegments.put(String.valueOf(config.getApiParamIndex()), config.getApiParamName());
      }
    }
    List<String> apiList = new ArrayList<>(length);
    for (int i = 0; i < length; ++i) {
      String element = localApiPathSegments.get(String.valueOf(i));
      if (indexMap.containsKey(i)) {
        element = "{" + element + "}";
      }
      apiList.add(element);
    }

    return "/" + CollectionUtil.join(apiList, StringPool.SLASH);
  }

  public void sinkAllResAppMergeApiCache() {
    log.info("应用合并-API合并-刷新全部API缓存 开始");
    this.sinkExpiredCache(-1);
    log.info("应用合并-API合并-刷新全部API缓存 结束");
  }

  private synchronized void sinkExpiredCache(long combineCount) {
    log.debug("应用合并-API合并-缓存的API合并数据入库 开始");
    Iterator<ResAppMergeApiCache> iterator = this.resApiPathCacheMap.values().iterator();

    int apiSinkCount = 0;
    while (iterator.hasNext()) {
      ResAppMergeApiCache resAppMergeApiCache = iterator.next();
      if (resAppMergeApiCache.getCombineCounter().get() >= combineCount) {
        this.sinkResAppMergeApiCache(resAppMergeApiCache);
      }
      ++apiSinkCount;
    }

    if (apiSinkCount > 0) {
      log.info("应用合并-API合并-缓存的合并API入库{}条", apiSinkCount);
    }

    log.debug("应用合并-API合并-缓存的API合并数据入库 结束");
  }

  private void sinkResAppMergeApiCache(ResAppMergeApiCache resAppMergeApiCache) {
    try {
      prepareBeforeSink(resAppMergeApiCache);
      this.sinkResApiDataTagHitLog(resAppMergeApiCache);
      this.sinkResApi(resAppMergeApiCache);
      this.sinkAccountPick(resAppMergeApiCache);
      this.sinkResApiBehavior(resAppMergeApiCache);
      this.sinkResApiFragility(resAppMergeApiCache);
    } catch (Exception e) {
      log.error("应用合并-API合并-刷新缓存到数据库异常，忽略当前缓存，缓存详细信息为：{}", resAppMergeApiCache, e);
    } finally {
      this.resApiPathCacheMap.remove(resAppMergeApiCache.getApiPathCacheKey());
      resAppMergeApiCache.releaseLock();
    }
  }

  private void sinkAccountPick(ResAppMergeApiCache resAppMergeApiCache){
    List<AccountPick> toBeMergedAccountPicks = new ArrayList<>();
    try {
      if(CollectionUtil.isNotEmpty(resAppMergeApiCache.getApiIdMergeSourceSet())){
        for (List<String> strings : CollectionUtil.split(resAppMergeApiCache.getApiIdMergeSourceSet(), 1000)) {
           List<AccountPick> accountPicks = new LambdaQueryChainWrapper<>(accountPickService.getBaseMapper())
              .in(AccountPick::getApiId,strings)
              .orderByDesc(AccountPick::getAccountPickCreateTime)
              .list();
          toBeMergedAccountPicks.addAll(accountPicks);
        }
        if(CollectionUtil.isNotEmpty(toBeMergedAccountPicks)){
          List<String> idList = toBeMergedAccountPicks.stream().map(AccountPick::getAccountPickId)
              .collect(Collectors.toList());
          CollUtil.split(idList, 1000).forEach(accountPickService::removeBatchByIds);
          log.info("应用合并-API合并-更新账号提取配置-删除老的账号提取配置：{}",JSONObject.toJSONString(toBeMergedAccountPicks));
          AccountPick newAccountPick = new LambdaQueryChainWrapper<>(accountPickService.getBaseMapper())
              .eq(AccountPick::getApiId,resAppMergeApiCache.getApiId())
              .one();
          if(newAccountPick == null){
            newAccountPick = new AccountPick();
            BeanUtil.copyProperties(toBeMergedAccountPicks.get(0),newAccountPick);
            newAccountPick.setAppId(Long.valueOf(this.mergedAppId))
                .setApiId(Long.valueOf(resAppMergeApiCache.getApiId()))
                .setAccountPickId(null);
            accountPickService.save(newAccountPick);
            log.info("应用合并-API合并-更新账号提取配置-选择最近时间的配置信息写入数据库：{}",newAccountPick);
          }else {
            AccountPick toBeMergedAccountPick = toBeMergedAccountPicks.get(0);
            if(toBeMergedAccountPick.getAccountPickCreateTime().compareTo(newAccountPick.getAccountPickCreateTime())>0){
              AccountPick pick = new AccountPick();
              BeanUtil.copyProperties(toBeMergedAccountPick,pick);
              pick.setAccountPickId(newAccountPick.getAccountPickId())
                  .setAppId(Long.valueOf(this.mergedAppId))
                  .setApiId(Long.valueOf(resAppMergeApiCache.getApiId()));
              accountPickService.updateById(pick);
              log.info("应用合并-API合并-更新账号提取配置-数据库中已经存在配置信息：{} 修改为 {}",newAccountPick,pick);
            }
          }
        }
      }
    }catch (Exception e){
      log.error("应用合并-API合并-更新账号提取配置异常，忽略当前缓存，缓存详细信息为：{}", resAppMergeApiCache, e);
    }
    finally {
      if(CollectionUtil.isNotEmpty(toBeMergedAccountPicks)){
        List<String> idList = toBeMergedAccountPicks.stream().map(AccountPick::getAccountPickId)
            .collect(Collectors.toList());
        CollUtil.split(idList, 1000).forEach(accountPickService::removeBatchByIds);
        log.info("应用合并-API合并-更新账号提取配置-删除老的账号提取配置：{}",JSONObject.toJSONString(toBeMergedAccountPicks));
      }
    }
  }

  /**
   * API合并缓存入库 更新脆弱性风险 以及 脆弱性风险策略
   * <br>
   * <ul>
   *   <li>1.合并API关联的脆弱性风险，保留发现时间最早的一条数据</li>
   *   <li>2.修改脆弱性风险策略例外规则中的API</li>
   * </ul>
   *
   * @param resAppMergeApiCache 需要刷新入库的API合并缓存
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/8/25 15:58
   */
  private void sinkResApiFragility(ResAppMergeApiCache resAppMergeApiCache) {
    try {
      //脆弱性风险合并
      this.sinkResApiRiskFragility(resAppMergeApiCache);
      //脆弱性策略更新
      this.sinkResApiPolicyFragility(resAppMergeApiCache);
    } catch (Exception e) {
      log.error("应用合并-API合并-对应脆弱性风险策略更新入库失败", e);
    }
  }

  private void sinkResApiRiskFragility(ResAppMergeApiCache resAppMergeApiCache) {
    if (CollectionUtil.isEmpty(resAppMergeApiCache.getApiIdMergeSourceSet())) {
      return;
    }

    final String mergedAppId = this.mergedAppId;
    final String mergedApiId = resAppMergeApiCache.getApiId();
    final List<String> apiIds = CollectionUtil.newArrayList(resAppMergeApiCache.getApiIdMergeSourceSet());
    //构建合并后的脆弱性风险集合 主动设置主键ID
    //apiIds存在超长问题 需要分批处理
    List<RiskFragility> mergedRiskFragilities = new ArrayList<>();
    for (List<String> strings : CollectionUtil.split(apiIds, 1000)) {
      List<RiskFragility> riskFragilities = riskFragilityService.getBaseMapper()
          .buildMergedRiskFragilites(mergedApiId, mergedAppId, strings);
      mergedRiskFragilities.addAll(riskFragilities);
    }
    mergedRiskFragilities = mergedRiskFragilities.stream()
        .collect(Collectors.toMap(RiskFragility::getPolicyFragilityId, r->r,(r1, r2)->{
      if(r1.getDiscoverTime().isBefore(r2.getDiscoverTime())){
        return r1;
      }else {
        return r2;
      }
    })).values().stream().toList();

    if (CollectionUtil.isEmpty(mergedRiskFragilities)) {
      return;
    }

    //获取所有原始保留的脆弱性风险原始主键ID
    List<String> sourceRiskfragilityIds = mergedRiskFragilities.stream().map(RiskFragility::getRiskFragilityId).collect(Collectors.toList());

    //生成新的脆弱性风险的主键ID
    for (RiskFragility riskFragility : mergedRiskFragilities) {
      riskFragility.setRiskFragilityId(IdWorker.getIdStr());
    }

    log.info("应用合并-API合并-脆弱性风险合并 开始");
    //新增或更新合并后的脆弱性风险集合
    //mergedRiskFragilities存在超长问题 需要分批处理
    for (List<RiskFragility> riskFragilities : CollectionUtil.split(mergedRiskFragilities, 1000)) {
      riskFragilityService.getBaseMapper().insertOrUpdateRiskFragilites(mergedApiId, mergedAppId, riskFragilities);
    }
    log.info("应用合并-API合并-脆弱性风险合并-新增或更新合并后的脆弱性风险成功");
    log.debug("应用合并-API合并-脆弱性风险合并-新增或更新合并后的脆弱性风险为：{}", mergedRiskFragilities);

    //构建所有合并后脆弱性风险对应的处置记录
    apiIds.add(mergedApiId);
    List<RiskFragilityHandleLog> riskFragiltyHandleLogAppMerges = new ArrayList<>();
    for (List<String> strings : CollectionUtil.split(sourceRiskfragilityIds, 1000)) {
      List<RiskFragilityHandleLog> riskFragiltyHandleLogApps = riskFragilityHandleLogService.getBaseMapper()
          .buildMergedRiskFragilitiesHandleLogs(strings);
      riskFragiltyHandleLogAppMerges.addAll(riskFragiltyHandleLogApps);
    }
    log.info("应用合并-API合并-脆弱性风险合并-构建合并后的脆弱性风险处置记录成功");
    log.debug("应用合并-API合并-脆弱性风险合并-构建合并后的脆弱性风险处置记录为：{}", riskFragiltyHandleLogAppMerges);
    //查询合并后的脆弱性风险
    Map<String, String> policyIdRiskIdMap =
        mergedRiskFragilities.stream().collect(Collectors.toMap(RiskFragility::getPolicyFragilityId,
            RiskFragility::getRiskFragilityId, (s, s2) -> {
          log.warn("应用合并-API合并-脆弱性风险合并-构造合并后的脆弱性风险策略主键同脆弱性风险主键Map异常，存在多个值：保留{}，丢弃{}", s, s2);
          return s;
        }));
    //新增新的处置记录到合并后API对应的脆弱性风险下
    for (RiskFragilityHandleLog merge : riskFragiltyHandleLogAppMerges) {
      merge.setRiskFragilityId(Long.valueOf(policyIdRiskIdMap.get(merge.getPolicyFragilityId())));
      merge.setRiskFragilityHandleLogId(null);
    }
    if(CollectionUtil.isNotEmpty(riskFragiltyHandleLogAppMerges)){
      riskFragilityHandleLogService.saveBatch(riskFragiltyHandleLogAppMerges, 1000);
    }
    log.info("应用合并-API合并-脆弱性风险合并-写入合并后的脆弱性风险处置记录成功");
    log.debug("应用合并-API合并-脆弱性风险合并-写入合并后的脆弱性风险处置记录为：{}", riskFragiltyHandleLogAppMerges);

    //删除合并API以及被合并API对应脆弱性风险关联的所有处置记录
    List<String> allRiskFragilityIds = new ArrayList<>();
    for (List<String> strings : CollectionUtil.split(resAppMergeApiCache.getApiIdMergeSourceSet(), 1000)) {
      List<String> ids = new LambdaQueryChainWrapper<>(riskFragilityService.getBaseMapper()).select(
              RiskFragility::getRiskFragilityId).in(RiskFragility::getApiId, strings)
          .list().stream().map(RiskFragility::getRiskFragilityId).collect(Collectors.toList());
      allRiskFragilityIds.addAll(ids);
    }
    for (List<String> riskFragilityIds : CollectionUtil.split(allRiskFragilityIds, 1000)) {
      new LambdaUpdateChainWrapper<>(riskFragilityHandleLogService.getBaseMapper()).in(
          RiskFragilityHandleLog::getRiskFragilityId, riskFragilityIds).remove();
    }
    log.info("应用合并-API合并-脆弱性风险合并-删除合并API以及被合并API对应脆弱性风险关联的所有处置记录成功");

    //删除被合并API对应的脆弱性风险
    for (List<String> strings : CollectionUtil.split(resAppMergeApiCache.getApiIdMergeSourceSet(), 1000)) {
      new LambdaUpdateChainWrapper<>(riskFragilityService.getBaseMapper())
          .in(RiskFragility::getApiId,strings)
          .remove();
    }
    log.info("应用合并-API合并-脆弱性风险合并-删除被合并API对应的脆弱性风险成功");

    log.info("应用合并-API合并-脆弱性风险合并 结束");
  }

  private void sinkResApiPolicyFragility(ResAppMergeApiCache resAppMergeApiCache) {

    if (CollectionUtil.isEmpty(resAppMergeApiCache.getApiIdMergeSourceSet())) {
      return;
    }

    //查询是否存在关联的脆弱性风险策略
    long num = 0L;
    List<List<String>> splitList = CollectionUtil.split(resAppMergeApiCache.getApiIdMergeSourceSet(), 1000);
    for(List<String> strings : splitList){
      num += new LambdaQueryChainWrapper<>(policyResApiIgnoreRelationService.getBaseMapper())
          .eq(PolicyResApiIgnoreRelation::getPolicyClass,PolicyClassEnum.FRAGILITY)
          .in(PolicyResApiIgnoreRelation::getApiId, strings)
          .count();
      if(num!=0){
        break;
      }
    }
    if(num==0){
      return;
    }

    log.info("应用合并-API合并-脆弱性风险策略修改 开始");
    List<PolicyResApiIgnoreRelation> resApiIgnoreRelations = new ArrayList<>();
    for (List<String> strings : splitList) {
      List<PolicyResApiIgnoreRelation> resApiIgnoreRelationList  = new LambdaQueryChainWrapper<>(
          this.policyResApiIgnoreRelationService.getBaseMapper())
          .in(PolicyResApiIgnoreRelation::getApiId,strings)
          .eq(PolicyResApiIgnoreRelation::getPolicyClass,PolicyClassEnum.FRAGILITY)
          .list();
      resApiIgnoreRelations.addAll(resApiIgnoreRelationList);
    }
    log.info("应用合并-API合并-脆弱性风险策略修改-查询相关的脆弱性策略成功");
    log.debug("应用合并-API合并-脆弱性风险策略修改-查询到相关的脆弱性策略为：{}", resApiIgnoreRelations);
    List<String> policyIds = resApiIgnoreRelations.stream().map(PolicyResApiIgnoreRelation::getPolicyId).distinct()
        .collect(Collectors.toList());
    List<PolicyFragility> policyFragilities = new ArrayList<>();
    for (List<String> strings : CollectionUtil.split(policyIds, 1000)) {
      List<PolicyFragility> policyFragilityList =  policyFragilityService.listByIds(strings).stream().map(el -> {
        try {
          String ignoreRuleStr = el.getPolicyFragilityIgnoreRule();
          List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigs = JSON.parseArray(ignoreRuleStr,
              PolicyIgnoreRuleConfig.class);
          for (PolicyIgnoreRuleConfig ruleConfig : policyIgnoreRuleConfigs) {
            if (PolicyIgnoreRuleClassEnum.API.equals(ruleConfig.getIgnoreRuleClass())) {
              List<String> apiIgnores = ruleConfig.getIgnoreValueList();
              apiIgnores.removeAll(resAppMergeApiCache.getApiIdMergeSourceSet());
              apiIgnores.add(resAppMergeApiCache.getApiId());
            }
          }
          el.setPolicyFragilityIgnoreRule(JSONObject.toJSONString(policyIgnoreRuleConfigs));
        } catch (Exception e) {
          log.warn("应用合并-API合并-修改行为脆弱性策略({}-{})关联例外API异常，忽略当前修改，程序期望将 appIds-{} 替换为appId-{}，\n异常信息为：{}-{}",
              el.getPolicyFragilityId(), el.getPolicyFragilityName(), resAppMergeApiCache.getApiIdMergeSourceSet(),
              resAppMergeApiCache.getApiId(), e.getMessage(), Arrays.toString(e.getStackTrace()));
        }
        return el;
      }).collect(Collectors.toList());
      policyFragilities.addAll(policyFragilityList);
    }

    if(CollectionUtil.isNotEmpty(policyFragilities)){
      policyFragilityService.updateBatchById(policyFragilities, 1000);
    }
    //删除被合并的api同策略的关联关系
    List<String> apiIdList = resApiIgnoreRelations.stream().map(PolicyResApiIgnoreRelation::getApiId).toList();
    CollUtil.split(apiIdList, 1000).forEach(policyResApiIgnoreRelationService::removeBatchByIds);

    //删除合并应用同策略的关联关系 统一新增
    Set<PolicyResApiIgnoreRelation> relations = policyIds.stream().map(
        el -> new PolicyResApiIgnoreRelation().setTPolicyResApiIgnoreRelationId(IdWorker.getIdStr())
            .setPolicyId(el).setPolicyClass(PolicyClassEnum.FRAGILITY)
            .setApiId(resAppMergeApiCache.getApiId())).collect(Collectors.toSet());
    for (List<PolicyResApiIgnoreRelation> ignoreRelations : CollectionUtil.split(relations,1000)) {
      policyResApiIgnoreRelationService.getBaseMapper().insertOrDoNothingPolicyIgnoreRuleApiIdList(ignoreRelations);
    }
    log.info("应用合并-API合并-脆弱性风险策略修改 结束");
  }

  /**
   * API合并缓存入库 更新行为风险策略
   * <br>
   * <ul>
   *   <li>1.修改行为风险策略例外规则中的API</li>
   *   <li>2.修改行为风险策略指定范围中的API</li>
   * </ul>
   *
   * @param resAppMergeApiCache 需要刷新入库的API合并缓存
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/8/25 16:01
   */
  private void sinkResApiPolicyBehavior(ResAppMergeApiCache resAppMergeApiCache) {
    try {
      if (CollectionUtil.isEmpty(resAppMergeApiCache.getApiIdMergeSourceSet())) {
        return;
      }
      //查询是否存在关联的行为风险策略
      long num = 0L;
      List<List<String>> splitList = CollectionUtil.split(resAppMergeApiCache.getApiIdMergeSourceSet(), 1000);
      for (List<String> strings : splitList) {
        num += new LambdaQueryChainWrapper<>(policyResApiIgnoreRelationService.getBaseMapper())
            .eq(PolicyResApiIgnoreRelation::getPolicyClass, PolicyClassEnum.BEHAVIOR)
            .in(PolicyResApiIgnoreRelation::getApiId, strings)
            .count();
        if(num!=0){
          break;
        }
      }
      if (num != 0) {
        List<PolicyResApiIgnoreRelation> resApiIgnoreRelations = new ArrayList<>();
        for (List<String> strings : splitList) {
          List<PolicyResApiIgnoreRelation> resApiIgnoreRelationList  = new LambdaQueryChainWrapper<>(this.policyResApiIgnoreRelationService.getBaseMapper())
              .in(PolicyResApiIgnoreRelation::getApiId,strings)
              .eq(PolicyResApiIgnoreRelation::getPolicyClass,PolicyClassEnum.BEHAVIOR)
              .list();
          resApiIgnoreRelations.addAll(resApiIgnoreRelationList);
        }
        Set<String> policyIdSet = resApiIgnoreRelations.stream().map(PolicyResApiIgnoreRelation::getPolicyId)
            .collect(Collectors.toSet());
        List<PolicyBehavior> policyBehaviors = new ArrayList<>();
        for (List<String> strings : CollectionUtil.split(policyIdSet, 1000)) {
          List<PolicyBehavior> policyBehaviorList = policyBehaviorService.listByIds(strings).stream().map(el -> {
            try {
              String ignoreRuleStr = el.getPolicyBehaviorIgnoreRule();
              List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigs = JSON.parseArray(ignoreRuleStr,
                  PolicyIgnoreRuleConfig.class);
              for (PolicyIgnoreRuleConfig ruleConfig : policyIgnoreRuleConfigs) {
                if (PolicyIgnoreRuleClassEnum.API.equals(ruleConfig.getIgnoreRuleClass())) {
                  List<String> apiIgnores = ruleConfig.getIgnoreValueList();
                  apiIgnores.removeAll(resAppMergeApiCache.getApiIdMergeSourceSet());
                  apiIgnores.add(resAppMergeApiCache.getApiId());
                }
              }
              el.setPolicyBehaviorIgnoreRule(JSONObject.toJSONString(policyIgnoreRuleConfigs));
            } catch (Exception e) {
              log.warn("应用合并-API合并-修改行为风险策略({}-{})关联例外API异常，忽略当前修改，程序期望将 apiIds-{} 替换为apiId-{}，\n异常信息为：{}-{}",
                  el.getPolicyBehaviorId(), el.getPolicyBehaviorName(), resAppMergeApiCache.getApiIdMergeSourceSet(),
                  resAppMergeApiCache.getApiId(), e.getMessage(), Arrays.toString(e.getStackTrace()));
            }
            return el;
          }).collect(Collectors.toList());
          policyBehaviors.addAll(policyBehaviorList);
        }
        policyBehaviorService.updateBatchById(policyBehaviors, 1000);
        List<String> apiIdList = resApiIgnoreRelations.stream().map(PolicyResApiIgnoreRelation::getApiId).toList();
        CollUtil.split(apiIdList, 1000).forEach(policyResApiIgnoreRelationService::removeBatchByIds);
        //更新合并后的api同策略关联关系
        List<PolicyResApiIgnoreRelation> newPolicyRelations = policyIdSet.stream().map(
            el -> new PolicyResApiIgnoreRelation().setTPolicyResApiIgnoreRelationId(IdWorker.getIdStr())
                .setApiId(resAppMergeApiCache.getApiId()).setPolicyId(el)
                .setPolicyClass(PolicyClassEnum.BEHAVIOR)).collect(Collectors.toList());
        for (List<PolicyResApiIgnoreRelation> ignoreRelations : CollectionUtil.split(newPolicyRelations, 1000)) {
          policyResApiIgnoreRelationService.getBaseMapper().insertOrDoNothingPolicyIgnoreRuleApiIdList(ignoreRelations);
        }
      }

      //查询是否存在指定范围中涉及到相关API的行为风险策略
      num = 0L;
      for (List<String> strings : splitList) {
        num += new LambdaQueryChainWrapper<>(policyBehaviorApiApiRelationService.getBaseMapper())
            .in(PolicyBehaviorApiApiRelation::getApiId, strings)
            .count();
        if(num!=0){
          break;
        }
      }
      if (num != 0) {
        List<PolicyBehaviorApiApiRelation> policyBehaviorApiApiRelations = new ArrayList<>();
        for (List<String> strings : splitList) {
          List<PolicyBehaviorApiApiRelation> apiApiRelations = new LambdaQueryChainWrapper<>(this.policyBehaviorApiApiRelationService.getBaseMapper())
              .in(PolicyBehaviorApiApiRelation::getApiId,strings)
              .list();
          policyBehaviorApiApiRelations.addAll(apiApiRelations);
        }
        Set<PolicyBehaviorApiApiRelation> newPolicyBehaviorApiApiRelationSet = new HashSet<>();
        Set<String> policyIdSet = new HashSet<>();
        for (PolicyBehaviorApiApiRelation relation : policyBehaviorApiApiRelations) {
          policyIdSet.add(relation.getPolicyBehaviorId());
          newPolicyBehaviorApiApiRelationSet.add(
              new PolicyBehaviorApiApiRelation().setPolicyBehaviorId(relation.getPolicyBehaviorId())
                  .setApiId(resAppMergeApiCache.getApiId()));
        }
        List<String> apiIdList = policyBehaviorApiApiRelations.stream().map(PolicyBehaviorApiApiRelation::getApiId).toList();
        CollUtil.split(apiIdList, 1000).forEach(policyBehaviorApiApiRelationService::removeBatchByIds);
        if (CollectionUtil.isNotEmpty(newPolicyBehaviorApiApiRelationSet)) {
          policyBehaviorApiApiRelationService.saveBatch(newPolicyBehaviorApiApiRelationSet, 1000);
        }

        //更新行为风险策略中的指定API范围
        List<PolicyBehavior> policyBehaviors = new ArrayList<>();
        for (List<String> strings : CollectionUtil.split(policyIdSet, 1000)) {
          List<PolicyBehavior> policyBehaviorList = new LambdaQueryChainWrapper<>(policyBehaviorService.getBaseMapper())
              .select(PolicyBehavior::getPolicyBehaviorId, PolicyBehavior::getPolicyBehaviorApi)
              .in(PolicyBehavior::getPolicyBehaviorId,strings).list().stream().map(el->{
                try {
                  String policyBehaviorBodyStr = el.getPolicyBehaviorApi();
                  PolicyBehaviorApiConfig config = JSON.parseObject(policyBehaviorBodyStr, PolicyBehaviorApiConfig.class);
                  if (PolicyBehaviorApiDimensionClassEnum.API_SPECIFY.equals(config.getApiDimensionClass())) {
                    config.getApiIdList().removeAll(resAppMergeApiCache.getApiIdMergeSourceSet());
                    config.getApiIdList().add(resAppMergeApiCache.getApiId());
                  }
                  el.setPolicyBehaviorApi(JSONObject.toJSONString(config));
                } catch (Exception e) {
                  log.warn("应用合并-API合并-修改行为风险策略({}-{})设置检测范围涉及API异常，忽略当前修改，程序期望将 apiIds-{} 替换为apiId-{}，\n异常信息为：{}-{}",
                      el.getPolicyBehaviorId(), el.getPolicyBehaviorName(), resAppMergeApiCache.getApiIdMergeSourceSet(),
                      resAppMergeApiCache.getApiId(), e.getMessage(), Arrays.toString(e.getStackTrace()));
                }
                return el;
              }).collect(Collectors.toList());
          policyBehaviors.addAll(policyBehaviorList);
        }
        if (CollectionUtil.isNotEmpty(policyBehaviors)) {
          policyBehaviorService.updateBatchById(policyBehaviors, 1000);
        }
      }
    } catch (Exception e) {
      log.error("应用合并-API合并-对应行为风险策略更新入库失败", e);
    }
  }

  /**
   * API合并缓存入库,更新与行为风险的关联关系
   *
   * @param resAppMergeApiCache	需要刷新入库的API合并缓存
   *
   * @author zhen.li
   * @date 2024/10/12 11:01
   */
  private void sinkResApiRiskBehavior(ResAppMergeApiCache resAppMergeApiCache) {
    Set<String> apiIdMergeSourceSet = resAppMergeApiCache.getApiIdMergeSourceSet();
    if (CollectionUtil.isEmpty(apiIdMergeSourceSet)) {
      return;
    }
    try {
      // 根据被合并的原始API资源ID找到对应的行为风险ID集合
      List<String> riskBehaviorIdList = new LambdaQueryChainWrapper<>(this.riskBehaviorResApiRelationService.getBaseMapper()).in(
                      RiskBehaviorResApiRelation::getApiId, apiIdMergeSourceSet).list().stream()
              .map(RiskBehaviorResApiRelation::getRiskBehaviorId)
              .distinct()
              .toList();
      // 合并后的API资源ID
      String apiId = resAppMergeApiCache.getApiId();
      if (CollectionUtil.isNotEmpty(riskBehaviorIdList)) {
        // 先将原来的关联关系删除掉
        LambdaQueryWrapper<RiskBehaviorResApiRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(RiskBehaviorResApiRelation::getApiId, apiIdMergeSourceSet);
        this.riskBehaviorResApiRelationService.getBaseMapper().delete(wrapper);
        // 重新建立关联关系
        riskBehaviorIdList.forEach(riskBehaviorId -> this.riskBehaviorResApiRelationService.saveRiskBehaviorResApiRelation(riskBehaviorId, apiId));
      }
    } catch (Exception e) {
      log.error("应用合并-API合并-对应行为风险关联关系更新入库失败", e);
    }

    try {
      //对于API维度触发的行为风险进行合并
      //查询出合并后的行为风险基本数据 更新数据到数据库
      List<RiskBehavior> riskBehaviorList4MergeColumn = this.riskBehaviorService.getBaseMapper()
              .findRiskBehaviorMergeColumn(apiIdMergeSourceSet);
      if(CollectionUtil.isEmpty(riskBehaviorList4MergeColumn)){
        return;
      }
      //合并后保留不变字段的所有行为风险主键ID集合
      List<String> riskBehaviorIdHoldList = riskBehaviorList4MergeColumn.stream().map(RiskBehavior::getRiskBehaviorId).toList();
      //全部参与合并的行为风险主键ID集合
      List<String> riskBehaviorIdAllList = riskBehaviorList4MergeColumn.stream()
              .flatMap(riskBehavior -> CharSequenceUtil.split(riskBehavior.getRiskBehaviorIdAll(),StringPool.COMMA).stream())
              .collect(Collectors.toList());
      //查询获取所有不变字段数据
      Map<String,RiskBehavior> riskBehaviorMap = new LambdaQueryChainWrapper<>(this.riskBehaviorService.getBaseMapper())
              .select(
                      RiskBehavior::getRiskBehaviorId,
                      RiskBehavior::getRiskBehaviorSipRegionName,
                      RiskBehavior::getRiskBehaviorCurrHandleStatus,
                      RiskBehavior::getRiskBehaviorCurrHandleComment,
                      RiskBehavior::getRiskBehaviorCurrHandleUserId,
                      RiskBehavior::getRiskBehaviorCurrHandleTime,
                      RiskBehavior::getIsNoMoreAlarm
              )
              .in(RiskBehavior::getRiskBehaviorId,riskBehaviorIdHoldList)
              .list().stream().collect(Collectors.toMap(RiskBehavior::getRiskBehaviorId,el->el));

      //查询所有参与合并的行为风险对应的处置记录
      List<RiskBehaviorHandleLog> allRiskBehaviorHandleLogs = new LambdaQueryChainWrapper<>(this.riskBehaviorHandleLogService.getBaseMapper())
              .in(RiskBehaviorHandleLog::getRiskBehaviorId,riskBehaviorIdAllList)
              .list();
      //查询所有参与合并的行为风险对应的处置记录主键集合
      List<String> allRiskBehaviorHandleLogIds = allRiskBehaviorHandleLogs.stream().map(RiskBehaviorHandleLog::getRiskBehaviorHandleLogId)
              .collect(Collectors.toList());
      //对处置记录根据老的行为风险主键id分组
      Map<String,List<RiskBehaviorHandleLog>> riskBehaviorHandleLogMap = allRiskBehaviorHandleLogs.stream()
              .collect(Collectors.groupingBy(RiskBehaviorHandleLog::getRiskBehaviorId,Collectors.toList()));

      //最终写入到数据库的行为风险同端口记录集合
      List<RiskBehaviorIpPortRelation> riskBehaviorIpPortRelations = new ArrayList<>();
      //最终写入到数据库的行为风险同API记录集合
      List<RiskBehaviorResApiRelation> riskBehaviorResApiRelations = new ArrayList<>();
      //最终写入到数据库的行为风险处置记录集合
      List<RiskBehaviorHandleLog> finalSinkRiskBehaviorHandleLogs = new ArrayList<>();
      //构造最终写入到数据库中的行为风险数据
      JSONObject riskBehaviorBodyInfo = new JSONObject();
      riskBehaviorBodyInfo.put("apiId",resAppMergeApiCache.getApiId());
      riskBehaviorBodyInfo.put("apiMethod", resAppMergeApiCache.getApiMethod());
      riskBehaviorBodyInfo.put("apiPath", resAppMergeApiCache.getApiPath());
      String riskBehaviorBodyInfoStr = riskBehaviorBodyInfo.toJSONString();
      for (RiskBehavior riskBehavior : riskBehaviorList4MergeColumn) {
        String newRiskBehaviorId = snowflake.nextIdStr();
        String oldRiskBehaviorId = riskBehavior.getRiskBehaviorId();
        RiskBehavior behavior = riskBehaviorMap.get(oldRiskBehaviorId);
        riskBehavior.setRiskBehaviorSipRegionName(behavior.getRiskBehaviorSipRegionName());
        riskBehavior.setRiskBehaviorCurrHandleStatus(behavior.getRiskBehaviorCurrHandleStatus());
        riskBehavior.setRiskBehaviorCurrHandleComment(behavior.getRiskBehaviorCurrHandleComment());
        riskBehavior.setRiskBehaviorCurrHandleUserId(behavior.getRiskBehaviorCurrHandleUserId());
        riskBehavior.setRiskBehaviorCurrHandleTime(behavior.getRiskBehaviorCurrHandleTime());
        riskBehavior.setIsNoMoreAlarm(behavior.getIsNoMoreAlarm());
        riskBehavior.setRiskBehaviorBodyInfo(riskBehaviorBodyInfoStr);
        riskBehavior.setRiskBehaviorBodyClass(RiskBehaviorBodyClassEnum.API);
        riskBehavior.setRiskBehaviorReqDataTagName(CollectionUtil.join(
                CollectionUtil.distinct(CharSequenceUtil.splitTrim(
                        riskBehavior.getRiskBehaviorReqDataTagName(),StringPool.COMMA)),StringPool.COMMA));
        riskBehavior.setRiskBehaviorRspDataTagName(CollectionUtil.join(
                CollectionUtil.distinct(CharSequenceUtil.splitTrim(
                        riskBehavior.getRiskBehaviorRspDataTagName(),StringPool.COMMA)),StringPool.COMMA));

        //生成新的行为风险同API关联数据
        RiskBehaviorResApiRelation resApiRelation = new RiskBehaviorResApiRelation();
        resApiRelation.setRiskBehaviorId(newRiskBehaviorId);
        resApiRelation.setApiId(resAppMergeApiCache.getApiId());
        riskBehaviorResApiRelations.add(resApiRelation);

        //生成新增的行为风险同端口关联数据
        for (String s : this.mergedAppIpPortSet) {
          RiskBehaviorIpPortRelation riskBehaviorIpPortRelation = new RiskBehaviorIpPortRelation();
          riskBehaviorIpPortRelation.setRiskBehaviorId(Long.valueOf(newRiskBehaviorId));
          riskBehaviorIpPortRelation.setAppId(this.mergedAppId);
          riskBehaviorIpPortRelation.setAppIp(CharSequenceUtil.subBefore(s,"_",false));
          riskBehaviorIpPortRelation.setAppPort(Integer.valueOf(CharSequenceUtil.subAfter(s,"_",false)));
          riskBehaviorIpPortRelations.add(riskBehaviorIpPortRelation);
        }

        //查询获取行为风险处置记录数据
        List<RiskBehaviorHandleLog> riskBehaviorHandleLogs = riskBehaviorHandleLogMap.get(oldRiskBehaviorId);
        if(CollectionUtil.isNotEmpty(riskBehaviorHandleLogs)){
          for (RiskBehaviorHandleLog handleLog : riskBehaviorHandleLogs) {
            handleLog.setRiskBehaviorId(newRiskBehaviorId);
            handleLog.setRiskBehaviorHandleLogId(null);
            finalSinkRiskBehaviorHandleLogs.add(handleLog);
          }
        }
        riskBehavior.setRiskBehaviorId(newRiskBehaviorId);
      }

      //删除所有合并的行为风险对应的行为风险关联API关系数据
      Wrapper<RiskBehaviorResApiRelation> riskBehaviorResApiRelationWrapper =
              new LambdaQueryChainWrapper<>(this.riskBehaviorResApiRelationService.getBaseMapper())
                      .in(RiskBehaviorResApiRelation::getRiskBehaviorId,riskBehaviorIdAllList)
                      .getWrapper();
      this.riskBehaviorResApiRelationService.getBaseMapper().delete(riskBehaviorResApiRelationWrapper);


      //删除所有行为风险
      if(CollectionUtil.isNotEmpty(riskBehaviorIdAllList)){
        this.riskBehaviorService.getBaseMapper().deleteByIds(riskBehaviorIdAllList);
      }

      //删除所有行为风险的处置记录
      if(CollectionUtil.isNotEmpty(allRiskBehaviorHandleLogIds)){
        this.riskBehaviorHandleLogService.getBaseMapper().deleteByIds(allRiskBehaviorHandleLogIds);
      }

      //删除所有行为风险的端口关联数据
      Wrapper<RiskBehaviorIpPortRelation> riskBehaviorIpPortRelationWrapper =
              new LambdaQueryChainWrapper<>(this.riskBehaviorIpPortRelationMapper)
                      .in(RiskBehaviorIpPortRelation::getRiskBehaviorId,riskBehaviorIdAllList)
                      .getWrapper();
      this.riskBehaviorIpPortRelationMapper.delete(riskBehaviorIpPortRelationWrapper);

      //新增行为风险
      this.riskBehaviorService.saveBatch(riskBehaviorList4MergeColumn);

      //新增行为风险处置数据
      this.riskBehaviorHandleLogService.saveBatch(finalSinkRiskBehaviorHandleLogs);

      //新增行为风险API关联关系数据
      riskBehaviorResApiRelations.forEach(el->this.riskBehaviorResApiRelationService
              .saveRiskBehaviorResApiRelation(el.getRiskBehaviorId(), el.getApiId()));

      //新增行为风险端口关联关系数据
      this.riskBehaviorIpPortRelationMapper.insert(riskBehaviorIpPortRelations);

    }catch (Exception e){
      log.error("应用合并-API合并-API维度触发行为风险合并入库失败", e);
    }
  }

  private void sinkResApiBehavior(ResAppMergeApiCache resAppMergeApiCache){
    this.sinkResApiRiskBehavior(resAppMergeApiCache);
    this.sinkResApiPolicyBehavior(resAppMergeApiCache);
  }

  private void sinkResApiDataTagHitLog(ResAppMergeApiCache resAppMergeApiCache) {
    ResApiDataTagHitLog resApiDataTagHitLog = resAppMergeApiCache.getResApiDataTagHitLog();
    try {
      if(CharSequenceUtil.isNotBlank(resApiDataTagHitLog.getResApiDataTagHitLogId())){
        this.resApiDataTagHitLogService.updateById(resApiDataTagHitLog);
      }else {
        ResApiDataTagHitLog  resApiDataTagHitLogDb = this.resApiDataTagHitLogService.getOrBuildByResApiId(resAppMergeApiCache.getApiId());
        resAppMergeApiCache.addApiDataTagData(resApiDataTagHitLogDb.getResApiDataTagHitDetail());
        resAppMergeApiCache.saveDataTagDataHLLMapping();
        resApiDataTagHitLog  = resAppMergeApiCache.getResApiDataTagHitLog();
        resApiDataTagHitLog.setResApiDataTagHitLogId(resApiDataTagHitLogDb.getResApiDataTagHitLogId());
        this.resApiDataTagHitLogService.updateById(resApiDataTagHitLog);
      }
      if (CollectionUtil.isNotEmpty(resAppMergeApiCache.getApiIdMergeSourceSet())) {
        for (List<String> strings : CollectionUtil.split(resAppMergeApiCache.getApiIdMergeSourceSet(), 1000)) {
          new LambdaUpdateChainWrapper<>(resApiDataTagHitLogService.getBaseMapper()).in(ResApiDataTagHitLog::getApiId,
              strings).remove();
        }
      }
    } catch (Exception e) {
      log.error("应用合并-API合并-API合并 去重数据对应去重命中详情更新入库失败", e);
    }
  }

  private void sinkResApi(ResAppMergeApiCache resAppMergeApiCache) {
    try {
      //TODO 从开始合并到现在，如果这些API有入库，则更新的这部分将会丢失，待未来考虑锁定
      ResApiMergeEvent apiMergeEvent = new ResApiMergeEvent()
          .setMergedApiIdList(resAppMergeApiCache.getApiIdMergeSourceSet())
          .setMergeToApiId(resAppMergeApiCache.getApiId())
          .setAppId(resAppMergeApiCache.getAppId());
      EventPublisher.publishEvent(apiMergeEvent);
      this.resApiService.updateById(resAppMergeApiCache);
      if (CollectionUtil.isNotEmpty(resAppMergeApiCache.getApiIdMergeSourceSet())) {
        // 删除被合并API资源之前，保存API合并记录
        this.saveResAppMergeApiMergeLog(resAppMergeApiCache);
        CollUtil.split(resAppMergeApiCache.getApiIdMergeSourceSet(), 1000).forEach(this.resApiService::removeBatchByIds);
        // API合并之后，同步处理API审计日志聚合数据
        this.logAuditAggService.updateBatchAuditAggLogsByApi(resAppMergeApiCache, new ArrayList<>(resAppMergeApiCache.getApiIdMergeSourceSet()));
      }
    } catch (Exception e) {
      log.error("应用合并-API合并-API合并数据更新入库失败", e);
    }
  }

  private void saveResAppMergeApiMergeLog(ResAppMergeApiCache resAppMergeApiCache) {
    // 分批次保存合并记录
    CollUtil.split(resAppMergeApiCache.getApiIdMergeSourceSet(), 1000).forEach(el -> {
      List<ResApi> mergedFromApiIds = this.resApiService.listByIds(el);
      this.resApiMergeLogService.saveResApiMergeLog(resAppMergeApiCache, mergedFromApiIds);
    });
  }

  private void prepareBeforeSink(ResAppMergeApiCache resAppMergeApiCache) {
    resAppMergeApiCache.waitLock();
    resAppMergeApiCache.getCacheAvailable().set(false);
    resAppMergeApiCache.hookBeforeSave();
  }

  public static boolean isWithApiParamConfig(ResApi resApi) {
    return CollectionUtil.isNotEmpty(resApi.getApiParamConfig());
  }

  public void acquireReadLock() {
    this.apiCacheReadLock.lock();
  }

  public void releaseReadLock() {
    this.apiCacheReadLock.unlock();
  }

  public void acquireWriteLock() {
    this.apiCacheWriteLock.lock();
  }

  public void releaseWriteLock() {
    this.apiCacheWriteLock.unlock();
  }

}
