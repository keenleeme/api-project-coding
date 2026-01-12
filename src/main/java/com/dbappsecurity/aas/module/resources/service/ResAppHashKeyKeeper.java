package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.event.AppCacheUpdateAfterAppSplitEvent;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.AppCacheUpdateAfterAppMergeEvent;
import com.dbappsecurity.aas.event.ResAppMergeEvent;
import com.dbappsecurity.aas.event.ResAppSplitEvent;
import com.dbappsecurity.aas.module.res.app.definition.ResAppDefinitionConfig;
import com.dbappsecurity.aas.module.res.app.definition.ResAppDefinitionService;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelation;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashMetaData;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRecordLog;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.utils.NetIpUtil;
import com.dbappsecurity.aas.utils.StringToLongUtil;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 应用资产hashKey管理员
 * <br>
 * 用于监听应用合并和拆分动作，更新维护 1.应用资产hashKey同appId关联关系表 2.增量下发对应数据到指定kafka用于后端更新数据
 * 3.新增应用合并记录到数据库 4.新增应用拆分记录到数据库
 *
 * @author stream.shen
 * @ClassName ResAppHashKeyKeeper.java
 * @createTime 2025/7/9 15:34:00
 */
@Slf4j
@Component
public class ResAppHashKeyKeeper {

  private final ResAppSplitRecordLogService resAppSplitRecordLogService;

  private final ResAppHashKeyRelationService resAppHashKeyRelationService;

  private final ResAppDefinitionService resAppDefinitionService;

  private final ResAppMapper resAppMapper;

  public ResAppHashKeyKeeper(ResAppMapper resAppMapper, ResAppSplitRecordLogService resAppSplitRecordLogService,
      ResAppHashKeyRelationService resAppHashKeyRelationService,
      ResAppDefinitionService resAppDefinitionService) {
    this.resAppSplitRecordLogService = resAppSplitRecordLogService;
    this.resAppHashKeyRelationService = resAppHashKeyRelationService;
    this.resAppDefinitionService = resAppDefinitionService;
    this.resAppMapper = resAppMapper;
  }

