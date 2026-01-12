package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.ConfigImportEvent;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.LicenseImportEvent;
import com.dbappsecurity.aas.event.ResAccountMergeEvent;
import com.dbappsecurity.aas.event.ResAppMergeAccountEndEvent;
import com.dbappsecurity.aas.event.ResAppMergeAccountStartEvent;
import com.dbappsecurity.aas.event.ResAppMergeCkSyncEvent;
import com.dbappsecurity.aas.event.ResAppMergeEvent;
import com.dbappsecurity.aas.event.ResAppUpdateEvent;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupResAppRelation;
import com.dbappsecurity.aas.module.asset.group.service.AssetGroupResAppRelationService;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditAggService;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.dispatch.entity.AppNameFindConfigVO;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.module.license.service.ILicenseGetService;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorApiAppRelation;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyResAccountIgnoreRelation;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyResAppIgnoreRelation;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorApiConfig;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorApiConfig.PolicyBehaviorApiDimensionClassEnum;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyIgnoreRuleConfig;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyResAccountIgnoreRelationMapper;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyBehaviorApiAppRelationService;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyBehaviorService;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyResAppIgnoreRelationService;
import com.dbappsecurity.aas.module.res.app.service.ResAppMergeTaskService;
import com.dbappsecurity.aas.module.resources.entity.AppNameImportItemDTO;
import com.dbappsecurity.aas.module.resources.entity.AppNameImportResultBO;
import com.dbappsecurity.aas.module.resources.entity.AppNameImportResultDetailBO;
import com.dbappsecurity.aas.module.resources.entity.AppNameImportResultVO;
import com.dbappsecurity.aas.module.resources.entity.LlmAuditConfigResponseVO;
import com.dbappsecurity.aas.module.resources.entity.LlmAuditUpdateDTO;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.entity.ResAccountMergeBO;
import com.dbappsecurity.aas.module.resources.entity.ResAccountPersonRelate;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppBO;
import com.dbappsecurity.aas.module.resources.entity.ResAppFastTimeUpdateBO;
import com.dbappsecurity.aas.module.resources.entity.ResAppFileRelate;
import com.dbappsecurity.aas.module.resources.entity.ResAppIpInfo;
import com.dbappsecurity.aas.module.resources.entity.ResAppIpPortRelation;
import com.dbappsecurity.aas.module.resources.entity.ResAppLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResAppMergeBO;
import com.dbappsecurity.aas.module.resources.entity.ResAppMergeDTO;
import com.dbappsecurity.aas.module.resources.entity.ResAppQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAppSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResAppVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.LlmTypeEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppIpPortRelationMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeApiMain;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker.ExecutionStatusEnum;
import com.dbappsecurity.aas.module.resources.merge.url.ResAppMergeUrlMain;
import com.dbappsecurity.aas.module.resources.task.AppAutoMergeJob;
import com.dbappsecurity.aas.module.resources.task.AppAutoMergePolicySameDomainName;
import com.dbappsecurity.aas.module.resources.task.IAppAutoMergePolicy;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpPortRelation;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorIpPortRelationMapper;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.service.PolicyFragilityService;
import com.dbappsecurity.aas.module.search.condition.service.SearchConditionService;
import com.dbappsecurity.aas.module.system.config.entity.SystemConfig;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import com.dbappsecurity.aas.utils.NetIpUtil;
import com.google.common.base.Splitter;
import com.lmax.disruptor.TimeoutException;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.binding.MapperMethod;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 应用资源 服务类
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@Slf4j
@Service
public class ResAppService extends ServiceImpl<ResAppMapper, ResApp> {

  private static final String CACHE_NAME = "APP_LIFE_CYCLE_CONFIG";

  private final ResAppMergeExecutionStatusLocker statusLocker;

  private final KafkaSender kafkaSender;

  private final ResApiMapper resApiMapper;

  private final ResAppMapper resAppMapper;

  private final SystemConfigService systemConfigService;

  private final ResAppFileRelateService resAppFileRelateService;

  private final DictIpService dictIpService;

  private final AppConfig appConfig;

  private final ResAccountService resAccountService;

  private final PolicyResAccountIgnoreRelationMapper policyResAccountIgnoreRelationMapper;

  private final ResAppIpPortRelationMapper resAppIpPortRelationMapper;

  private final ResAccountPersonRelateService resAccountPersonRelateService;

  private final PolicyBehaviorService policyBehaviorService;

  private final PolicyFragilityService policyFragilityService;

  private final PolicyResAppIgnoreRelationService policyResAppIgnoreRelationService;

  private final PolicyBehaviorApiAppRelationService policyBehaviorApiAppRelationService;

  private final ResAppMergeApiMain resAppMergeApiMain;

  private final ResAppMergeUrlMain resAppMergeUrlMain;

  private final LogAuditAggService logAuditAggService;

  private final SearchConditionService searchConditionService;

  private final Snowflake snowflake;

  private final AssetGroupResAppRelationService assetGroupResAppRelationService;

  private final RiskBehaviorIpPortRelationMapper riskBehaviorIpPortRelationMapper;

  private final ILicenseGetService licenseGetService;

  /**
   * 上次读取到的许可中的大模型流量审计授权状态，用于每天零点判断大模型流量审计功能是否有变化，从而决定是否需要通知后台
   */
  private Boolean lastLicenseLlmAuditAvailable;

  private final ResAppMergeTaskService resAppMergeTaskService;

  public ResAppService(ResAppMergeExecutionStatusLocker statusLocker, KafkaSender kafkaSender,
      ResApiMapper resApiMapper, ResAppMapper resAppMapper, DictIpService dictIpService,
      SystemConfigService systemConfigService, ResAppFileRelateService resAppFileRelateService, AppConfig appConfig,
      ResAccountService resAccountService, PolicyResAccountIgnoreRelationMapper policyResAccountIgnoreRelationMapper,
      ResAppIpPortRelationMapper resAppIpPortRelationMapper,
      ResAccountPersonRelateService resAccountPersonRelateService, PolicyBehaviorService policyBehaviorService,
      PolicyFragilityService policyFragilityService,
      PolicyResAppIgnoreRelationService policyResAppIgnoreRelationService,
      PolicyBehaviorApiAppRelationService policyBehaviorApiAppRelationService, ResAppMergeApiMain resAppMergeApiMain,
      LogAuditAggService logAuditAggService, SearchConditionService searchConditionService,
      ResAppMergeUrlMain resAppMergeUrlMain,
      Snowflake snowflake, AssetGroupResAppRelationService assetGroupResAppRelationService,
      RiskBehaviorIpPortRelationMapper riskBehaviorIpPortRelationMapper, ILicenseGetService licenseGetService,
      ResAppMergeTaskService resAppMergeTaskService) {
    this.statusLocker = statusLocker;
    this.kafkaSender = kafkaSender;
    this.resApiMapper = resApiMapper;
    this.resAppMapper = resAppMapper;
    this.dictIpService = dictIpService;
    this.systemConfigService = systemConfigService;
    this.resAppFileRelateService = resAppFileRelateService;
    this.appConfig = appConfig;
    this.resAccountService = resAccountService;
    this.policyResAccountIgnoreRelationMapper = policyResAccountIgnoreRelationMapper;
    this.resAppIpPortRelationMapper = resAppIpPortRelationMapper;
    this.resAccountPersonRelateService = resAccountPersonRelateService;
    this.policyBehaviorService = policyBehaviorService;
    this.policyFragilityService = policyFragilityService;
    this.policyResAppIgnoreRelationService = policyResAppIgnoreRelationService;
    this.policyBehaviorApiAppRelationService = policyBehaviorApiAppRelationService;
    this.resAppMergeApiMain = resAppMergeApiMain;
    this.resAppMergeUrlMain = resAppMergeUrlMain;
    this.logAuditAggService = logAuditAggService;
    this.searchConditionService = searchConditionService;
    this.snowflake = snowflake;
    this.assetGroupResAppRelationService = assetGroupResAppRelationService;
    this.riskBehaviorIpPortRelationMapper = riskBehaviorIpPortRelationMapper;
    this.licenseGetService = licenseGetService;
    this.resAppMergeTaskService = resAppMergeTaskService;
  }


  /**
   * 修改应用资源
   *
   * @param resApp 修改应用资源实体对象
   *
   * @return ResApp
   *
   * @author stream.shen
   * @date 2022/06/24 16:42:00
   */
  @Transactional(rollbackFor = Exception.class)
  public ResAppBO updateResApp(ResAppBO resApp) {
    resApp.setAppNameUser(resApp.getAppName());
    resApp.setAppName(null);
    List<String> authAppIdList = resApp.getAuthAppIdList();
    List<ResApp> resApps;
    if(CollectionUtil.isNotEmpty(authAppIdList)){
       resApps = Splitter.on(",").splitToStream(resApp.getAppId())
          .filter(appId -> CollectionUtil.contains(resApp.getAuthAppIdList(), appId))
          .map(appId -> {
            ResApp bo = new ResApp();
            BeanUtils.copyProperties(resApp, bo);
            bo.setAppId(appId);
            return bo;
          }).collect(Collectors.toList());
    }else {
      resApps = Splitter.on(",").splitToStream(resApp.getAppId())
          .map(appId -> {
            ResApp bo = new ResApp();
            BeanUtils.copyProperties(resApp, bo);
            bo.setAppId(appId);
            return bo;
          }).collect(Collectors.toList());
    }
    if (CollectionUtil.isNotEmpty(resApps)) {
      this.updateBatchById(resApps);
    }
    resApp.setAppName(resApp.getAppNameUser());
    EventPublisher.publishEventAsync(new ResAppUpdateEvent(
        resApps.stream().map(ResApp::getAppId)
            .mapToLong(Long::valueOf).boxed().toList()));
    return resApp;
  }

