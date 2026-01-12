package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResAppSplitEvent;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIpPortQueryCondition;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppIpPortRelation;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRuleDto;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRuleResultVO;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRuleResultVO.ResAppInfo;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResAppIpPortRelationMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * 应用拆分规则服务类
 *
 *
 * @author stream.shen
 * @createTime 2025/07/07 10:07:00
 */
@Slf4j
@Service
public class ResAppSplitRuleService {

  private final ResAppMapper resAppMapper;

  private final Snowflake snowflake;

  private final ResAppIpPortRelationMapper resAppIpPortRelationMapper;

  public ResAppSplitRuleService(ResAppMapper resAppMapper, Snowflake snowflake,
      ResAppIpPortRelationMapper resAppIpPortRelationMapper) {
    this.resAppMapper = resAppMapper;
    this.snowflake = snowflake;
    this.resAppIpPortRelationMapper = resAppIpPortRelationMapper;
  }

  /**
   * 修改应用拆分规则
   *
   * @param resAppSplitRuleDto 应用拆分规则前端传输类
   * @return com.dbappsecurity.aas.module.resources.entity.ResAppSplitRuleResultVO
   * @throws
   * @author stream.shen
   * @date 2025/7/7 14:07
   */
  @Transactional
  public ResAppSplitRuleResultVO updateResAppSplitRule(ResAppSplitRuleDto resAppSplitRuleDto) {
    ResAppSplitRuleResultVO vo = new ResAppSplitRuleResultVO();
    String appSplitRuleCondition = resAppSplitRuleDto.getAppSplitRuleCondition();
    String appName = resAppSplitRuleDto.getAppName();
    ResStatusEnum appStatus = resAppSplitRuleDto.getAppStatus();
    String appId = resAppSplitRuleDto.getAppId();

    // 查询当前应用的最上层父级应用主键ID，在当前设计下只有一层父级，
    String rootAppId = this.resAppMapper.selectRootAppIds(CollectionUtil.newArrayList(appId)).getFirst();
    if(CharSequenceUtil.isBlank(rootAppId)){
      log.warn("应用拆分-查询不到最上层拆分来源应用，当前应用-{}对应src_split_app_id-{}不存在在数据库中，不允许拆分",appId,this.resAppMapper.selectById(appId).getSplitSrcAppId());
      throw ServiceExceptionUtil.buildException(ExceptionEnum.APP_SPLIT_NO_SRC_APP_ID_EXCEPTION);
    }
    ResApp rootResApp = this.resAppMapper.selectById(rootAppId);

    // 解析应用拆分规则表达式(appSplitRuleCondition)，生成需要拆分出来的全量URL前缀
    List<String> allUrlPrefixs = ResAppSplitRuleTreeParser.generateAllUrlPrefixFromAppSplitRuleCondition(appSplitRuleCondition);

    // 查询当前父级应用下已经被拆分出来的应用
    List<ResApp> existSplitApps = new LambdaQueryChainWrapper<>(this.resAppMapper)
        .select(ResApp::getAppId, ResApp::getUrlPrefix)
        .eq(ResApp::getSplitSrcAppId, rootAppId)
        .in(ResApp::getUrlPrefix, allUrlPrefixs)
        .list();

    List<ResAppInfo> existsAppsAfterSplit = new ArrayList<>();
    // 获取当前配置实际需要新增的拆分应用
    List<String> newSplitAppUrlPrefixs;
    if (CollectionUtil.isNotEmpty(existSplitApps)) {
      List<String> existSplitAppUrlPrefixs = existSplitApps.stream().map(ResApp::getUrlPrefix).toList();
      newSplitAppUrlPrefixs = CollectionUtil.subtractToList(allUrlPrefixs, existSplitAppUrlPrefixs);
      existsAppsAfterSplit = existSplitApps.stream().map(el -> {
        ResAppInfo info = new ResAppInfo();
        info.setAppId(el.getAppId());
        info.setUrlPrefix(el.getUrlPrefix());
        return info;
      }).toList();
    } else {
      newSplitAppUrlPrefixs = allUrlPrefixs;
    }

    // 生成写入PG数据库的应用资源集合
    List<ResApp> newResAppsAfterSplit = newSplitAppUrlPrefixs.stream().map(el -> {
      ResApp resApp = new ResApp();
      resApp.setAppId(snowflake.nextIdStr());
      resApp.setAppIpPort(rootResApp.getAppIpPort());
      resApp.setAppName(appName);
      resApp.setProtoApp(rootResApp.getProtoApp());
      resApp.setAppMainClass(rootResApp.getAppMainClass());
      resApp.setAppSubClass(rootResApp.getAppSubClass());
      resApp.setDiscoverTime(LocalDateTime.now());
      resApp.setLastActiveTime(LocalDateTime.now());
      resApp.setAppStatus(appStatus);
      resApp.setReqDataTagName("");
      resApp.setRspDataTagName("");
      resApp.setAppLifeCycle(ResLifeCycleEnum.NEW);
      resApp.setAppDomain(rootResApp.getAppDomain());
      resApp.setAppDestDomain("");
      resApp.setAppSrcDomain("");
      resApp.setIsDepartFrontier(0);
      resApp.setIsDepartSecurityDomain(0);
      resApp.setAppVisitNum(0L);
      resApp.setSplitSrcAppId(rootAppId);
      resApp.setUrlPrefix(el);
      return resApp;
    }).toList();
    this.resAppMapper.insert(newResAppsAfterSplit);

    //生成应用和ipPort关联关系
    List<ResAppIpPortRelation> resAppIpPortRelations = new ArrayList<>();
    for (ResApp resApp : newResAppsAfterSplit) {
      for (AppIpPortQueryCondition condition : ResApp.getAppIpPortQueryCondition(resApp.getAppIpPort())) {
        ResAppIpPortRelation relation = new ResAppIpPortRelation()
            .setAppIpPortRelationId(snowflake.nextIdStr())
            .setAppId(resApp.getAppId())
            .setAppIp(condition.getDIp())
            .setAppPort(condition.getDPort());
        resAppIpPortRelations.add(relation);
      }
    }
    if(CollectionUtil.isNotEmpty(resAppIpPortRelations)){
      this.resAppIpPortRelationMapper.insertBatchOnConflictDoNothing(resAppIpPortRelations);
    }

    //生成接口返回数据
    List<ResAppInfo> newAppsAfterSplit = newResAppsAfterSplit.stream().map(el -> {
      ResAppInfo resAppInfo = new ResAppInfo();
      resAppInfo.setUrlPrefix(el.getUrlPrefix());
      resAppInfo.setAppId(el.getAppId());
      return resAppInfo;
    }).toList();

    vo.setNewAppsAfterSplit(newAppsAfterSplit);
    vo.setExistsAppsAfterSplit(existsAppsAfterSplit);
    vo.setSplitSrcAppId(appId);

    ResAppSplitEvent resAppSplitEvent = new ResAppSplitEvent()
        .setAppSplitRuleCondition(appSplitRuleCondition)
        .setSrcResApp(rootResApp)
        .setAppName(appName)
        .setAppStatus(appStatus)
        .setNewSplitApps(newResAppsAfterSplit)
        .setResAppSplitRuleResultVO(vo);
    EventPublisher.publishEvent(resAppSplitEvent);

    return vo;
  }

}