  /**
   * 应用拆分事件监听
   *
   * @param resAppSplitEvent 应用拆分事件
   *
   * @return void
   *
   * @author stream.shen
   * @date 2025/7/9 15:44
   */
  @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT, value = ResAppSplitEvent.class)
  public void resAppSplit(ResAppSplitEvent resAppSplitEvent) {
    log.info("应用拆分-更新配置开始");

    ResApp srcResApp = resAppSplitEvent.getSrcResApp();
    String appName = resAppSplitEvent.getAppName();
    ResStatusEnum resStatus = resAppSplitEvent.getAppStatus();
    String appIpPort = srcResApp.getAppIpPort();
    String appDomain = srcResApp.getAppDomain();
    String appSplitRuleCondition = resAppSplitEvent.getAppSplitRuleCondition();

    if (CollectionUtil.isEmpty(resAppSplitEvent.getNewSplitApps())) {
      log.info("应用拆分-当前配置实际需要新增到PG数据库的应用资源集合(newSplitApps)为空，退出程序");
      return;
    }

    if (ObjectUtil.isNull(srcResApp)) {
      log.info("应用拆分-拆分来源应用资源(srcResApp)为空，退出程序");
      return;
    }

    if (CharSequenceUtil.isBlank(appName)) {
      log.info("应用拆分-拆分后的应用名称(appName)为空，退出程序");
      return;
    }

    if (ObjectUtil.isNull(resStatus)) {
      log.info("应用拆分-拆分后的应用状态(appStatus)为空，退出程序");
      return;
    }

    if (CharSequenceUtil.isBlank(appSplitRuleCondition)) {
      log.info("应用拆分-应用拆分规则表达式(appSplitRuleCondition)为空，退出程序");
      return;
    }

    List<ResAppHashMetaData> srcResAppHashKey = this.generateResAppHashKey(srcResApp);

    // 新增应用拆分记录
    ResAppSplitRecordLog resAppSplitRecordLog = new ResAppSplitRecordLog()
        .setAppName(appName)
        .setAppIpPort(appIpPort)
        .setAppDomain(appDomain)
        .setAppStatus(resStatus)
        .setAppSplitRuleCondition(appSplitRuleCondition)
        .setAppSplitTime(LocalDateTime.now())
        .setAppSplitDesc(JSONObject.toJSONString(resAppSplitEvent.getResAppSplitRuleResultVO()));
    this.resAppSplitRecordLogService.getBaseMapper().insert(resAppSplitRecordLog);

    //更新应用主键ID和hashKey关联表
    List<ResAppHashKeyRelation> relationList = new ArrayList<>();
    for (ResAppHashMetaData hashMetaData : srcResAppHashKey) {
      for (ResApp newSplitApp : resAppSplitEvent.getNewSplitApps()) {
        ResAppHashKeyRelation relation = new ResAppHashKeyRelation()
            .setHashKey(hashMetaData.getHashKey().toString())
            .setRawKey(hashMetaData.getRawKey())
            .setAppId(newSplitApp.getAppId());
        relationList.add(relation);
      }
    }
    this.resAppHashKeyRelationService.batchInsertOnConflictDoNothing(relationList);

    // 应用拆分后，更新完hashKey后，更新应用HashKey缓存
    EventPublisher.publishEvent(new AppCacheUpdateAfterAppSplitEvent(resAppSplitEvent.getNewSplitApps()));

    log.info("应用拆分-更新配置结束");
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
    log.info("应用合并-更新配置开始");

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

    String appDomain = resAppMergeEvent.getToAppDomain();
    if(CharSequenceUtil.isBlank(appDomain)){
      log.info("应用合并-合并目标应用域名(appDomain)为空，退出程序");
      return;
    }

    //根据fromAppIds查询出所有最上层应用主键ID 得到 allSrcSplitAppIds
    List<String> allSrcSplitAppIds = this.resAppMapper.selectRootAppIds(fromAppIds);
    List<ResApp> allSrcSplitResApps = this.resAppMapper.selectByIds(allSrcSplitAppIds);
    log.info("应用合并-所有最上层应用-{}",JSONObject.toJSONString(allSrcSplitResApps));
    //构造出所有最上层应用 应用主键ID对应的hashKey集合map
    Map<String,List<ResAppHashMetaData>> allSrcSplitAppIdHashKesMap = new HashMap<>();
    allSrcSplitResApps.forEach(el-> {
      el.setAppDomain(appDomain);
      allSrcSplitAppIdHashKesMap.put(el.getAppId(),this.generateResAppHashKeyInStr(el));
    });
    log.info("应用合并-所有最上层应用主键ID对应hashKey集合map-{}",JSONObject.toJSONString(allSrcSplitAppIdHashKesMap));

    //fromAppIds和allSrcSplitAppIds做差集得到所有本身是拆分而创建的应用主键ID(一定都存在在数据库中) allSplitAppIds
    List<String> allSplitAppIds = CollectionUtil.subtractToList(fromAppIds,allSrcSplitAppIds);
    //差集可能为空
    List<ResApp> allSplitResApps = new ArrayList<>();
    if(CollectionUtil.isNotEmpty(allSplitAppIds)){
      allSplitResApps = this.resAppMapper.selectByIds(allSplitAppIds);
      log.info("应用合并-当前合并来源应用包含拆分而来的应用-{}",JSONObject.toJSONString(allSplitResApps));
    }else {
      log.info("应用合并-当前合并来源应用未包含拆分而来的应用");
    }

    //依据allSrcSplitAppIds生成oldApplicationsHashKey
    // (这里不直接从hashKey和appId映射关系表中根据appId查询出hashKey，而是实时计算出来，在应用定义更新后立即进行应用合并时是查询不到映射关系的)
    List<ResAppHashMetaData> oldApplicationsHashKey = allSrcSplitAppIdHashKesMap.values().stream().flatMap(Collection::stream).distinct().toList();

    // 删除所有老应用的映射关系 这时还有 这些应用下拆分出来的应用 的映射关系还没更新
    new LambdaUpdateChainWrapper<>(this.resAppHashKeyRelationService.getBaseMapper())
        .in(ResAppHashKeyRelation::getAppId,CollectionUtil.union(allSrcSplitAppIds,allSplitAppIds))
        .remove();
    // 新增 应用的映射关系
    List<ResAppHashKeyRelation> resAppHashKeyRelations = new ArrayList<>();
    for (ResAppHashMetaData hashMetaData : oldApplicationsHashKey) {
      ResAppHashKeyRelation resAppHashKeyRelation = new ResAppHashKeyRelation();
      resAppHashKeyRelation.setAppId(appId);
      resAppHashKeyRelation.setHashKey(hashMetaData.getHashKey().toString());
      resAppHashKeyRelation.setRawKey(hashMetaData.getRawKey());
      resAppHashKeyRelations.add(resAppHashKeyRelation);
    }
    if(CollectionUtil.isNotEmpty(resAppHashKeyRelations)){
      this.resAppHashKeyRelationService.getBaseMapper().insert(resAppHashKeyRelations);
    }

    //变更所有原先就存在的应用的src_split_app_id 确保重启时能下发正确关联关系
    new LambdaUpdateChainWrapper<>(this.resAppMapper)
        .set(ResApp::getSplitSrcAppId,appId)
        .in(ResApp::getSplitSrcAppId, allSrcSplitAppIds)
        .update();

    // 应用合并后，更新完hashKey后，重新加载应用hashKey缓存
    EventPublisher.publishEvent(new AppCacheUpdateAfterAppMergeEvent(resAppHashKeyRelations));

    log.info("应用合并-更新配置结束");
  }

  private List<ResAppHashMetaData> generateResAppHashKeyInStr(ResApp resApp){
    return this.generateResAppHashKey(resApp);
  }

  /**
   * 生成应用资产对应HashKey
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.collect.app.AppHashKeyMatcher.HashMetaData>
   * @throws
   * @author stream.shen
   * @date 2025/11/13 14:57
  */
  private List<ResAppHashMetaData> generateResAppHashKey(ResApp resApp) {
    ResAppDefinitionConfig resAppDefinitionConfig = resAppDefinitionService.getResAppDefinitionConfig();
    String appDefinitionMode = resAppDefinitionConfig.getAppDefinitionMode();
    Integer appDefinitionSteps = Integer.valueOf(resAppDefinitionConfig.getAppDefinitionSteps());
    String appDomain = resApp.getAppDomain();

    return switch (appDefinitionMode) {
      case "ipPort" -> processIpPort(resApp.getAppIpPortCommandStr(), null, appDefinitionSteps);
      case "ipPortHost" -> processIpPortHost(resApp.getAppIpPortCommandStr(),  appDomain, appDefinitionSteps);
      case "host" -> {
        if(CharSequenceUtil.isNotBlank(appDomain)){
          yield CollectionUtil.newArrayList(generateResAppHashKey(null, null, appDomain, appDefinitionSteps));
        }else {
          log.info("应用定义模式为host，但appDomain为空，使用ipPort计算hashKey");
          yield processIpPort(resApp.getAppIpPortCommandStr(),null, appDefinitionSteps);
        }
      }
      default -> {
        log.warn("未知的应用定义模式: {}", appDefinitionMode);
        yield new ArrayList<>();
      }
    };
  }

  private List<ResAppHashMetaData> processIpPort(String ipPortStr, String domain, Integer appDefinitionSteps) {
    if (CharSequenceUtil.isBlank(ipPortStr)) {
      return new ArrayList<>();
    }
    return CharSequenceUtil.split(ipPortStr, ',').stream()
        .map(ipPort -> {
          List<String> parts = CharSequenceUtil.split(ipPort, '_');
          if (parts.size() != 2) {
            log.warn("无效的ip_port格式: {}", ipPort);
            return null;
          }
          String ip = NetIpUtil.expandIPv6(parts.get(0));
          String port = parts.get(1);

          return generateResAppHashKey(ip, port, domain,appDefinitionSteps);
        })
        .filter(Objects::nonNull)
        .toList();
  }

  private List<ResAppHashMetaData> processIpPortHost(String ipPortStr, String domain, Integer appDefinitionSteps) {
    if (CharSequenceUtil.isBlank(ipPortStr)) {
      return new ArrayList<>();
    }
    return CharSequenceUtil.split(ipPortStr, ',').stream()
        .map(ipPort -> {
          List<String> parts = CharSequenceUtil.split(ipPort, '_');
          if (parts.size() != 2) {
            log.warn("无效的ip_port格式: {}", ipPort);
            return null;
          }
          String ip = NetIpUtil.expandIPv6(parts.get(0));
          String port = parts.get(1);
          String finalDomain = domain;
          if(CharSequenceUtil.isBlank(domain)){
            log.info("应用定义模式为ipPortHost，但appDomain为空，使用ipPort-{}_{}代替appDomain计算hashKey",ip,port);
            finalDomain = CharSequenceUtil.concat(true,ip,"_",port);
          }

          return generateResAppHashKey(ip, port, finalDomain,appDefinitionSteps);
        })
        .filter(Objects::nonNull)
        .toList();
  }

  private ResAppHashMetaData generateResAppHashKey(String ip, String port, String domain ,Integer appDefinitionSteps) {
    List<String> keys = new ArrayList<>();

    if (CharSequenceUtil.isNotBlank(ip)) {
      keys.add(ip);
    }

    if (CharSequenceUtil.isNotBlank(port)) {
      keys.add(port);
    }

    if (CharSequenceUtil.isNotBlank(domain)) {
      keys.add(domain);
    }

    if(appDefinitionSteps != null) {
      keys.add(appDefinitionSteps.toString());
    }
    String appRawKey = CollectionUtil.join(keys, "_");
    long appHashKey = StringToLongUtil.stringToLong(appRawKey);
    log.info("appKey-{}, appHashKey-{}",CollectionUtil.join(keys, "_"),appHashKey);
    return new ResAppHashMetaData(appHashKey,appRawKey);
  }

}