  /**
   * 查询应用资源列表
   *
   * @param query 应用资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResAppVO>
   *
   * @author stream.shen
   * @date 2022/06/21 15:22:00
   */
  public Pages<ResAppVO> getResAppPages(ResAppQuery query) {
    this.handleResAppQuery(query);
    //关键应用需要置顶，并且同时要支持字段排序，对page进行特殊处理
    PageDTO<ResApp> p = query.getPages().toMpPage(ResApp.class);
    Page<ResAppVO> page = this.baseMapper.findResAppPage(p, query);
    if (!query.getSubstepQuery() || query.getRelatedQuery()) {
      fillResAppVo(page.getRecords(), query.getExportFlag());
    }
    return Pages.fromMpPage(page);
  }

  /**
   * 填充关联字段
   *
   * @param page page
   */
  private void fillResAppVo(List<ResAppVO> page, Boolean exportFlag) {
    List<CompletableFuture<Void>> futureList = new ArrayList<>();
    for (ResAppVO appVO : page) {
      CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
        long resFileCount = new LambdaQueryChainWrapper<>(resAppFileRelateService.getBaseMapper()).eq(
            ResAppFileRelate::getAppId,
            appVO.getAppId()).count();
        // 应用关联的API资源数量，只统计非扫描类资产数量
        long resApiCount = new LambdaQueryChainWrapper<>(resApiMapper).eq(ResApi::getApiClass, ApiClassEnum.API)
            .eq(ResApi::getIsScanningAssets, YesNoEnum.NO)
            .eq(ResApi::getAppId, appVO.getAppId()).count();
        // 应用关联的账号数量，只统计有效账号数
        long resAccountCount = new LambdaQueryChainWrapper<>(resAccountService.getBaseMapper())
            .eq(ResAccount::getIsValidLoginUser, YesNoEnum.YES)
            .eq(ResAccount::getAppId, appVO.getAppId()).count();
        String appDestDomainName = dictIpService.convertIpDictIdToName(appVO.getAppDestDomain());
        String appSrcDomainName = dictIpService.convertIpDictIdToName(appVO.getAppSrcDomain());
        appVO.setResApiCount(resApiCount).setResFileCount(resFileCount).setResAccountCount(resAccountCount);
        if (StrUtil.isBlank(appDestDomainName)) {
          appVO.setAppDestDomain("互联网");
          appVO.setAppDestDomainId("-1");
        } else {
          appVO.setAppDestDomain(appDestDomainName);
        }
        if (StrUtil.isBlank(appSrcDomainName)) {
          appVO.setAppSrcDomain("互联网");
          appVO.setAppSrcDomainId("-1");
        } else {
          appVO.setAppSrcDomain(appSrcDomainName);
        }
        if (StrUtil.isBlank(appVO.getAppDomain())) {
          appVO.setAppDomain("--");
        }
        if (exportFlag) {
          // 如果应用IP端口长度超过32767，则截取超过的部分
          if (StrUtil.isNotBlank(appVO.getAppIpPort()) && appVO.getAppIpPort().length() > 32767) {
            appVO.setAppIpPort(appVO.getAppIpPort().substring(0, 32767));
          }
        }
      });
      futureList.add(future);
    }
    CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();
  }

  /**
   * 查询应用资源列表(用于下拉框选择应用资源)
   *
   * @param resApp 应用资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResAppVO>
   *
   * @author stream.shen
   * @date 2023/5/8 10:04
   */
  public Pages<ResAppVO> getResAppSimplePages(ResAppQuery resApp) {
    this.handleResAppQuery(resApp);
    Page<ResAppVO> page = this.baseMapper.findResAppSimplePage(resApp.getPages().toMpPage(ResApp.class), resApp);
    return Pages.fromMpPage(page);
  }

  /**
   * 根据应用IP表达式查询出所有满足表达式的应用资源ID
   * <p>IP表达式支持：单个IP：10.149.223.101，IP范围：10.149.220.1-10.149.223.255，通配符匹配：10.149.223.*，子网掩码：10.149.223.1/24</p>
   *
   * @param query	应用资源查询条件对象
   *
   * @author zhen.li
   * @date 2024/7/18 15:10
  */
  private void handleResAppQuery(ResAppQuery query) {
    // 获取应用IP表达式
    String appIpExp = query.getAppIpExp();
    if (CharSequenceUtil.isBlank(appIpExp)) {
      return;
    }
    // 先根据条件查询出符合基础条件的应用ID和应用IP
    List<ResAppIpInfo> resAppIpInfo = this.baseMapper.findResAppIpInfo(query);
    Set<String> appIdSet = new HashSet<>();
    for (ResAppIpInfo appIpInfo : resAppIpInfo) {
      String appIp = appIpInfo.getAppIp();
      List<String> appIpList = CharSequenceUtil.split(appIp, StrPool.COMMA);
      for (String ip : appIpList) {
        boolean match = NetIpUtil.isMatch(ip, appIpExp);
        if (match) {
          appIdSet.add(appIpInfo.getAppId());
          break;
        }
      }
    }
    if(CollectionUtil.isEmpty(appIdSet)){
      appIdSet.add("-1");
    }
    query.setAppIdByIp(CharSequenceUtil.join(StrPool.COMMA, appIdSet));
  }

  /**
   * 获取单个应用资源
   *
   * @param resAppId 应用资源ID
   *
   * @return ResAppVO
   *
   * @author stream.shen
   * @date 2022/06/24 16:42:00
   */
  public ResAppVO getResApp(Long resAppId) {
    ResAppVO resAppVO = new ResAppVO();
    ResApp resApp = this.getById(resAppId);
    if (ObjectUtil.isNotNull(resApp)) {
      BeanUtils.copyProperties(resApp, resAppVO);
      if (CharSequenceUtil.isNotBlank(resApp.getAppNameUser())) {
        resAppVO.setAppName(resApp.getAppNameUser());
      }
      long resFileCount = new LambdaQueryChainWrapper<>(resAppFileRelateService.getBaseMapper()).eq(
              ResAppFileRelate::getAppId, resAppId)
          .count();
      long resApiCount = new LambdaQueryChainWrapper<>(resApiMapper).eq(ResApi::getApiClass, ApiClassEnum.API)
          .eq(ResApi::getAppId, resAppId).count();
      long resAccountCount = new LambdaQueryChainWrapper<>(resAccountService.getBaseMapper()).eq(ResAccount::getAppId,
              resApp.getAppId())
          .count();
      String appDestDomainName = dictIpService.convertIpDictIdToName(resApp.getAppDestDomain());
      String appSrcDomainName = dictIpService.convertIpDictIdToName(resApp.getAppSrcDomain());
      resAppVO.setResApiCount(resApiCount).setResFileCount(resFileCount).setResAccountCount(resAccountCount);
      if (StrUtil.isBlank(appDestDomainName)) {
        resAppVO.setAppDestDomain("互联网");
        resAppVO.setAppDestDomainId("-1");
      } else {
        resApp.setAppDestDomain(appDestDomainName);
      }
      if (StrUtil.isBlank(appSrcDomainName)) {
        resAppVO.setAppSrcDomain("互联网");
        resAppVO.setAppSrcDomainId("-1");
      } else {
        resAppVO.setAppSrcDomain(appSrcDomainName);
      }
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return resAppVO;
  }

  /**
   * 删除应用资源
   *
   * @param resAppId 应用资源ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<ResAppVO>
   *
   * @author stream.shen
   * @date 2022/06/24 16:42:00
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<ResAppVO> delete(Collection<Long> resAppId) {
    if (CollectionUtil.isEmpty(resAppId)) {
      return new ArrayList<>(0);
    }
    Wrapper<ResApp> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper).in(ResApp::getAppId, resAppId)
        .getWrapper();
    List<ResApp> resAppList = this.baseMapper.selectList(wrapper);
    ArrayList<ResAppVO> voList = resAppList.stream().map(o -> {
      ResAppVO vo = new ResAppVO();
      BeanUtils.copyProperties(o, vo);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    return voList;
  }

  /**
   * 根据IP端口获取应用资源
   *
   * @param appIp   应用IP
   * @param appPort 应用端口
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApp 此IP端口对应的应用资源
   *
   * @author spike.wang
   * @date 2022/6/29 21:16
   */
  public ResApp getByIpPort(String appIp, Integer appPort) {
    return this.baseMapper.getByIpPort(appIp, appPort);
  }

  /**
   * 批量更新应用的最后活跃时间
   *
   * @param updateBOList 待更新的保存了活跃时间的对象列表
   *
   * @author spike.wang
   * @date 2022/6/29 21:46
   */
  @Transactional(rollbackFor = Exception.class)
  public void batchUpdateActiveTime(Collection<ResAppFastTimeUpdateBO> updateBOList) {
    this.executeBatch(updateBOList, (sqlSession, entity) -> {
      Long lastActiveTimeUs = entity.getLastActiveTimeUs();
      LocalDateTime lastActiveTime = LocalDateTimeUtil.of(TimeUnit.MICROSECONDS.toMillis(lastActiveTimeUs));

      MapperMethod.ParamMap<Object> param = new MapperMethod.ParamMap<>();
      param.put("appId", entity.getAppId());
      param.put("activeTime", lastActiveTime);

      sqlSession.update(ResAppMapper.UPDATE_ACTIVE_TIME_BY_ID_METHOD_NAME, param);
    });
  }

  /**
   * 导出APP资源文件
   *
   * @param resAppQuery APP资源查询条件对象
   *
   * @return com.alibaba.fastjson.JSONObject
   *
   * @author stream.shen
   * @date 2022/11/22 13:42
   */
  public JSONObject exportResApp(ResAppQuery resAppQuery) {
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateResAppName();
      exportResultPath =
          appConfig.getExcelExportDir() + "应用清单" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS") + ".xlsx";
      //输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出应用资源的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出应用资源的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      //查询数据库数据
      this.handleResAppQuery(resAppQuery);
      resAppQuery.getPages().setCurrentPage(-1L).setPageSize(-1L);
      resAppQuery.setExportFlag(true);
      Pages<ResAppVO> resAppPages = this.getResAppPages(resAppQuery);
      //查询下拉框数据
      Map<Integer, List<String>> selectMap = new HashMap<>();
      //应用状态
      selectMap.put(4,
          Arrays.stream(ResStatusEnum.values()).map(ResStatusEnum::getDesc).filter(CharSequenceUtil::isNotBlank)
              .collect(Collectors.toList()));
      //生命周期
      selectMap.put(5,
          Arrays.stream(ResLifeCycleEnum.values()).map(ResLifeCycleEnum::getDesc).collect(Collectors.toList()));
      //部署域
      selectMap.put(6,
          this.getResAppQueryConditionDestDomainSelect(resAppQuery).stream().map(ResAppSelectVO::getAppDestDomainName)
              .collect(Collectors.toList()));
      //访问域
      selectMap.put(7,
          this.getResAppQueryConditionSrcDomainSelect(resAppQuery).stream().map(ResAppSelectVO::getAppSrcDomainName)
              .collect(Collectors.toList()));
      EasyExcel.write(exportResultPath).withTemplate(exportTemplatePath).sheet(0, "应用清单")
          .registerWriteHandler(new SelectSheetWriteHandler(selectMap)).doFill(resAppPages.getData());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出应用资源Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

  /**
   * 应用生命周期分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   *
   * @author stream.shen
   * @date 2022/11/24 9:42
   */
  public ArrayList<ResAppChart> resAppLifeCycleDistribution(ResAppQuery resAppQuery) {
    this.handleResAppQuery(resAppQuery);
    return this.getBaseMapper().resAppLifeCycleDistribution(resAppQuery);
  }

  /**
   * 应用协议分布
   *
   * @param resAppQuery	查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   *
   * @author zhen.li
   * @date 2024/10/22 11:07
  */
  public ArrayList<ResAppChart> resAppProtoAppDistribution(ResAppQuery resAppQuery) {
    this.handleResAppQuery(resAppQuery);
    return this.getBaseMapper().resAppProtoAppDistribution(resAppQuery);
  }

  /**
   * 应用状态分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   *
   * @author stream.shen
   * @date 2022/11/24 9:42
   */
  public ArrayList<ResAppChart> resAppStatusDistribution(ResAppQuery resAppQuery) {
    this.handleResAppQuery(resAppQuery);
    return this.getBaseMapper().resAppStatusDistribution(resAppQuery);
  }

  /**
   * 应用部署域分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   *
   * @author stream.shen
   * @date 2022/11/24 9:42
   */
  public ArrayList<ResAppChart> resAppDestDomainDistribution(ResAppQuery resAppQuery) {
    this.handleResAppQuery(resAppQuery);
    return this.getBaseMapper().resAppDestDomainDistribution(resAppQuery);
  }

  /**
   * 应用访问域分布
   *
   * @param resAppQuery 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   *
   * @author zhen.li
   * @date 2023/5/22 11:29
   */
  public ArrayList<ResAppChart> resAppSrcDomainDistribution(ResAppQuery resAppQuery) {
    this.handleResAppQuery(resAppQuery);
    return this.getBaseMapper().resAppSrcDomainDistribution(resAppQuery);
  }

  /**
   * 获取应用资源中部署域的所有数据去重集合
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResAppSelectVO>
   *
   * @author stream.shen
   * @date 2022/11/24 12:44
   */
  public ArrayList<ResAppSelectVO> getResAppQueryConditionDestDomainSelect(ResAppQuery query) {
    this.handleResAppQuery(query);
    return this.baseMapper.getResAppQueryConditionDestDomainSelect(query);
  }

  /**
   * 获取应用资源中访问域的所有数据去重集合
   *
   * @param query 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResAppSelectVO>
   *
   * @author zhen.li
   * @date 2023/5/22 14:47
   */
  public ArrayList<ResAppSelectVO> getResAppQueryConditionSrcDomainSelect(ResAppQuery query) {
    this.handleResAppQuery(query);
    return this.baseMapper.getResAppQueryConditionSrcDomainSelect(query);
  }

  /**
   * 获取应用生命周期自动打标周期配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAppLifeCycleConfig
   *
   * @author zhen.li
   * @date 2022/11/22 15:11
   */
  @Cacheable(cacheNames = CACHE_NAME, key = "#root.method.returnType")
  public ResAppLifeCycleConfig getResAppLifeCycleConfig() {
    return systemConfigService.getConfigBean(ResAppLifeCycleConfig.class);
  }

  /**
   * 更新应用生命周期自动打标周期配置
   *
   * @param appLifeCycleConfig 应用生命周期自动打标周期配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAppLifeCycleConfig
   *
   * @author zhen.li
   * @date 2022/11/22 15:11
   */
  @CacheEvict(cacheNames = CACHE_NAME, key = "#root.method.returnType")
  public ResAppLifeCycleConfig updateResAppLifeCycleConfig(ResAppLifeCycleConfig appLifeCycleConfig) {
    ResAppLifeCycleConfig resAppLifeCycleConfig = systemConfigService.updateByConfigBean(appLifeCycleConfig);
    EventPublisher.publishEventAsync(resAppLifeCycleConfig);

    return resAppLifeCycleConfig;
  }

  /**
   * 将疑似下线应用打上疑似下线标签
   *
   * @param appLifeCycleMarkPeriod 应用生命周期打标周期
   *
   * @author zhen.li
   * @date 2022/11/22 16:55
   */
  public void markResAppAsOffline(Integer appLifeCycleMarkPeriod) {
    this.baseMapper.markResAppAsOffline(appLifeCycleMarkPeriod);
  }

  /**
   * 将复活应用打上复活标签
   *
   * @param appLifeCycleMarkPeriod 应用生命周期打标周期
   *
   * @author zhen.li
   * @date 2023/1/9 10:57
   */
  public void markResAppAsRelive(Integer appLifeCycleMarkPeriod) {
    this.baseMapper.markResAppAsRelive(appLifeCycleMarkPeriod);
  }

  /**
   * 将活跃应用打上活跃标签
   *
   * @param appLifeCycleMarkPeriod 应用生命周期打标周期
   *
   * @author zhen.li
   * @date 2022/12/20 16:02
   */
  public void markResAppAsActive(Integer appLifeCycleMarkPeriod) {
    this.baseMapper.markResAppAsActive(appLifeCycleMarkPeriod);
  }

  /**
   * 快速拉取APP资源分页。只拉取基本信息
   *
   * @param pageSize 每页大小
   * @param fromId   筛选条件：大于此ID
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApp>
   *
   * @author stream.shen
   * @date 2023/8/14 19:36
   */
  public List<ResApp> fastListResAppPage(long pageSize, long fromId) {
    QueryWrapper<ResApp> queryWrapper = new QueryWrapper<ResApp>()
        .select(ResApp.APP_ID, "array_to_string(app_ip_port,',') AS app_ip_port")
        .gt(ResApp.APP_ID, fromId)
        .orderByAsc(ResApp.APP_ID)
        .last("limit " + pageSize);
    return this.list(queryWrapper);
  }

  /**
   * 应用合并
   *
   * @param resAppMergeDTO 应用手动合并前端传输实体
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApp
   *
   * @author stream.shen
   * @date 2023/8/18 17:19
   */
  public ResApp mergeResApp(ResAppMergeDTO resAppMergeDTO) {
    this.checkParam(resAppMergeDTO);
    this.resAppMergeTaskService.saveResAppMergeTask(resAppMergeDTO);
    return new ResAppMergeBO();
  }

  /**
   * 应用合并参数校验
   *
   * @param resAppMergeDTO 应用手动合并前端传输实体
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/8/29 17:13
   */
  private void checkParam(ResAppMergeDTO resAppMergeDTO) {
    Long count = new LambdaQueryChainWrapper<>(resAppMapper)
        .eq(ResApp::getAppDomain, resAppMergeDTO.getAppDomain())
        .notIn(ResApp::getAppId, resAppMergeDTO.getToBeMergedAppIds())
        .count();

    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.APP_MERGE, "2");
    }

  }

  /**
   * 应用合并-应用合并
   *
   * @param appName     合并后的应用名称
   * @param appNameUser 合并后的应用名称
   * @param appDomain   合并后的应用域名
   * @param appIds      合并前的应用主键ID集合
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAppMergeBO 合并后的应用BO，如果为空则说明未发生合并
   *
   * @author stream.shen
   * @date 2023/8/22 16:00
   */
  @ReturningAdviceKafka(handler = LlmAuditConfHandler.class)
  public ResAppMergeBO mergeResApp(String appName, String appNameUser, String appDomain, Set<String> appIds) {
    log.info("应用合并-应用合并 开始");
    ResAppMergeBO resAppMergeBO = new ResAppMergeBO();
    resAppMergeBO.setAppId(snowflake.nextIdStr());

    if (CharSequenceUtil.isBlank(appDomain)) {
      log.info("应用合并-待合并应用域名空，忽略执行");
      return null;
    }

    if (CollectionUtil.size(appIds) <= 1) {
      log.info("应用合并-待合并应用主键数量去重后不能小于等于1，忽略执行");
      return null;
    }

    List<List<String>> toBeMergedAppIdsSplit = CollectionUtil.split(appIds, 1000);

    log.info("应用合并-从数据库分批读取待合并的应用信息 开始");
    for (List<String> list : toBeMergedAppIdsSplit) {
      resAppMergeBO.addAll(new LambdaQueryChainWrapper<>(resAppMapper).in(ResApp::getAppId, list).list());
    }
    resAppMergeBO.hookBeforeSave().setAppName(appName).setAppNameUser(appNameUser).setAppDomain(appDomain);
    log.info("应用合并-从数据库分批读取待合并的应用信息 结束，合并后的应用信息为：{}", resAppMergeBO);
    resAppMapper.insert(resAppMergeBO);

    //修改t_res_app_ip_port_relation表中ip端口同appId的关联关系
    log.info("应用合并-修改t_res_ip_port_relation表中ip端口同appId的关联关系 开始");
    for (List<String> list : toBeMergedAppIdsSplit) {
      List<ResAppIpPortRelation> resAppIpPortRelations = new LambdaQueryChainWrapper<>(resAppIpPortRelationMapper)
          .in(ResAppIpPortRelation::getAppId,list).list();
      if(CollectionUtil.isEmpty(resAppIpPortRelations)){
        continue;
      }
      this.resAppIpPortRelationMapper.deleteByIds(resAppIpPortRelations);
      for (ResAppIpPortRelation relation : resAppIpPortRelations) {
        relation.setAppIpPortRelationId(snowflake.nextIdStr());
        relation.setAppId(resAppMergeBO.getAppId());
      }
      this.resAppIpPortRelationMapper.insertBatchOnConflictDoNothing(resAppIpPortRelations);
    }
    log.info("应用合并-修改t_res_ip_port_relation表中ip端口同appId的关联关系 结束");

    // 修改t_risk_behavior_ip_port_relation表行为风险ID与appId的关联关系
    log.info("应用合并-修改t_risk_behavior_ip_port_relation表行为风险ID与appId的关联关系 开始");
    for (List<String> list : toBeMergedAppIdsSplit) {
      List<RiskBehaviorIpPortRelation> riskBehaviorIpPortRelations = new LambdaQueryChainWrapper<>(riskBehaviorIpPortRelationMapper)
          .in(RiskBehaviorIpPortRelation::getAppId, list).list();
      if(CollectionUtil.isEmpty(riskBehaviorIpPortRelations)){
        continue;
      }
      // 分批次处理，避免参数过多报错
      List<List<RiskBehaviorIpPortRelation>> splitList = CollUtil.split(riskBehaviorIpPortRelations, 10000);
      for (List<RiskBehaviorIpPortRelation> relationList : splitList) {
        this.riskBehaviorIpPortRelationMapper.deleteByIds(relationList);
        for (RiskBehaviorIpPortRelation relation : relationList) {
          relation.setRiskBehaviorIpPortRelationId(snowflake.nextIdStr());
          relation.setAppId(resAppMergeBO.getAppId());
        }
        this.riskBehaviorIpPortRelationMapper.insertBatchOnConflictDoNothing(relationList);
      }
    }
    log.info("应用合并-修改t_risk_behavior_ip_port_relation表行为风险ID与appId的关联关系 结束");

    //插入成功之后，在下一步删除旧数据之前立即发布应用合并事件，这里没有事务，这里删除之后会造成入库时找不到应用记录
    EventPublisher.publishEvent(new ResAppMergeEvent(CollectionUtil.newArrayList(appIds), resAppMergeBO.getAppId(),appDomain));

    //删除原先的应用信息
    for (List<String> list : toBeMergedAppIdsSplit) {
      resAppMapper.deleteByIds(list);
      log.info("应用合并-修改CK的log_audit_agg表中API和审计日志数据聚合 开始");
      // 应用合并之后，同步处理API审计日志聚合数据
      logAuditAggService.updateBatchAuditAggLogsByApp(resAppMergeBO.getAppId(), list);
      log.info("应用合并-修改CK的log_audit_agg表中API和审计日志数据聚合 结束");
      log.info("应用合并-处理应用资源相关的查询视图 开始");
      // 应用合并之后，处理应用资源相关的查询视图
      searchConditionService.handleSearchConditionAfterAppMerge(resAppMergeBO.getAppId(), list);
      log.info("应用合并-处理应用资源相关的查询视图 结束");
    }

    //修改例外规则应用同脆弱性、行为风险的关联关系
    log.info("应用合并-修改例外规则应用同脆弱性、行为风险的关联关系 开始");
    Set<PolicyResAppIgnoreRelation> newPolicyResAppIgnoreRelationsSet = new HashSet<>();
    Map<String, Set<String>> policyIdOldAppIsMap = new HashMap<>();
    Set<String> policyFragilityIdSet = new HashSet<>();
    Set<String> policyBehaviorIdSet = new HashSet<>();
    for (List<String> list : toBeMergedAppIdsSplit) {
      Wrapper<PolicyResAppIgnoreRelation> wrapper = new LambdaQueryChainWrapper<>(
          policyResAppIgnoreRelationService.getBaseMapper())
          .in(PolicyResAppIgnoreRelation::getAppId, list).getWrapper();
      List<PolicyResAppIgnoreRelation> policyResAppIgnoreRelations = policyResAppIgnoreRelationService.list(wrapper);
      for (PolicyResAppIgnoreRelation policyResAppIgnoreRelation : policyResAppIgnoreRelations) {
        if (!policyIdOldAppIsMap.containsKey(policyResAppIgnoreRelation.getPolicyId())) {
          policyIdOldAppIsMap.put(policyResAppIgnoreRelation.getPolicyId(), new HashSet<>());
        }
        policyIdOldAppIsMap.get(policyResAppIgnoreRelation.getPolicyId()).add(policyResAppIgnoreRelation.getAppId());

        if (PolicyClassEnum.BEHAVIOR.equals(policyResAppIgnoreRelation.getPolicyClass())) {
          policyBehaviorIdSet.add(policyResAppIgnoreRelation.getPolicyId());
        } else {
          policyFragilityIdSet.add(policyResAppIgnoreRelation.getPolicyId());
        }
        newPolicyResAppIgnoreRelationsSet.add(new PolicyResAppIgnoreRelation()
            .setPolicyClass(policyResAppIgnoreRelation.getPolicyClass())
            .setPolicyId(policyResAppIgnoreRelation.getPolicyId())
            .setAppId(resAppMergeBO.getAppId()));
      }
      policyResAppIgnoreRelationService.getBaseMapper().delete(wrapper);
    }
    policyResAppIgnoreRelationService.saveBatch(newPolicyResAppIgnoreRelationsSet, 1000);
    //修改脆弱性、行为风险策略例外规则涉及到的指定应用
    for (List<String> list : CollectionUtil.split(policyFragilityIdSet, 1000)) {
      List<PolicyFragility> policyFragilities = new LambdaQueryChainWrapper<>(policyFragilityService.getBaseMapper())
          .select(PolicyFragility::getPolicyFragilityId, PolicyFragility::getPolicyFragilityIgnoreRule)
          .in(PolicyFragility::getPolicyFragilityId, list).list().stream().peek(el -> {
            try {
              String policyFragilityIgnoreRuleStr = el.getPolicyFragilityIgnoreRule();
              List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigs = JSON.parseArray(policyFragilityIgnoreRuleStr,
                  PolicyIgnoreRuleConfig.class);
              for (PolicyIgnoreRuleConfig ruleConfig : policyIgnoreRuleConfigs) {
                if (PolicyIgnoreRuleClassEnum.APP.equals(ruleConfig.getIgnoreRuleClass())) {
                  List<String> appIgnores = ruleConfig.getIgnoreValueList();
                  appIgnores.removeAll(policyIdOldAppIsMap.get(el.getPolicyFragilityId()));
                  appIgnores.add(resAppMergeBO.getAppId());
                }
              }
              el.setPolicyFragilityIgnoreRule(JSONObject.toJSONString(policyIgnoreRuleConfigs));
            } catch (Exception e) {
              log.warn("应用合并-应用合并-修改脆弱性风险({}-{})关联例外应用异常，忽略当前修改，程序期望将 appIds-{} 替换为appId-{}，\n异常信息为：{}-{}"
                  , el.getPolicyFragilityId(), el.getPolicyFragilityName(),
                  policyIdOldAppIsMap.get(el.getPolicyFragilityId())
                  , resAppMergeBO.getAppId(), e.getMessage(), Arrays.toString(e.getStackTrace()));
            }
          }).collect(Collectors.toList());
      if (CollectionUtil.isNotEmpty(policyFragilities)) {
        policyFragilityService.updateBatchById(policyFragilities, 1000);
      }
    }

    for (List<String> list : CollectionUtil.split(policyBehaviorIdSet, 1000)) {
      List<PolicyBehavior> policyBehaviors = new LambdaQueryChainWrapper<>(policyBehaviorService.getBaseMapper())
          .select(PolicyBehavior::getPolicyBehaviorId, PolicyBehavior::getPolicyBehaviorIgnoreRule)
          .in(PolicyBehavior::getPolicyBehaviorId, list).list().stream().peek(el -> {
            try {
              String policyBehaviorIgnoreRuleStr = el.getPolicyBehaviorIgnoreRule();
              List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigs = JSON.parseArray(policyBehaviorIgnoreRuleStr,
                  PolicyIgnoreRuleConfig.class);
              for (PolicyIgnoreRuleConfig ruleConfig : policyIgnoreRuleConfigs) {
                if (PolicyIgnoreRuleClassEnum.APP.equals(ruleConfig.getIgnoreRuleClass())) {
                  List<String> appIgnores = ruleConfig.getIgnoreValueList();
                  appIgnores.removeAll(policyIdOldAppIsMap.get(el.getPolicyBehaviorId()));
                  appIgnores.add(resAppMergeBO.getAppId());
                }
              }
              el.setPolicyBehaviorIgnoreRule(JSONObject.toJSONString(policyIgnoreRuleConfigs));
            } catch (Exception e) {
              log.warn("应用合并-应用合并-修改行为风险策略({}-{})关联例外应用异常，忽略当前修改，程序期望将 appIds-{} 替换为appId-{}，\n异常信息为：{}-{}"
                  , el.getPolicyBehaviorId(), el.getPolicyBehaviorName(),
                  policyIdOldAppIsMap.get(el.getPolicyBehaviorId())
                  , resAppMergeBO.getAppId(), e.getMessage(), Arrays.toString(e.getStackTrace()));
            }
          }).collect(Collectors.toList());
      if (CollectionUtil.isNotEmpty(policyBehaviors)) {
        policyBehaviorService.updateBatchById(policyBehaviors, 1000);
      }
    }

    log.info("应用合并-修改例外规则应用同脆弱性、行为风险的关联关系 结束");

    log.info("应用合并-修改行为风险策略指定范围涉及应用 开始");
    policyIdOldAppIsMap.clear();
    policyBehaviorIdSet.clear();
    Set<PolicyBehaviorApiAppRelation> newPolicyBehaviorApiAppRelationSet = new HashSet<>();
    for (List<String> list : toBeMergedAppIdsSplit) {
      Wrapper<PolicyBehaviorApiAppRelation> wrapper = new LambdaQueryChainWrapper<>(
          policyBehaviorApiAppRelationService.getBaseMapper())
          .in(PolicyBehaviorApiAppRelation::getAppId, list).getWrapper();
      List<PolicyBehaviorApiAppRelation> policyBehaviorApiAppRelations = policyBehaviorApiAppRelationService.list(
          wrapper);
      for (PolicyBehaviorApiAppRelation relation : policyBehaviorApiAppRelations) {
        if (!policyIdOldAppIsMap.containsKey(relation.getPolicyBehaviorId())) {
          policyIdOldAppIsMap.put(relation.getPolicyBehaviorId(), new HashSet<>());
        }
        policyIdOldAppIsMap.get(relation.getPolicyBehaviorId()).add(relation.getAppId());
        policyBehaviorIdSet.add(relation.getPolicyBehaviorId());
        newPolicyBehaviorApiAppRelationSet.add(new PolicyBehaviorApiAppRelation()
            .setAppId(resAppMergeBO.getAppId())
            .setPolicyBehaviorId(relation.getPolicyBehaviorId()));
      }
      policyBehaviorApiAppRelationService.getBaseMapper().delete(wrapper);
    }

    if (CollectionUtil.isNotEmpty(newPolicyBehaviorApiAppRelationSet)) {
      policyBehaviorApiAppRelationService.saveBatch(newPolicyBehaviorApiAppRelationSet, 1000);
    }

    //修改行为风险策略中指定API范围涉到的APP
    for (List<String> list : CollectionUtil.split(policyBehaviorIdSet, 1000)) {
      List<PolicyBehavior> policyBehaviors = new LambdaQueryChainWrapper<>(policyBehaviorService.getBaseMapper())
          .select(PolicyBehavior::getPolicyBehaviorId, PolicyBehavior::getPolicyBehaviorApi)
          .in(PolicyBehavior::getPolicyBehaviorId, list).list().stream().peek(el -> {
            try {
              String policyBehaviorBodyStr = el.getPolicyBehaviorApi();
              PolicyBehaviorApiConfig config = JSON.parseObject(policyBehaviorBodyStr, PolicyBehaviorApiConfig.class);
              if (PolicyBehaviorApiDimensionClassEnum.APP.equals(config.getApiDimensionClass())) {
                config.getAppIdList().removeAll(policyIdOldAppIsMap.get(el.getPolicyBehaviorId()));
                config.getAppIdList().add(resAppMergeBO.getAppId());
              }
              el.setPolicyBehaviorApi(JSONObject.toJSONString(config));
            } catch (Exception e) {
              log.warn("应用合并-应用合并-修改行为风险策略({}-{})设置检测范围涉及应用异常，忽略当前修改，程序期望将 appIds-{} 替换为appId-{}，\n异常信息为：{}-{}"
                  , el.getPolicyBehaviorId(), el.getPolicyBehaviorName(),
                  policyIdOldAppIsMap.get(el.getPolicyBehaviorId())
                  , resAppMergeBO.getAppId(), e.getMessage(), Arrays.toString(e.getStackTrace()));
            }
          }).collect(Collectors.toList());
      if (CollectionUtil.isNotEmpty(policyBehaviors)) {
        policyBehaviorService.updateBatchById(policyBehaviors, 1000);
      }
    }
    log.info("应用合并-修改行为风险策略指定范围涉及应用 结束");

    //修改用户授权资产配置
    log.info("应用合并-修改用户授权资产配置 开始");
    Set<String> assetGroupdSet = new HashSet<>();
    for (List<String> strings : toBeMergedAppIdsSplit) {
      List<String> assetGroupIds =  new LambdaQueryChainWrapper<>(this.assetGroupResAppRelationService.getBaseMapper())
          .select(AssetGroupResAppRelation::getAssetGroupId)
          .in(AssetGroupResAppRelation::getAppId,strings)
          .list().stream().map(AssetGroupResAppRelation::getAssetGroupId).distinct().toList();
      new LambdaUpdateChainWrapper<>(this.assetGroupResAppRelationService.getBaseMapper())
          .in(AssetGroupResAppRelation::getAppId,strings)
              .remove();
      assetGroupdSet.addAll(assetGroupIds);
    }

    if(CollectionUtil.isNotEmpty(assetGroupdSet)){
      List<AssetGroupResAppRelation> resAppRelations = assetGroupdSet.stream().map(el->{
        AssetGroupResAppRelation relation = new AssetGroupResAppRelation();
        relation.setAppId(resAppMergeBO.getAppId());
        relation.setAssetGroupId(el);
        return relation;
      }).toList();
      this.assetGroupResAppRelationService.saveBatch(resAppRelations);
    }

    log.info("应用合并-修改用户授权资产配置 结束");

    log.info("应用合并-应用合并 结束");
    return resAppMergeBO;
  }

  /***
   * 应用合并-API合并
   *
   * @param resAppMergeBO  应用合并业务类
   * @param appIds 合并前的应用主键ID集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/8/22 15:58
   */
  public void mergeResApi(ResAppMergeBO resAppMergeBO, Set<String> appIds) throws TimeoutException {
    String appId = resAppMergeBO.getAppId();
    if (CharSequenceUtil.isBlank(appId)) {
      log.info("应用合并-API合并-应用合并后的主键ID为空，忽略执行");
      return;
    }

    Set<String> ipPortSet = resAppMergeBO.getAppIpPortSet();
    if(CollectionUtil.size(ipPortSet) <= 1){
      log.info("应用合并-API合并-待合并应用ip端口集合不能小于等于1，忽略执行");
      return;
    }

    if (CollectionUtil.size(appIds) <= 1) {
      log.info("应用合并-API合并-待合并应用主键数量去重后不能小于等于1，忽略执行");
      return;
    }

    resAppMergeApiMain.merge(appId, ipPortSet, CollectionUtil.newHashSet(appIds));

  }

  public void mergeResUrl(String appId, Set<String> appIds) {
    if (CharSequenceUtil.isBlank(appId)) {
      log.info("应用合并-URL合并-应用合并后的主键ID为空，忽略执行");
      return;
    }

    if (CollUtil.size(appIds) <= 1) {
      log.info("应用合并-URL合并-待合并应用主键数量去重后不能小于等于1，忽略执行");
      return;
    }

    resAppMergeUrlMain.merge(appId, appIds);

  }

  /**
   * 应用合并-账号合并
   *
   * @param appId  合并后的应用主键ID
   * @param appIds 合并前的应用主键ID集合
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/8/22 15:59
   */
  public void mergeResAccount(String appId, Set<String> appIds) {
    log.info("应用合并-账号合并 开始");

    if (CharSequenceUtil.isBlank(appId)) {
      log.info("应用合并-账号合并-应用合并后的主键ID为空，忽略执行");
      return;
    }

    if (CollectionUtil.size(appIds) <= 1) {
      log.info("应用合并-账号合并-待合并应用主键数量去重后不能小于等于1，忽略执行");
      return;
    }

    log.info("应用合并-账号合并-从数据库批量读取待合并的账号信息，并进行合并 开始");
    Long oldAccounts = 0L;

    Map<String, ResAccountMergeBO> accountValueBOMap = new HashMap<>();
    //把被合并的应用ID列表和合并到的应用ID一起查询出账号资源，可能在应用合并之后、账号合并之前，也有新入库的账号资源
    for (List<String> list : CollUtil.split(CollUtil.union(appIds, Collections.singletonList(appId)), 1000)) {
      List<ResAccount> resAccounts = new LambdaQueryChainWrapper<>(resAccountService.getBaseMapper())
          .in(ResAccount::getAppId, list)
          .list();
      oldAccounts += CollectionUtil.size(resAccounts);
      for (ResAccount resAccount : resAccounts) {
        if (accountValueBOMap.containsKey(resAccount.getAccountValue())) {
          accountValueBOMap.get(resAccount.getAccountValue()).add(resAccount);
        } else {
          accountValueBOMap.put(resAccount.getAccountValue(), new ResAccountMergeBO().add(resAccount));
        }
      }
    }
    Long newAccounts = Long.valueOf(CollectionUtil.size(accountValueBOMap));
    log.info("应用合并-账号合并-从数据库批量读取待合并的账号信息，并进行合并 结束");
    log.info("应用合并-账号合并-共从数据库中读取到{}条账号信息，合并后得到{}条账号信息", oldAccounts, newAccounts);

    Map<String, List<ResAccountMergeBO>> mergedResAccountMap = accountValueBOMap.values().stream()
        .map(ResAccountMergeBO::hookBeforeSave).collect(Collectors.groupingBy(
            resAccount -> CollectionUtil.size(resAccount.getAppIdSet()) == 1 ? "noNeedMergeResAccounts"
                : "needMergeResAccounts"));

    List<ResAccountMergeBO> noNeedMergeResAccounts = mergedResAccountMap.get("noNeedMergeResAccounts");
    log.debug("应用合并-账号合并-详细的账号合并信息-不需要合并的账号-{}", noNeedMergeResAccounts);
    if (CollectionUtil.isNotEmpty(noNeedMergeResAccounts)) {
      log.info("应用合并-账号合并-处理不需要合并的账号 开始");
      //不需要合并这些账号，直接修改关联的应用主键ID
      ResAccount updateResAccount = new ResAccount().setAppId(appId);
      List<String> noNeedMergeResAccountIds = noNeedMergeResAccounts.stream()
          .flatMap(el -> el.getAccountIdSet().stream()).distinct()
          .collect(Collectors.toList());
      for (List<String> accounts : CollectionUtil.split(noNeedMergeResAccountIds, 1000)) {
        new LambdaUpdateChainWrapper<>(resAccountService.getBaseMapper()).in(ResAccount::getAccountId, accounts)
            .update(updateResAccount);
      }
      log.info("应用合并-账号合并-处理不需要合并的账号 结束");
    }

    List<ResAccountMergeBO> needMergeResAccounts = mergedResAccountMap.get("needMergeResAccounts");
    log.debug("应用合并-账号合并-详细的账号合并信息-需要合并的账号-{}", needMergeResAccounts);
    if (CollectionUtil.isNotEmpty(needMergeResAccounts)) {
      log.info("应用合并-账号合并-处理需要合并的账号 开始");
      //需要合并账号，删除原有账号再新增新账号，修改行为风险策略例外规则中的原有账号信息
      //根据未合并前账号集合获取同行为风险策略的关联关系集合
      List<PolicyResAccountIgnoreRelation> policyResAccountIgnoreRelations = new ArrayList<>();
      //获取所有需要删除的账号主键Id
      List<String> needDeleteResAccountIds = needMergeResAccounts.stream()
          .flatMap(el -> el.getAccountIdSet().stream())
          .distinct()
          .collect(Collectors.toList());
      for (List<String> list : CollectionUtil.split(needDeleteResAccountIds, 1000)) {
        resAccountService.removeBatchByIds(list);
        log.info("应用合并-账号合并-批量删除账号{}条", CollectionUtil.size(list));
        List<PolicyResAccountIgnoreRelation> relations = new LambdaQueryChainWrapper<>(
            policyResAccountIgnoreRelationMapper).eq(PolicyResAccountIgnoreRelation::getPolicyClass,
            PolicyClassEnum.BEHAVIOR).in(PolicyResAccountIgnoreRelation::getAccountId, list).list();
        policyResAccountIgnoreRelations.addAll(relations);
        log.info("应用合并-账号合并-读取到{}条策略同账号的例外关联关系", CollectionUtil.size(relations));
      }
      log.info("应用合并-账号合并-总共读取到{}条策略同账号的例外关联关系",
          CollectionUtil.size(policyResAccountIgnoreRelations));
      log.debug("应用合并-账号合并-读取到策略同账号的例外关联关系详细信息：{}", policyResAccountIgnoreRelations);

      //合并后的账号主键ID同合并前的账号主键ID映射关系
      Map<String, String> mergedAccountIdToBeMergedAccountIdMap = new HashMap<>();
      //写入合并后的账号信息
      log.debug("应用合并-账号合并-写入合并后的账号信息到数据库 开始");

      for (List<ResAccountMergeBO> list : CollectionUtil.split(needMergeResAccounts, 1000)) {
        List<ResAccount> resAccounts = list.stream().map(el -> {
          el.setAppId(appId);
          ResAccount resAccount = new ResAccount();
          BeanUtil.copyProperties(el, resAccount);
          return resAccount;
        }).collect(Collectors.toList());
        resAccountService.saveBatch(resAccounts);
        Map<String, String> accountValueAccountIdMap = resAccounts.stream()
            .collect(Collectors.toMap(ResAccount::getAccountValue, ResAccount::getAccountId, (s1, s2) -> {
              log.warn(
                  "应用合并-账号合并-构建账号字面量同合并后写入数据库的新账号ID映射map异常，存在两个{}和{}对应同一个账号字面量，丢弃{}",
                  s1, s2, s2);
              return s1;
            }));
        for (ResAccountMergeBO resAccountMergeBO : list) {
          resAccountMergeBO.setAccountId(
              accountValueAccountIdMap.getOrDefault(resAccountMergeBO.getAccountValue(), StringPool.EMPTY));

          //发布事件，账号入库逻辑会把旧账号自动重定向到新账号
          ResAccountMergeEvent resAccountMergeEvent = new ResAccountMergeEvent(resAccountMergeBO.getAccountIdSet(),
              resAccountMergeBO.getAccountId());
          EventPublisher.publishEvent(resAccountMergeEvent);
        }
      }
      for (ResAccountMergeBO mergeV2BO : needMergeResAccounts) {
        for (String s : mergeV2BO.getAccountIdSet()) {
          mergedAccountIdToBeMergedAccountIdMap.put(s, mergeV2BO.getAccountId());
        }
      }
      log.info("应用合并-账号合并-写入合并后的账号信息到数据库 结束");
      log.debug("应用合并-账号合并-合并后的账号主键ID同合并前的账号主键ID映射关系：{}",
          mergedAccountIdToBeMergedAccountIdMap);

      //更新人员同账号的关联关系
      //查询原先的关联关系

      log.info("应用合并-账号合并-更新人员同账号的关联关系 开始");
      List<ResAccountPersonRelate> accountPersonRelates = new ArrayList<>();
      for (List<String> list : CollectionUtil.split(needDeleteResAccountIds, 1000)) {
        List<ResAccountPersonRelate> relates = new LambdaQueryChainWrapper<>(
            resAccountPersonRelateService.getBaseMapper())
            .in(ResAccountPersonRelate::getAccountId, list)
            .list();
        accountPersonRelates.addAll(relates);
      }
      if (CollectionUtil.isNotEmpty(accountPersonRelates)) {
        List<String> deleteResAccountPersonRelateIds = new ArrayList<>();
        Set<ResAccountPersonRelate> addResAccountPersonRelateSet = new HashSet<>();
        for (ResAccountPersonRelate relate : accountPersonRelates) {
          deleteResAccountPersonRelateIds.add(relate.getId());
          addResAccountPersonRelateSet.add(new ResAccountPersonRelate()
              .setAccountId(mergedAccountIdToBeMergedAccountIdMap.get(relate.getAccountId()))
              .setPersonId(relate.getPersonId()));
        }
        if (CollUtil.isNotEmpty(deleteResAccountPersonRelateIds)) {
          List<List<String>> splitIdList = CollUtil.split(deleteResAccountPersonRelateIds, 1000);
          splitIdList.forEach(resAccountPersonRelateService::removeByIds);
        }
        resAccountPersonRelateService.saveBatch(addResAccountPersonRelateSet, 1000);
      }

      log.info("应用合并-账号合并-更新人员同账号的关联关系 结束");

      //修改行为风险例外规则中设置的账号信息
      //根据关联例外账号同行为风险策略的关联关系查询需要修改的行为风险策略
      //遍历行为风险策略 根据策略id获取到对应变更的账号id映射关系 对例外规则进行修改 更新数据库。

      //未合并前账号集关联的所有行为风险策略主键集合
      Set<String> policyBehaviorIdsSet = new HashSet<>();
      //行为风险策略主键同绑定的需要删除的例外账号映射关系 key为行为风险策略主键ID value为需要被删除替换的账号主键集合
      Map<String, Set<String>> policyBehaviorIdToBeDeleteIgnoreAccountIdsMap = new HashMap<>();
      for (PolicyResAccountIgnoreRelation ignoreRelation : policyResAccountIgnoreRelations) {
        policyBehaviorIdsSet.add(ignoreRelation.getPolicyId());
        String accountId = ignoreRelation.getAccountId();
        String policyId = ignoreRelation.getPolicyId();
        if (!policyBehaviorIdToBeDeleteIgnoreAccountIdsMap.containsKey(policyId)) {
          policyBehaviorIdToBeDeleteIgnoreAccountIdsMap.put(policyId, new HashSet<>());
        }
        policyBehaviorIdToBeDeleteIgnoreAccountIdsMap.get(policyId).add(accountId);
      }

      //根据主键集合查询所有需要修改的行为风险策略集合
      for (List<String> list : CollectionUtil.split(policyBehaviorIdsSet, 1000)) {
        List<PolicyBehavior> policyBehaviors = new LambdaQueryChainWrapper<>(policyBehaviorService.getBaseMapper())
            .select(PolicyBehavior::getPolicyBehaviorId, PolicyBehavior::getPolicyBehaviorIgnoreRule)
            .in(PolicyBehavior::getPolicyBehaviorId, list).list().stream().peek(el -> {
              try {
                String policyBehaviorIgnoreRuleStr = el.getPolicyBehaviorIgnoreRule();
                List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigs = JSON.parseArray(policyBehaviorIgnoreRuleStr,
                    PolicyIgnoreRuleConfig.class);
                for (PolicyIgnoreRuleConfig ruleConfig : policyIgnoreRuleConfigs) {
                  if (PolicyIgnoreRuleClassEnum.ACCOUNT.equals(ruleConfig.getIgnoreRuleClass())) {
                    //原先需要修改的例外规则关联的账号主键集合
                    List<String> accountIgnores = ruleConfig.getIgnoreValueList();
                    //需要删除的重复部分
                    Set<String> needDeleteDistinctIgnoreAccountIds = CollectionUtil
                        .intersectionDistinct(accountIgnores, policyBehaviorIdToBeDeleteIgnoreAccountIdsMap
                            .get(el.getPolicyBehaviorId()));
                    accountIgnores.removeAll(needDeleteDistinctIgnoreAccountIds);
                    Set<String> needAddDistinctIgnoreAccountIds = needDeleteDistinctIgnoreAccountIds.stream().map(
                            mergedAccountIdToBeMergedAccountIdMap::get).filter(ObjectUtil::isNotNull)
                        .collect(Collectors.toSet());
                    accountIgnores.addAll(needAddDistinctIgnoreAccountIds);
                  }
                }
                el.setPolicyBehaviorIgnoreRule(JSONObject.toJSONString(policyIgnoreRuleConfigs));
              } catch (Exception e) {
                log.warn("应用合并-账号合并-修改行为风险策略({}-{})设置例外规则涉及账号异常，忽略当前修改\n异常信息为：{}-{}"
                    , el.getPolicyBehaviorId(), el.getPolicyBehaviorName()
                    , e.getMessage(), Arrays.toString(e.getStackTrace()));
              }
            }).collect(Collectors.toList());
        policyBehaviorService.updateBatchById(policyBehaviors, 1000);
      }
      log.info("应用合并-账号合并-处理需要合并的账号 结束");
    }

    log.info("应用合并-账号合并 结束");
  }

  /**
   * 应用合并-文件合并
   *
   * @param appId  合并后的应用主键ID
   * @param appIds 合并前的应用主键ID集合
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/8/22 15:59
   */
  public void mergeResFile(String appId, Set<String> appIds) {
    log.info("应用合并-文件合并 开始");

    if (CharSequenceUtil.isBlank(appId)) {
      log.info("应用合并-账号合并-合并后的应用主键ID为空，忽略执行");
      return;
    }

    if (CollectionUtil.size(appIds) <= 1) {
      log.info("应用合并-账号合并-待合并应用主键数量去重后不能小于等于1，忽略执行");
      return;
    }

    List<List<String>> appIdSplits = CollectionUtil.split(appIds, 1000);
    //查询当前应用集合下所有关联的去重文件主键集合
    log.info("应用合并-文件合并-查询当前应用集合下所有关联的去重文件主键集合 开始");
    Set<String> distinctResFileIdsSet = new HashSet<>();
    for (List<String> list : appIdSplits) {
      distinctResFileIdsSet.addAll(
          new LambdaQueryChainWrapper<>(resAppFileRelateService.getBaseMapper())
              .select(ResAppFileRelate::getFileResId)
              .in(ResAppFileRelate::getAppId, list).list().stream()
              .map(ResAppFileRelate::getFileResId)
              .collect(Collectors.toList()));
    }
    log.info("应用合并-文件合并-查询当前应用集合下所有关联的去重文件主键集合 结束");

    //删除原先应用集合下所有关联的关联关系
    log.info("应用合并-文件合并-删除原先应用集合下所有关联的关联关系 开始");
    for (List<String> list : appIdSplits) {
      Wrapper<ResAppFileRelate> wrapper = new LambdaUpdateChainWrapper<>(resAppFileRelateService.getBaseMapper())
          .in(ResAppFileRelate::getAppId, list).getWrapper();
      resAppFileRelateService.getBaseMapper().delete(wrapper);
    }
    log.info("应用合并-文件合并-删除原先应用集合下所有关联的关联关系 结束");

    //新增合并后的应用同文件资源的关联关系
    log.info("应用合并-文件合并-新增合并后的应用同文件资源的关联关系 开始");
    List<ResAppFileRelate> resAppFileRelates = distinctResFileIdsSet.stream()
        .map(el -> new ResAppFileRelate().setId(snowflake.nextIdStr()).setFileResId(el).setAppId(appId))
        .collect(Collectors.toList());
    for (List<ResAppFileRelate> appFileRelates : CollectionUtil.split(resAppFileRelates, 300)) {
      resAppFileRelateService.getBaseMapper().insertOrUpdate(appFileRelates);
    }
    log.info("应用合并-文件合并-新增合并后的应用同文件资源的关联关系 结束");

    log.info("应用合并-文件合并 结束");
  }

  public String autoMergeResAppTest() {
    try {
      List<IAppAutoMergePolicy> policies = new ArrayList<>();
      ResAppService appService = SpringUtil.getBean("resAppService", ResAppService.class);
      ResApiService apiService = SpringUtil.getBean("resApiService", ResApiService.class);
      ResAppMergeExecutionStatusLocker statusLocker = SpringUtil.getBean("resAppMergeExecutionStatusLocker",
          ResAppMergeExecutionStatusLocker.class);
      IAppAutoMergePolicy policy = new AppAutoMergePolicySameDomainName(appService, apiService, resAppMergeUrlMain);
      policies.add(policy);
      new AppAutoMergeJob(policies, statusLocker).exec();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    return "";
  }

  /**
   * 根据ip端口查询应用
   *
   * @param dip   dip
   * @param dPort dPort
   *
   * @return ResApp
   */
  public ResApp findNameByIpPort(String dip, Integer dPort) {
    return resAppMapper.findNameByIpPort(dip + StringPool.UNDERSCORE + dPort);
  }

  /**
   * 获取应用名称自动提取配置
   *
   * @param isDefault 是否查询默认配置 0-否 1-是
   *
   * @return com.dbappsecurity.aas.module.dispatch.entity.AppNameFindConfigVO
   *
   * @author stream.shen
   * @date 2024/2/26 20:03
   */
  public AppNameFindConfigVO appNameFindConfig(Integer isDefault) {
    SystemConfig config = systemConfigService.getConfig("appNameFind", "config");
    try {
      if (1 == isDefault) {
        return JSONObject.parseObject(config.getSystemConfigDefaultValue(), AppNameFindConfigVO.class);
      } else {
        return JSONObject.parseObject(config.getSystemConfigValue(), AppNameFindConfigVO.class);
      }
    } catch (Exception e) {
      log.error("获取应用名称自动提取配置异常", e);
      return null;
    }
  }

  /**
   * 修改应用名称自动提取配置
   *
   * @param appNameFindConfigVO 应用名称自动提取配置实体类
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dispatch.entity.AppNameFindConfigVO>
   *
   * @author stream.shen
   * @date 2024/2/26 20:03
   */
  public AppNameFindConfigVO updateAppNameFindConfig(AppNameFindConfigVO appNameFindConfigVO) {
    systemConfigService.updateConfig("appNameFind", "config", JSONObject.toJSONString(appNameFindConfigVO));
    return appNameFindConfigVO;
  }

  /**
   * 列举最近更新过的应用ID
   *
   * @param thresholdTime 最近更新的截止时间
   *
   * @return java.util.List<java.lang.String> 从截止时间到现在更新过的应用ID
   *
   * @author spike.wang
   * @date 2024/3/13 11:52
   */
  public List<String> listRecentUpdatedAppId(LocalDateTime thresholdTime) {
    return this.baseMapper.findRecentUpdateResAppIdList(thresholdTime);
  }

  /**
   * 流式拉取最近更新过的应用的IP端口信息
   *
   * @param count          拉取最近多少条
   * @param ipPortConsumer 结果消费者
   *
   * @author spike.wang
   * @date 2024/3/15 14:15
   */
  @Transactional // PG的流式查询要求setAutoCommit(false)
  public void listAppIpPortStreamingByCount(int count, Consumer<ResAppIpPortRelation> ipPortConsumer) {
    this.baseMapper.listAppIpPortStreamingByCount(count,
        resultContext -> ipPortConsumer.accept(resultContext.getResultObject()));
  }


  /**
   * 入库应用资源和IP端口关联信息
   *
   * @param resApp  组装好的应用资源
   * @param appIp   应用IP
   * @param appPort 应用端口
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApp 保存之后的应用资源自身
   *
   * @author spike.wang
   * @date 2024/3/19 0:10
   */
  @Transactional(rollbackFor = Exception.class)
  public ResApp saveResAppAndIpPortRelation(ResApp resApp, String appIp, Integer appPort) {
    this.save(resApp);
    ResAppIpPortRelation appIpPortRelation = new ResAppIpPortRelation()
        .setAppId(resApp.getAppId())
        .setAppIp(appIp)
        .setAppPort(appPort);
    this.resAppIpPortRelationMapper.insert(appIpPortRelation);

    return resApp;
  }

  /**
   * 入库应用资源、应用资源和IP端口关联信息，忽略冲突
   *
   * @param resApps 应用资源信息集合
   * @param resAppIpPortRelations 应用资源和IP端口关联信息集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/7/7 16:05
  */
  @Transactional(rollbackFor = Exception.class)
  public void insertOnConflictDoNothing(List<ResApp> resApps, List<ResAppIpPortRelation> resAppIpPortRelations){
    if (CollectionUtil.isNotEmpty(resApps)) {
      List<String> toBeInsertAppIds = resApps.stream().map(ResApp::getAppId).toList();
      List<String> existsAppIds = new LambdaQueryChainWrapper<>(this.resAppMapper)
          .select(ResApp::getAppId)
          .in(ResApp::getAppId,toBeInsertAppIds)
          .list().stream().map(ResApp::getAppId).toList();

      if(CollectionUtil.isEmpty(existsAppIds)){
        this.baseMapper.insert(resApps);
      }else {
        List<ResApp> filterToBeInsertAppIds = resApps.stream().filter(el->{
          boolean isFilter = !CollectionUtil.contains(existsAppIds,el.getAppId());
          if(!isFilter){
            //已经存在在数据库中，需要被过滤掉
            log.info("应用入库-发现应用{}已经存在数据库中，可能是后端isNewApp字段上报异常，忽略该数据新增",JSONObject.toJSONString(el));
          }
          return isFilter;
        }).toList();
        if(CollectionUtil.isNotEmpty(filterToBeInsertAppIds)){
          this.baseMapper.insert(filterToBeInsertAppIds);
        }
      }
    }

    if (CollectionUtil.isNotEmpty(resAppIpPortRelations)) {
      this.resAppIpPortRelationMapper.insertBatchOnConflictDoNothing(resAppIpPortRelations);
    }
  }

  /**
   * 更新LLM审计配置
   *
   * @param llmAuditUpdateDTO LLM审计配置更新参数
   * @return com.dbappsecurity.aas.module.resources.entity.LlmAuditConfigResponseVO
   * @author system
   * @date 2024/12/21 00:00:00
   */
  @Transactional(rollbackFor = Exception.class)
  public LlmAuditConfigResponseVO updateLlmAuditConfig(LlmAuditUpdateDTO llmAuditUpdateDTO) {
    // 更新LLM审计配置
    ResApp updateApp = new ResApp()
        .setLlmAuditEnable(llmAuditUpdateDTO.getLlmAuditEnable())
        .setLlmType(YesNoEnum.YES.equals(llmAuditUpdateDTO.getLlmAuditEnable())?llmAuditUpdateDTO.getLlmType(): LlmTypeEnum.NONE);
    
    new LambdaUpdateChainWrapper<>(this.resAppMapper)
        .eq(ResApp::getAppId, llmAuditUpdateDTO.getAppId())
        .update(updateApp);
    
    // 返回更新后的配置
    return new LlmAuditConfigResponseVO()
        .setAppId(llmAuditUpdateDTO.getAppId())
        .setLlmAuditEnable(llmAuditUpdateDTO.getLlmAuditEnable())
        .setLlmType(llmAuditUpdateDTO.getLlmType());
  }

  /**
   * 初始化大模型流量审计许可授权状态，用于后续任务判断是否有变化。 在启动时执行一次用于捕捉初始状态。 在分布式配置同步时执行一次是因为分布式配置同步时一定触发大模型审计配置更新，后台在拉取配置时Java会直接判断许可。
   * 所以如果是因为配置同步导致的大模型流量审计许可授权变化，不应该再次发通知。
   *
   * @author spike.wang
   * @date 2025/9/4 17:59
   */
  @EventListener({ApplicationStartedEvent.class, ConfigImportEvent.class})
  public void initLicenseLlmAuditAvailableFlag() {
    this.lastLicenseLlmAuditAvailable = this.licenseGetService.getIncludeDistributed()
        .getLicenseLlmAuditAvailable();
  }

  /**
   * 检查大模型流量审计许可授权是否有变化，如果有变化则发Kafka消息通知后台。检测时机：每天凌晨、许可导入
   *
   * @author spike.wang
   * @date 2025/9/4 18:00
   */
  @Scheduled(cron = "0 0 0 * * *")
  @EventListener(LicenseImportEvent.class)
  public void checkLlmAuditLicense() {
    Boolean licenseLlmAuditAvailable = this.licenseGetService.getIncludeDistributed().getLicenseLlmAuditAvailable();
    if (Objects.equals(this.lastLicenseLlmAuditAvailable, licenseLlmAuditAvailable)) {
      log.info("大模型流量审计许可授权状态{}未发生改变", licenseLlmAuditAvailable);
      return;
    }

    try {
      this.kafkaSender.sendMessage(LlmAuditConfHandler.LLM_AUDIT_CONF_TOPIC, "{}");
      this.lastLicenseLlmAuditAvailable = licenseLlmAuditAvailable;
      log.info("大模型流量审计许可授权状态发生变化，今天最新状态为{}，已发送Kafka变更通知", licenseLlmAuditAvailable);
    } catch (Exception e) {
      log.warn("大模型流量审计许可授权状态发生变化，今天最新状态为{}，但Kafka变更通知发送失败", licenseLlmAuditAvailable,
          e);
    }
  }


  /**
   * 下载批量导入应用名称模板
   *
   * @return com.alibaba.fastjson.JSONObject
   *
   * @author zhen.li
   * @date 2025/8/27 9:38
  */
  public JSONObject downloadBatchImportAppNameTemplate() {
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateImportResAppNameTemplateName();
      exportResultPath =
          appConfig.getExcelExportDir() + "应用名称导入模板.xlsx";
      //输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于应用名称导入模板的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于应用名称导入模板的Excel模板文件，请联系管理员配置");
      }
      FileUtil.copy(exportTemplatePath, exportResultPath, true);
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.error("下载批量导入应用名称模板失败", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", "下载批量导入应用名称模板失败");
    }
  }

  /**
   * 批量导入应用名称
   *
   * @param fileUploadDTO	文件传输类
   * @return com.dbappsecurity.aas.module.resources.entity.AppNameImportResultVO
   *
   * @author zhen.li
   * @date 2025/8/26 19:25
  */
  @Transactional(rollbackFor = Exception.class)
  public AppNameImportResultVO batchImportAppName(FileUploadDTO fileUploadDTO) {
    AppNameImportResultVO appNameImportResultVO = new AppNameImportResultVO();
    AppNameImportResultBO appNameImportResultBO = AppNameImportResultBO.init();
    String uploadFilePath = fileUploadDTO.getUploadFilePath();
    File appNameFile = new File(uploadFilePath);
    try {
      // 判断文件格式是否为excel
      if (!appNameFile.getName().endsWith(".xlsx") && !appNameFile.getName().endsWith(".xls")) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.APP_NAME_IMPORT_EXCEPTION, "文件格式错误，请上传xlsx或者xls格式的文件");
      }

      // 使用 EasyExcel 读取数据
      List<AppNameImportItemDTO> excelDataList = EasyExcel.read(appNameFile)
          .head(AppNameImportItemDTO.class)
          .sheet()
          .doReadSync();
      if (CollectionUtil.isEmpty(excelDataList)) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.APP_NAME_IMPORT_EXCEPTION, "文件内容为空，请重新导入文件");
      }
      // 批量导入应用名称
      appNameImportResultBO = this.batchImportAppName(excelDataList);
      // 如果导入总数大于0，则表示有导入数据，需要把导入结果写入excel
      if (appNameImportResultBO.getTotalCount() > 0) {
        // 写入excel
        String result2ExcelPath = this.doWriteAppNameImportResult2Excel(appNameImportResultBO.getImportResultDetails());
        appNameImportResultVO.setDownloadFilePath(result2ExcelPath);
      }
    } catch (Exception e) {
      log.error("批量导入应用名称异常", e);
    } finally {
      // 删除临时文件
      FileUtil.del(uploadFilePath);
    }

    appNameImportResultVO.setSuccessCount(appNameImportResultBO.getSuccessCount())
            .setFailureCount(appNameImportResultBO.getFailureCount())
            .setTotalCount(appNameImportResultBO.getTotalCount());
    log.info("批量导入应用名称结束，导入结果：{}", appNameImportResultBO.getResultDescription());
    return appNameImportResultVO;
  }

  /**
   * 批量导入应用名称
   *
   * @param appNameImportItemList 导入参数
   * @return AppNameImportResultDTO 导入结果
   * @author stream.shen
   * @date 2025/1/15 10:00
   */
  public AppNameImportResultBO batchImportAppName(List<AppNameImportItemDTO> appNameImportItemList) {
    log.info("批量导入应用名称开始，导入数据条数：{}", appNameImportItemList.size());

    // 初始化导出结果
    AppNameImportResultBO result = AppNameImportResultBO.init();
    // 参数校验
    if (CollectionUtil.isEmpty(appNameImportItemList)) {
      return result;
    }
    // 导入结果
    List<AppNameImportResultDetailBO> importResultDetails = Collections.synchronizedList(new LinkedList<>());
    // 更新成功数量
    AtomicInteger successCount = new AtomicInteger(0);
    // 更新失败数量
    AtomicInteger failCount = new AtomicInteger(0);
    List<CompletableFuture<Void>> completableFutureList = new ArrayList<>();
    // 更新的应用ID集合
    List<Long> needUpdatedAppIdList = Collections.synchronizedList(new LinkedList<>());
    // 使用多线程处理
    for (AppNameImportItemDTO appNameItem : appNameImportItemList) {
      CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
        try {
          // 使用事务确保原子性操作
          AppNameImportResultDetailBO resultDetailBO = processAppNameItemWithLock(appNameItem, needUpdatedAppIdList);
          
          if (CharSequenceUtil.isNotBlank(resultDetailBO.getFailureReason()) && !"成功".equals(resultDetailBO.getFailureReason())) {
            importResultDetails.add(resultDetailBO);
            failCount.incrementAndGet();
          } else {
            importResultDetails.add(resultDetailBO);
            successCount.incrementAndGet();
            log.info("应用名称更新成功，原始应用名称：{}，新应用名称：{}", appNameItem.getOriginalAppName(), appNameItem.getNewAppName());
          }
        } catch (Exception e) {
          log.error("处理应用名称更新异常：{}", appNameItem.getOriginalAppName(), e);
          AppNameImportResultDetailBO errorResult = new AppNameImportResultDetailBO();
          errorResult.setOriginalAppName(appNameItem.getOriginalAppName())
              .setNewAppName(appNameItem.getNewAppName())
              .setFailureReason("失败，系统异常：" + e.getMessage());
          importResultDetails.add(errorResult);
          failCount.incrementAndGet();
        }
      });
      completableFutureList.add(future);
    }
    // 等待所有线程完成
    CompletableFuture.allOf(completableFutureList.toArray(new CompletableFuture[0])).join();

    // 如果需要更新的应用ID集合不为空，则下发应用更新事件通知
    if (CollUtil.isNotEmpty(needUpdatedAppIdList)) {
      EventPublisher.publishEventAsync(new ResAppUpdateEvent(needUpdatedAppIdList));
    }

    // 返回结果
    result.setSuccessCount(successCount.get())
        .setFailureCount(failCount.get())
        .setTotalCount(successCount.get() + failCount.get())
        .setImportResultDetails(importResultDetails);
    return result;
  }

  /**
   * 使用数据库锁处理单个应用名称更新项
   */
  @Transactional(rollbackFor = Exception.class)
  public AppNameImportResultDetailBO processAppNameItemWithLock(AppNameImportItemDTO appNameItem,
      List<Long> needUpdatedAppIdList) {
    AppNameImportResultDetailBO resultDetailBO = new AppNameImportResultDetailBO();
    resultDetailBO.setOriginalAppName(appNameItem.getOriginalAppName())
        .setNewAppName(appNameItem.getNewAppName());
    
    // 基础校验
    if (CharSequenceUtil.isBlank(appNameItem.getOriginalAppName())) {
      resultDetailBO.setFailureReason("失败，原始应用名称不能为空");
      return resultDetailBO;
    }
    if (CharSequenceUtil.isBlank(appNameItem.getNewAppName())) {
      resultDetailBO.setFailureReason("失败，新应用名称不能为空");
      return resultDetailBO;
    }
    
    String appNamePattern = "^[\\u4e00-\\u9fa5a-zA-Z0-9_.-]{1,64}$";
    if (!Pattern.matches(appNamePattern, appNameItem.getNewAppName())) {
      resultDetailBO.setFailureReason("失败，新应用名称不符合正则表达式规则");
      return resultDetailBO;
    }
    
    // 使用SELECT FOR UPDATE锁定记录，确保原子性
    List<Long> appIdList = this.baseMapper.selectAppIdListByAppNameViewForUpdate(appNameItem.getOriginalAppName());
    
    if (CollUtil.isEmpty(appIdList)) {
      resultDetailBO.setFailureReason("失败，原始应用名称不存在");
      return resultDetailBO;
    }
    
    // 执行更新操作
    int updateCount = this.baseMapper.batchUpdateAppName(appNameItem.getOriginalAppName(), appNameItem.getNewAppName());
    
    if (updateCount > 0) {
      needUpdatedAppIdList.addAll(appIdList);
      resultDetailBO.setFailureReason("成功");
    } else {
      resultDetailBO.setFailureReason("失败，原始应用名称已被更新");
    }
    
    return resultDetailBO;
  }

  /**
   * 将应用名称导入结果写入Excel
   *
   * @param resultDetails	应用名称导入结果详情
   * @return java.lang.String
   * @author zhen.li
   * @date 2025/8/26 19:23
  */
  private String doWriteAppNameImportResult2Excel(List<AppNameImportResultDetailBO> resultDetails) {
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateResAppNameImportResultName();
      exportResultPath =
          appConfig.getExcelExportDir() + "应用名称导入结果" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS") + ".xlsx";
      //输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出应用名称导入结果的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出应用名称导入结果的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      EasyExcel.write(exportResultPath).withTemplate(exportTemplatePath).sheet(0, "应用名称导入结果")
          .doFill(resultDetails);
      return exportResultPath;
    } catch (Exception e) {
      log.warn("导出应用名称导入结果Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

}
