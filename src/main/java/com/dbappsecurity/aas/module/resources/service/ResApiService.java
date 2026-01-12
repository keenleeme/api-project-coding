package com.dbappsecurity.aas.module.resources.service;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrFormatter;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.context.RequestContext;
import com.dbappsecurity.aas.common.context.UserInfo;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.LogKafkaConsumerStartCommand;
import com.dbappsecurity.aas.event.LogKafkaConsumerStopCommand;
import com.dbappsecurity.aas.event.ResApiMergeCkSyncEvent;
import com.dbappsecurity.aas.event.ResApiMergeEvent;
import com.dbappsecurity.aas.event.ResApiToUrlEvent;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.aidsc.sync.AidscResMergeEvent;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditMapper;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditAggService;
import com.dbappsecurity.aas.module.datatag.mapper.DataTagMapper;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.hengnao.entity.AiIntelligenceDataTagAnalysis;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.task.ResApiAiIdentifyHengnaoJob;
import com.dbappsecurity.aas.module.hengnao.task.ResApiAiInterpretationHengnaoJob;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivision;
import com.dbappsecurity.aas.module.policy.apiDivision.mapper.PolicyArtificialDivisionMapper;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.res.api.entity.ResApiParamTask;
import com.dbappsecurity.aas.module.res.api.service.ResApiParamTaskService;
import com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiAiInterpretationBO;
import com.dbappsecurity.aas.module.resources.entity.ResApiAiInterpretationMergeBo;
import com.dbappsecurity.aas.module.resources.entity.ResApiBO;
import com.dbappsecurity.aas.module.resources.entity.ResApiContentTypeSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiDestDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApiOriginData;
import com.dbappsecurity.aas.module.resources.entity.ResApiPolicyFragilityVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiQuery;
import com.dbappsecurity.aas.module.resources.entity.ResApiRiskFragilityProfileDistributionVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiRiskFragilityProfileDistributionVO.ResApiRiskFragilityProfileDistribution;
import com.dbappsecurity.aas.module.resources.entity.ResApiSrcDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiVO;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.entity.chart.ResApiChart;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.entity.json.ApiPathSegmentsTypeHandler;
import com.dbappsecurity.aas.module.resources.handler.AccountPickHandler;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResUrlMapper;
import com.dbappsecurity.aas.module.resources.task.ApiAutoMergeJob;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorResApiRelationService;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.service.PolicyResApiIgnoreRelationService;
import com.dbappsecurity.aas.module.search.condition.service.SearchConditionService;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import com.dbappsecurity.aas.module.system.filterRule.service.AsyncResourceFilterService;
import com.dbappsecurity.aas.utils.TransactionCallbackUtil;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * API资源 服务类
 *
 * @author stream.shen
 * @createTime 2022/06/29 21:04:00
 */
@Slf4j
@Service
public class ResApiService extends ServiceImpl<ResApiMapper, ResApi> {

  private final ApiPathSegmentsTypeHandler apiPathSegmentsTypeHandler;

  private final AppConfig appConfig;

  private final AccountPickService accountPickService;

  private final SystemConfigService systemConfigService;

  private final DictIpService dictIpService;

  private final LogAuditMapper logAuditMapper;

  private final PolicyResApiIgnoreRelationService policyResApiIgnoreRelationService;

  private final ResAppMapper resAppMapper;

  private final DataTagMapper dataTagMapper;

  private final ResApiDataTagHitLogService resApiDataTagHitLogService;

  private final KafkaSender kafkaSender;

  private final LogAuditAggService logAuditAggService;

  private final ResUrlMapper resUrlMapper;

  private final PolicyArtificialDivisionMapper policyArtificialDivisionMapper;

  private final AsyncResourceFilterService resourceFilterService;

  private final SearchConditionService searchConditionService;

  private final RiskBehaviorResApiRelationService riskBehaviorResApiRelationService;

  private final ResApiAiInterpretationHengnaoJob resApiAiInterpretationHengnaoJob;

  private final ResApiAiIdentifyHengnaoJob resApiAiIdentifyHengnaoJob;

  private final ResApiParamTaskService resApiParamTaskService;

  public ResApiService(ApiPathSegmentsTypeHandler apiPathSegmentsTypeHandler, AppConfig appConfig, AccountPickService accountPickService,
      SystemConfigService systemConfigService, DictIpService dictIpService,
      LogAuditMapper logAuditMapper, PolicyResApiIgnoreRelationService policyResApiIgnoreRelationService, ResAppMapper resAppMapper,
      DataTagMapper dataTagMapper, ResApiDataTagHitLogService resApiDataTagHitLogService,
      KafkaSender kafkaSender, LogAuditAggService logAuditAggService,
      ResUrlMapper resUrlMapper, PolicyArtificialDivisionMapper policyArtificialDivisionMapper,
      AsyncResourceFilterService resourceFilterService, SearchConditionService searchConditionService,
      RiskBehaviorResApiRelationService riskBehaviorResApiRelationService,
      @Lazy ResApiAiInterpretationHengnaoJob resApiAiInterpretationHengnaoJob,
      @Lazy ResApiAiIdentifyHengnaoJob resApiAiIdentifyHengnaoJob, ResApiParamTaskService resApiParamTaskService) {
    this.apiPathSegmentsTypeHandler = apiPathSegmentsTypeHandler;
    this.appConfig = appConfig;
    this.accountPickService = accountPickService;
    this.systemConfigService = systemConfigService;
    this.dictIpService = dictIpService;
    this.logAuditMapper = logAuditMapper;
    this.policyResApiIgnoreRelationService = policyResApiIgnoreRelationService;
    this.resAppMapper = resAppMapper;
    this.dataTagMapper = dataTagMapper;
    this.resApiDataTagHitLogService = resApiDataTagHitLogService;
    this.kafkaSender = kafkaSender;
    this.logAuditAggService = logAuditAggService;
    this.resUrlMapper = resUrlMapper;
    this.policyArtificialDivisionMapper = policyArtificialDivisionMapper;
    this.resourceFilterService = resourceFilterService;
    this.searchConditionService = searchConditionService;
    this.riskBehaviorResApiRelationService = riskBehaviorResApiRelationService;
    this.resApiAiInterpretationHengnaoJob = resApiAiInterpretationHengnaoJob;
    this.resApiAiIdentifyHengnaoJob = resApiAiIdentifyHengnaoJob;
    this.resApiParamTaskService = resApiParamTaskService;
  }

  /**
   * 查询API资源列表
   *
   * @param query API资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   *
   * @author stream.shen
   * @date 2022/06/29 21:04:00
   */
  public Pages<ResApiVO> getResApiPages(ResApiQuery query) {
    //关键API需要置顶，并且同时要支持字段排序，对page进行特殊处理
    Page<ResApiVO> page = this.baseMapper.findResApiPage(query.getPages().toMpPage(ResApi.class), query);
    if (!query.getSubstepQuery() || query.getRelatedQuery()) {
      fillResApiVo(page.getRecords());
    }
    if (query.getSubstepQuery() || query.getRelatedQuery()) {
      fillResApiVoWithApp(page.getRecords());
    }
    return Pages.fromMpPage(page);
  }

  /**
   * API资源脆弱性风险数量TOP10
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   *
   * @author stream.shen
   * @date 2024/7/10 14:32
   */
  public ArrayList<ResApiVO> getRiskFragilityCountTop10() {
    return this.baseMapper.getRiskFragilityCountTop10();
  }

  /**
   * 填充关联字段
   *
   * @param records page
   */
  private void fillResApiVo(List<ResApiVO> records) {
    int size = records.size();
    if (size > 0) {
      ExecutorService executor = ThreadUtil.newFixedExecutor(size, "resApi-thread-pool-", false);
      CountDownLatch countDownLatch = new CountDownLatch(size);
      try {
        records.forEach(resApiVO -> executor.execute(() -> {
          try {
            String apiDestDomain = dictIpService.convertIpDictIdToName(resApiVO.getApiDestDomain());
            String apiSrcDomain = dictIpService.convertIpDictIdToName(resApiVO.getApiSrcDomain());
            if (StrUtil.isBlank(apiDestDomain)) {
              resApiVO.setApiDestDomain("互联网");
              resApiVO.setApiDestDomainId("-1");
            } else {
              resApiVO.setApiDestDomain(apiDestDomain);
            }
            if (StrUtil.isBlank(apiSrcDomain)) {
              resApiVO.setApiSrcDomain("互联网");
              resApiVO.setApiSrcDomainId("-1");
            } else {
              resApiVO.setApiSrcDomain(apiSrcDomain);
            }
          } catch (Exception e) {
            log.warn("查询API关联资产数量异常: ", e);
            resApiVO.setResFileCount(0L).setResAccountCount(0L);
          } finally {
            countDownLatch.countDown();
          }
        }));
        countDownLatch.await();
      } catch (InterruptedException e) {
        log.warn("异步执行查询API关联资产数量异常：", e);
      } finally {
        executor.shutdown();
      }
    }
  }

  private void fillResApiVoWithApp(List<ResApiVO> records) {
    if (CollectionUtil.isEmpty(records)) {
      return;
    }
    List<String> appIds = records.parallelStream().map(ResApiVO::getAppId).distinct().collect(Collectors.toList());
    if (CollectionUtil.isEmpty(appIds)) {
      return;
    }
    Map<String, ResApp> resAppMap = new HashMap<>();
    CollectionUtil.split(appIds, 2000).parallelStream().forEach(el -> {
      Map<String, ResApp> map = new QueryChainWrapper<>(this.resAppMapper)
          .select("app_name_view AS app_name",
              "app_domain",
              "array_to_string(app_ip_port,',') AS app_ip_port",
              "proto_app",
              "app_status",
              "app_id"
          )
          .in(ResApp.APP_ID, el)
          .list().parallelStream().collect(Collectors.toMap(ResApp::getAppId, o -> o, (o1, o2) -> o1));
      resAppMap.putAll(map);
    });
    if (MapUtil.isNotEmpty(resAppMap)) {
      records.parallelStream().forEach(record -> {
        ResApp resApp = resAppMap.get(record.getAppId());
        if (resApp != null) {
          record.setAppName(resApp.getAppName());
          record.setAppIpPort(resApp.getAppIpPort());
          record.setProtoApp(resApp.getProtoApp());
          record.setAppStatus(resApp.getAppStatus());
          record.setAppDomain(resApp.getAppDomain());
        }
      });
    }
  }

  /**
   * 查询API资源关联脆弱性风险策略信息
   *
   * @param resApi API资源查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiPolicyFragilityVO>
   *
   * @author stream.shen
   * @date 2024/7/2 9:32
   */
  public ArrayList<ResApiPolicyFragilityVO> getResApiPolicyFragilityGroup(ResApiQuery resApi) {
    List<RiskFragility> resApiPolicyFragilityList = this.getBaseMapper().getResApiPolicyFragility(resApi);
    if (CollectionUtil.isNotEmpty(resApiPolicyFragilityList)) {
      Map<String, ResApiPolicyFragilityVO> resApiPolicyFragilityVOMap = new HashMap<>();
      for (RiskFragility riskFragility : resApiPolicyFragilityList) {
        resApiPolicyFragilityVOMap.compute(riskFragility.getApiId(), (s, resApiPolicyFragilityVO) -> {
          ResApiPolicyFragilityVO newResApiPolicyFragilityVO;
          if (ObjectUtil.isNull(resApiPolicyFragilityVO)) {
            newResApiPolicyFragilityVO = new ResApiPolicyFragilityVO();
            newResApiPolicyFragilityVO.setApiId(riskFragility.getApiId());
            newResApiPolicyFragilityVO.setLowLevelPolicyFragilityList(new ArrayList<>());
            newResApiPolicyFragilityVO.setMiddleLevelPolicyFragilityList(new ArrayList<>());
            newResApiPolicyFragilityVO.setHighLevelPolicyFragilityList(new ArrayList<>());
            newResApiPolicyFragilityVO.setApiId(riskFragility.getApiId());
          } else {
            newResApiPolicyFragilityVO = resApiPolicyFragilityVO;
          }
          PolicyFragility policyFragility = new PolicyFragility()
              .setPolicyFragilityName(riskFragility.getPolicyFragilityName())
              .setPolicyFragilityId(riskFragility.getPolicyFragilityId());
          switch (riskFragility.getPolicyFragilityLevel()) {
            case LOW:
              newResApiPolicyFragilityVO.getLowLevelPolicyFragilityList()
                  .add(policyFragility.setPolicyFragilityLevel(1));
              break;
            case MIDDLE:
              newResApiPolicyFragilityVO.getMiddleLevelPolicyFragilityList()
                  .add(policyFragility.setPolicyFragilityLevel(2));
              break;
            case HIGH:
              newResApiPolicyFragilityVO.getHighLevelPolicyFragilityList()
                  .add(policyFragility.setPolicyFragilityLevel(3));
              break;
          }
          return newResApiPolicyFragilityVO;
        });
      }
      return CollectionUtil.newArrayList(resApiPolicyFragilityVOMap.values());
    } else {
      return CollectionUtil.newArrayList();
    }
  }

  /**
   * 查询API资源列表(用于下拉框选择API资源)
   *
   * @param resApi API资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   *
   * @author stream.shen
   * @date 2023/5/8 14:32
   */
  public Pages<ResApiVO> getResApiSimplePages(ResApiQuery resApi) {
    Page<ResApiVO> page = this.baseMapper.findResApiSimplePage(resApi.getPages().toMpPage(ResApi.class), resApi);
    return Pages.fromMpPage(page);
  }

  /**
   * 应用画像查询API资源列表
   *
   * @param resApiQuery API资源查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   *
   * @author stream.shen
   * @date 2022/12/6 16:02
   */
  public ArrayList<ResApiVO> getResApiTree(ResApiQuery resApiQuery) {
    return this.baseMapper.findResApiTree(resApiQuery);
  }

  /**
   * 获取单个API资源
   *
   * @param resApiId API资源ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApiVO
   *
   * @author stream.shen
   * @date 2022/06/29 21:04:00
   */
  public ResApiVO getResApi(Long resApiId) {
    ResApiVO resApiVO = new ResApiVO();
    ResApi resApi = this.getById(resApiId);
    if (ObjectUtil.isNotNull(resApi)) {
      BeanUtils.copyProperties(resApi, resApiVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    ResApp resApp = resAppMapper.selectById(resApiVO.getAppId());
    if (ObjectUtil.isNotNull(resApp)) {
      resApiVO.setAppIpPort(resApp.getAppIpPortCommandStr());
      if (CharSequenceUtil.isNotBlank(resApp.getAppNameUser())) {
        resApiVO.setAppName(resApp.getAppNameUser());
      } else {
        resApiVO.setAppName(resApp.getAppName());
      }
      resApiVO.setAppStatus(resApp.getAppStatus());
    }
    return resApiVO;
  }

  /**
   * 修改API资源
   * <br>注意：目前该接口仅支持单个API资源修改
   *
   * @param resApiBO API应用资源业务bean对象
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApiVO
   *
   * @author stream.shen
   * @date 2022/8/20 13:14
   */
  @Transactional(rollbackFor = Exception.class)
  public ResApiVO updateResApi(ResApiBO resApiBO) {
    Wrapper<ResApi> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper)
        .in(CollectionUtil.isNotEmpty(resApiBO.getAuthAppIdList()), ResApi::getAppId, resApiBO.getAuthAppIdList())
        .in(ResApi::getApiId, CharSequenceUtil.split(resApiBO.getApiId(), StrPool.COMMA, 0, true, true))
        .getWrapper();
    this.update(resApiBO, wrapper);
    ResApiVO resApiVO = new ResApiVO();
    BeanUtils.copyProperties(resApiBO, resApiVO);
    return resApiVO;
  }

  private UserInfo getUserInfo() {
    Optional<RequestContext> requestContextOptional = RequestContext.get();
    return requestContextOptional
        .map(RequestContext::getUserInfo)
        .orElse(null);
  }

  /**
   * 修改API资源类型
   *
   * @param resApiBO API应用资源业务bean对象
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApiVO
   *
   * @author zhen.li
   * @date 2024/1/24 17:19
   */
  @Transactional(rollbackFor = Exception.class)
  public ResApiVO updateResApiResourceType(ResApiBO resApiBO) {
    // 获取用户信息
    UserInfo userInfo = this.getUserInfo();
    List<String> resApiIdList = CharSequenceUtil.split(resApiBO.getApiId(), StrPool.COMMA);
    LambdaQueryChainWrapper<ResApi> wrapper = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .select(ResApi::getApiId);
    if (ObjectUtil.isNotNull(userInfo)) {
      wrapper.in(CollectionUtil.isNotEmpty(resApiBO.getAuthAppIdList()), ResApi::getAppId, resApiBO.getAuthAppIdList());
    }
    resApiIdList = wrapper.in(ResApi::getApiId, resApiIdList)
        .list().stream().map(ResApi::getApiId).toList();
    //记录API与URL的ID映射，用于通知缓存，让其在入库时可顺着API找到URL
    Map<String, String> apiIdUrlIdMapping = HashMap.newHashMap(resApiIdList.size());
    //记录操作的资源的应用ID列表，用于通知匹配服务，让其清理掉这些应用缓存
    Set<String> appIdSet = HashSet.newHashSet(resApiIdList.size());
    for (String resApiId : resApiIdList) {
      log.info("将API资源移动到URL资源：{}", resApiId);
      // 1、在URL资源表新增一条数据
      ResApi resApi = baseMapper.selectById(resApiId);
      if (null == resApi) {
        log.warn("API资源不存在：{}", resApiId);
        continue;
      }
      ResUrl resUrl = ResUrl.buildResUrl(resApi);
      String urlId;
      // 根据 <appId + httpMethod + urlPath> 判断当前URL是否已经存在
      ResUrl existedUrl = new LambdaQueryChainWrapper<>(resUrlMapper).eq(ResUrl::getAppId, resUrl.getAppId())
          .eq(ResUrl::getHttpMethod, resUrl.getHttpMethod())
          .eq(ResUrl::getUrlPath, resUrl.getUrlPath()).one();
      if (existedUrl != null) {
        log.info("根据条件: {} 判断当前URL已存在，合并URL资源",
            resUrl.getAppId() + "_" + resUrl.getHttpMethod() + "_" + resUrl.getUrlPath());
        // 若URL已经存在，则将 resUrl 与 existedUrl 进行合并
        this.mergeResUrl(existedUrl, resUrl);
        urlId = existedUrl.getUrlId();
      } else {
        log.info("根据条件: {} 判断当前URL不存在，新增URL资源",
            resUrl.getAppId() + "_" + resUrl.getHttpMethod() + "_" + resUrl.getUrlPath());
        // 若不存在，则直接新增
        resUrlMapper.insert(resUrl);
        urlId = resUrl.getUrlId();
      }

      // 2、在人工划分策略表里保存一条数据
      PolicyArtificialDivision artificialDivision = new LambdaQueryChainWrapper<>(this.policyArtificialDivisionMapper)
          .eq(PolicyArtificialDivision::getResourceId, urlId).one();
      if (artificialDivision != null) {
        artificialDivision.setResourceType(ApiClassEnum.URL.getValue());
        policyArtificialDivisionMapper.updateById(artificialDivision);
      } else {
        log.info("新增一条新的人工划分策略");
        PolicyArtificialDivision policyArtificialDivision = new PolicyArtificialDivision();
        policyArtificialDivision.setResourceId(urlId)
            .setResourceType(ApiClassEnum.URL.getValue());
        policyArtificialDivisionMapper.insert(policyArtificialDivision);
      }

      apiIdUrlIdMapping.put(resApi.getApiId(), urlId);
      appIdSet.add(resApi.getAppId());
    }
    // 批量删除API资源相关的数据（API、脆弱性风险、脆弱性风险策略、行为风险策略、审计日志聚合数据）
    baseMapper.deleteByIds(resApiIdList);

    if (CollUtil.isNotEmpty(resApiIdList)) {
      resourceFilterService.deleteResApiRelatedResource(resApiIdList);
    }
    ResApiVO resApiVO = new ResApiVO();
    BeanUtils.copyProperties(resApiBO, resApiVO);

    // 合并完成，等事务结束后发布事件，标识这些API被转到了URL
    TransactionCallbackUtil.registerCommitCallback(
        () -> EventPublisher.publishEventAsync(new ResApiToUrlEvent(apiIdUrlIdMapping, appIdSet)));

    return resApiVO;
  }

  /**
   * 合并URL资源
   *
   * @param existedUrl 已存在的URL资源
   * @param resUrl     需要被合并的URL资源
   *
   * @author zhen.li
   * @date 2024/4/7 15:24
   */
  private void mergeResUrl(ResUrl existedUrl, ResUrl resUrl) {
    existedUrl.setUrlVisitNum(existedUrl.getUrlVisitNum() + resUrl.getUrlVisitNum());
    // 合并发现时间 保留最早的发现时间
    if (resUrl.getDiscoverTime().isBefore(existedUrl.getDiscoverTime())) {
      existedUrl.setDiscoverTime(resUrl.getDiscoverTime());
    }
    // 合并最近活跃时间 保留最晚的最近活跃时间
    if (resUrl.getLastActiveTime().isAfter(resUrl.getLastActiveTime())) {
      existedUrl.setLastActiveTime(resUrl.getLastActiveTime());
    }
    // 合并最近复活时间 保留最晚的最近活跃时间
    if (resUrl.getLastReliveTime() != null && resUrl.getLastReliveTime().isAfter(existedUrl.getLastActiveTime())) {
      existedUrl.setLastReliveTime(resUrl.getLastReliveTime());
    }
    // 合并生命周期
    ResLifeCycleEnum resLifeCycleEnum = ResLifeCycleEnum.getLifeCycle(existedUrl.getDiscoverTime(),
        existedUrl.getLastActiveTime(), existedUrl.getLastReliveTime(), existedUrl.getApiLifeCycle(),
        getResApiLifeCycleConfig().getApiLifeCycleMarkPeriod());
    existedUrl.setApiLifeCycle(resLifeCycleEnum);
    // 合并返回类型
    existedUrl.setUrlContentType(mergeJoinedStr(existedUrl.getUrlContentType(), resUrl.getUrlContentType()));
    // 合并URL类型
    existedUrl.setUrlType(mergeJoinedStr(existedUrl.getUrlType(), resUrl.getUrlType()));
    // 合并请求数据标签
    existedUrl.setReqDataTagName(mergeJoinedStr(existedUrl.getReqDataTagName(), resUrl.getReqDataTagName()));
    // 合并响应数据标签
    existedUrl.setRspDataTagName(mergeJoinedStr(existedUrl.getRspDataTagName(), resUrl.getRspDataTagName()));
    // 合并源IP
    existedUrl.setSip(mergeJoinedStr(existedUrl.getSip(), resUrl.getSip()));
    // 合并响应码
    existedUrl.setRspCode(mergeJoinedStr(existedUrl.getRspCode(), resUrl.getRspCode()));
    // 合并访问域
    existedUrl.setUrlSrcDomain(mergeJoinedStr(existedUrl.getUrlSrcDomain(), resUrl.getUrlSrcDomain()));
    // 合并部署域
    existedUrl.setUrlDestDomain(mergeJoinedStr(existedUrl.getUrlDestDomain(), resUrl.getUrlDestDomain()));
    // 合并是否为扫描类资产
    if (resUrl.getIsScanningAssets() == 0) {
      existedUrl.setIsScanningAssets(0);
    }
    existedUrl.setIsDepartFrontier(resUrl.getIsDepartFrontier());
    existedUrl.setIsDepartSecurityDomain(resUrl.getIsDepartSecurityDomain());

    //  更新URL信息
    resUrlMapper.updateById(existedUrl);
  }

  /**
   * 修改API参数配置
   *
   * @param resApiBO API应用资源业务bean对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.Long>
   *
   * @author stream.shen
   * @date 2022/8/20 13:28
   */
  @Transactional(rollbackFor = Exception.class)
  public JSONObject updateApiParamConfig(ResApiBO resApiBO) {
    JSONObject result = new JSONObject();

    //判断当前API是否已经存在合并任务
    this.resApiParamTaskService.saveResApiParamTask(resApiBO);

    ResApi resApiInDb = this.getById(resApiBO.getApiId());
    //上个保存任务的方法已经确保API资源非空
    resApiBO.setAppId(resApiInDb.getAppId())
        .setApiPathSegments(resApiInDb.getApiPathSegments())
        .setApiMethod(resApiInDb.getApiMethod())
        .setApiPath(resApiBO.getApiPath());
    //修改参数，重新计算掩码和哈希，用于API匹配
    resApiBO.updateApiMaskAndHash();

    //更新当前这条数据
    this.baseMapper.updateById(resApiBO);

    //触发API参数化任务启动事件
    EventPublisher.publishEventAsync(new ResApiParamTask());

    if (CollUtil.isEmpty(resApiBO.getApiParamConfig())) {
      log.info("API参数配置为空，无需执行API合并");
      result.put("apiMergeCount", 0);
      EventPublisher.publishEventAsync(new AidscResMergeEvent(resApiBO.getApiId()));
      // 如果合并数据为空，则表示仅更新当前API
      this.logAuditAggService.updateBatchAuditAggLogsByApi(resApiBO, new ArrayList<>());
      return result;
    }
    return result;
  }

  /**
   * 导出API资源文件 导出的字段为页面展示字段
   *
   * @param resApi API资源查询条件对象
   *
   * @return java.lang.String excel导出文件路径
   *
   * @author stream.shen
   * @date 2022/8/20 14:13
   */
  public JSONObject exportResApi(ResApiQuery resApi) {
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateResApiName();
      exportResultPath =
          appConfig.getExcelExportDir() + "API清单" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS") + ".xlsx";
      //输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出API资源的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出API资源的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      //查询数据库数据
      resApi.getPages().setCurrentPage(-1L).setPageSize(-1L);
      Page<ResApiVO> pages = this.baseMapper.findResApiPage(resApi.getPages().toMpPage(), resApi);
      Map<String, ResApp> resAppMap = new HashMap<>();
      if (CollectionUtil.isNotEmpty(pages.getRecords())) {
        List<String> appIds = pages.getRecords().parallelStream()
            .map(ResApiVO::getAppId).distinct().collect(Collectors.toList());
        CollectionUtil.split(appIds, 2000).parallelStream().forEach(el -> {
          Map<String, ResApp> map = new QueryChainWrapper<>(this.resAppMapper)
              .select("app_name_view AS app_name",
                  "app_domain",
                  "array_to_string(app_ip_port,',') AS app_ip_port",
                  "proto_app",
                  "app_status",
                  "app_id"
              )
              .in(ResApp.APP_ID, el)
              .list().parallelStream().collect(Collectors.toMap(ResApp::getAppId, o -> o, (o1, o2) -> o1));
          resAppMap.putAll(map);
        });
      }

      List<ResApiVO> fillList = pages.getRecords().parallelStream()
          .map(vo -> {
            ResApp resApp = resAppMap.get(vo.getAppId());
            if (resApp != null) {
              vo.setAppName(resApp.getAppName());
              vo.setAppIpPort(resApp.getAppIpPort());
              vo.setProtoApp(resApp.getProtoApp());
              vo.setAppStatus(resApp.getAppStatus());
              vo.setAppDomain(resApp.getAppDomain());
            }
            String apiDestDomain = dictIpService.convertIpDictIdToName(vo.getApiDestDomain());
            String apiSrcDomain = dictIpService.convertIpDictIdToName(vo.getApiSrcDomain());
            vo.setApiDestDomain(StrUtil.isBlank(apiDestDomain) ? "互联网" : apiDestDomain);
            vo.setApiSrcDomain(StrUtil.isBlank(apiSrcDomain) ? "互联网" : apiSrcDomain);
            String aiInterpretationIsApiStr = "";
            if (vo.getAiInterpretationIsApi() != null) {
              aiInterpretationIsApiStr = vo.getAiInterpretationIsApi() == 1 ? "是" : "否";
            }
            vo.setAiInterpretationIsApiStr(aiInterpretationIsApiStr);
            ResApiQuery query = new ResApiQuery();
            query.setApiId(vo.getApiId());
            List<ResApiPolicyFragilityVO> fragilityList = this.getResApiPolicyFragilityGroup(query);
            if (CollectionUtil.isNotEmpty(fragilityList)) {
              StringBuilder stringBuilder = new StringBuilder();
              ResApiPolicyFragilityVO vo1 = fragilityList.get(0);
              if (CollectionUtil.isNotEmpty(vo1.getHighLevelPolicyFragilityList())) {
                stringBuilder.append("高 ");
                stringBuilder.append(CollectionUtil.join(vo1.getHighLevelPolicyFragilityList().stream()
                    .map(PolicyFragility::getPolicyFragilityName).limit(200).toList(), "、"));
                stringBuilder.append(" \n");
              }
              if (CollectionUtil.isNotEmpty(vo1.getMiddleLevelPolicyFragilityList())) {
                stringBuilder.append("中 ");
                stringBuilder.append(CollectionUtil.join(vo1.getMiddleLevelPolicyFragilityList().stream()
                    .map(PolicyFragility::getPolicyFragilityName).limit(200).toList(), "、"));
                stringBuilder.append(" \n");
              }
              if (CollectionUtil.isNotEmpty(vo1.getLowLevelPolicyFragilityList())) {
                stringBuilder.append("低 ");
                stringBuilder.append(CollectionUtil.join(vo1.getLowLevelPolicyFragilityList().stream()
                    .map(PolicyFragility::getPolicyFragilityName).limit(200).toList(), "、"));
                stringBuilder.append(" \n");
              }
              vo.setApiPolicyFragilityDesc(stringBuilder.toString());
            } else {
              vo.setApiPolicyFragilityDesc("");
            }
            return vo;
          }).collect(Collectors.toList());

      pages.setRecords(fillList);

      //查询下拉框数据
      Map<Integer, List<String>> selectMap = new HashMap<>();
      //生命周期
      selectMap.put(2,
          Arrays.stream(ResLifeCycleEnum.values()).map(ResLifeCycleEnum::getDesc).collect(Collectors.toList()));
      //应用状态
      selectMap.put(5,
          Arrays.stream(ResStatusEnum.values()).map(ResStatusEnum::getDesc).filter(CharSequenceUtil::isNotBlank)
              .collect(Collectors.toList()));
      //是否为API
      selectMap.put(6, Arrays.asList("是", "否"));
      //部署域
      selectMap.put(9, this.baseMapper.findResApiDestDomainSelect(resApi).stream()
          .map(ResApiDestDomainSelectVO::getApiDestDomainName).collect(Collectors.toList()));
      //访问域
      selectMap.put(10, this.baseMapper.findResApiSrcDomainSelect(resApi).stream()
          .map(ResApiSrcDomainSelectVO::getApiSrcDomainName).collect(Collectors.toList()));
      EasyExcel.write(exportResultPath).withTemplate(exportTemplatePath).sheet(0, "API资源")
          .registerWriteHandler(new SelectSheetWriteHandler(selectMap)).doFill(pages.getRecords());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出API资源Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

  /**
   * 判断是否已经存在合并配置
   *
   * PS：这里关键问题在于如何准确匹配到当前入库数据对应的合并对象，这需要先获取当前appId下的所有已经配置的数据，然后根据配置构建出每条数据的不变部分路径，
   * 同时根据这些配置信息对入库数据进行构建获得不变部分路径，两边构建的不变部分路径进行匹配。
   * <br>
   *
   * @param apiPathSegments API路径分片信息
   * @param httpMethod      请求方式
   * @param appId           应用ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApi 合并的基准ResApi数据 如果不存在则返回null
   *
   * @author stream.shen
   * @date 2022/8/20 12:19
   */
  public ResApi getByPathSegmentsMethodAppId(String apiPathSegments, String httpMethod, String appId) {
    //获取当前数据库中已经添加路径配置的数据
    List<ResApi> resApiList = new LambdaQueryChainWrapper<>(this.baseMapper).and(
            wrapper1 -> wrapper1.isNotNull(ResApi::getApiParamConfig)
                .or(wrapper2 -> wrapper2.lt(ResApi::getApiParamConfig, "[]").gt(ResApi::getApiParamConfig, "[]")))
        .eq(ResApi::getApiMethod, httpMethod).eq(ResApi::getAppId, appId).list();
    Map<String, ResApi> resApiMap = resApiList.stream()
        .filter(el -> CollectionUtil.isNotEmpty(el.getApiParamConfig())).collect(Collectors.toMap(
            o -> apiPathSegmentsTypeHandler.dealApiPathSegmentsWithApiParamConfigReturnJsonStr(o.getApiPathSegments(),
                o.getApiParamConfig()), o -> o, (oldVal, newVal) -> newVal));
    Map<String, String> apiMap = new HashMap<>(0);
    //将apiPathSegments转为map对象
    try {
      apiMap = JSONUtil.toBean(apiPathSegments, Map.class);
    } catch (Exception e) {
      log.error("apiPathSegments参数为：{}，转换为map对象失败！", apiPathSegments);
    }
    // JSON.parseObject(apiPathSegments, Map.class);
    //根据数据库中已经存在的配置 对入库数据进行构建获得不变部分路径 map
    for (Entry<String, ResApi> entry : resApiMap.entrySet()) {
      String wareHousingApiPathSegments = apiPathSegmentsTypeHandler.dealApiPathSegmentsWithApiParamConfigReturnJsonStr(
          apiMap, entry.getValue().getApiParamConfig());
      if (resApiMap.containsKey(wareHousingApiPathSegments)) {
        //存在匹配的配置对象 返回
        return resApiMap.get(wareHousingApiPathSegments);
      }
    }
    //不存在相应的配置对象 返回null
    return null;
  }


  /**
   * 根据{@link ResApi#getApiPathSegments} 和 {@link ResApi#getApiParamConfig()}获取当前数据库中符合合并条件的数据
   * <br>
   * 注意：
   * <ul>
   *   <li>1.查询同一个appId下的可合并数据</li>
   *   <li><2.查询到的结果集不应该包含入参对象/li>
   * </ul>
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApi>
   *
   * @author stream.shen
   * @date 2022/8/20 13:35
   */
  public List<ResApi> getTargetResApiByApiParamConfig(ResApi resApi) {
    //构建API路径分片map
    Integer apiPathLength = CollectionUtil.size(resApi.getApiPathSegments().keySet());
    Map<String, String> map = apiPathSegmentsTypeHandler.dealApiPathSegmentsWithApiParamConfigReturnMap(
        resApi.getApiPathSegments(), resApi.getApiParamConfig());
    if (CollectionUtil.isEmpty(map)) {
      log.warn("构建API路径分片异常，构建结果为空，这将导致同应用、请求方式下的所有未配置过的api都将被合并！！！\n"
              + "apiPathSegments-{},apiParamConfig-{},apiId-{},apiMethod-{},apiAppId-{}", resApi.getApiPathSegments(),
          resApi.getApiParamConfig(), resApi.getApiId(), resApi.getApiMethod(), resApi.getAppId());
    }
    //查询所有符合合并条件的ResApi
    return this.getBaseMapper()
        .findAllResApiByPathSegmentsAppId(JSON.toJSONString(map),
            apiPathLength,
            resApi.getApiMethod(),
            resApi.getAppId(), resApi.getApiId());
  }

  /**
   * 合并API应用资源(数据库数据合并)
   * <br>
   * 合并逻辑：
   * <ul>
   *   <li>1.合并后的apiId、apiName、apiType为srcResApi的Id，即targetReApiList合并到srcResApi，并删除targetReApiList</li>
   *   <li>2.所有API的数据标签(data_tag_name)全部去重合并，用英文逗号隔开</li>
   *   <li>3.合并后的discoverTime为所有符合此格式的最早发现时间</li>
   *   <li>4.合并后的last_active_time为所有符合此格式的最晚活跃时间</li>
   *   <li>5.合并后，账号提取配置中的API的ID随之修改</li>
   *   <li>6.合并后，脆弱性风险策略和行风险策略例外规则中更新api例外分组(删除合并后不粗在的apiId)</li>
   * </ul>
   *
   * @param srcResApi       基准API应用资源对象，其他相同的API都将合并到这条数据中
   * @param targetReApiList 目标API应用资源对象，合并后将删除
   *
   * @return Long 合并成功的数量
   *
   * @author stream.shen
   * @date 2022/8/20 12:23
   */
  @Transactional(rollbackFor = Exception.class)
  public Integer mergeApiResFromDataBase(ResApi srcResApi, List<ResApi> targetReApiList) {

    EventPublisher.publishEventAsync(new AidscResMergeEvent(srcResApi.getApiId()));

    if (CollectionUtil.isEmpty(targetReApiList)) {
      //更新ResApi合并基准数据
      this.baseMapper.updateById(srcResApi);
      // 如果合并数据为空，则表示仅更新当前API
      this.logAuditAggService.updateBatchAuditAggLogsByApi(srcResApi, new ArrayList<>());

      ResApiMergeCkSyncEvent resApiMergeCkSyncEvent = new ResApiMergeCkSyncEvent()
          .setMergeToApiId(srcResApi.getApiId())
          .setMergedApiIdList(CollectionUtil.newArrayList(srcResApi.getApiId()))
          .setAppId(srcResApi.getAppId());
      EventPublisher.publishEventAsync(resApiMergeCkSyncEvent);

      return 0;
    }

    // 锁定要合并的API资源（事务提交或回滚之后自动解锁）
    this.selectForUpdate(targetReApiList);
    ArrayList<ResApi> srcResApiList = new ArrayList<>(1);
    srcResApiList.add(srcResApi);
    this.selectForUpdate(srcResApiList);
    srcResApi = srcResApiList.getFirst();

    //查询最早的发现时间(discoverTime)
    LocalDateTime maxDiscoverTime = targetReApiList.parallelStream().map(ResApi::getDiscoverTime)
        .filter(ObjectUtil::isNotNull).min(LocalDateTime::compareTo).orElseGet(LocalDateTime::now);
    if (ObjectUtil.isNotNull(srcResApi.getDiscoverTime())) {
      maxDiscoverTime =
          maxDiscoverTime.compareTo(srcResApi.getDiscoverTime()) < 0 ? maxDiscoverTime : srcResApi.getDiscoverTime();
    } else {
      log.debug("基准合并ResApi对象discoverTime为null");
    }
    //查询最新的活跃时间(lastActiveTime)
    LocalDateTime minLastActiveTime = targetReApiList.parallelStream().map(ResApi::getLastActiveTime)
        .filter(ObjectUtil::isNotNull).max(LocalDateTime::compareTo).orElseGet(LocalDateTime::now);
    if (ObjectUtil.isNotNull(srcResApi.getLastActiveTime())) {
      minLastActiveTime = minLastActiveTime.compareTo(srcResApi.getLastActiveTime()) > 0 ? minLastActiveTime
          : srcResApi.getLastActiveTime();
    } else {
      log.debug("基准合并ResApi对象lastActiveTime为null");
    }
    //合并去重数据标签
    Set<String> reqDataTagNameSet = mergeApiColumnData(targetReApiList, srcResApi.getReqDataTagName(),
        el -> CharSequenceUtil.split(el.getReqDataTagName(), StrPool.COMMA, 0, true, true).stream());
    //合并去重数据标签
    Set<String> rspDataTagNameSet = mergeApiColumnData(targetReApiList, srcResApi.getRspDataTagName(),
        el -> CharSequenceUtil.split(el.getRspDataTagName(), StrPool.COMMA, 0, true, true).stream());

    //合并API资源访问数量
    Long sum = targetReApiList.parallelStream().map(ResApi::getApiVisitNum).filter(ObjectUtil::isNotNull)
        .mapToLong(el -> el).sum();
    log.info("合并API资源访问数量:{}", sum);

    //合并API资源apiType
    Set<String> apiTypeSet = mergeApiColumnData(targetReApiList, srcResApi.getApiType(),
        el -> CharSequenceUtil.split(el.getApiType(), StrPool.COMMA, 0, true, true).stream());

    //合并API资源的apiContentType
    Set<String> apiContentTypeSet = mergeApiColumnData(targetReApiList, srcResApi.getApiContentType(),
        el -> CharSequenceUtil.split(el.getApiContentType(), StrPool.COMMA, 0, true, true).stream());

    //合并API访问域
    Set<String> apiSrcDomainSet = mergeApiColumnData(targetReApiList, srcResApi.getApiSrcDomain(),
        el -> CharSequenceUtil.split(el.getApiSrcDomain(), StrPool.COMMA, 0, true, true).stream());

    //合并API部署域
    Set<String> apiDestDomainSet = mergeApiColumnData(targetReApiList, srcResApi.getApiDestDomain(),
        el -> CharSequenceUtil.split(el.getApiDestDomain(), StrPool.COMMA, 0, true, true).stream());

    //合并API资源关联脆弱性风险数量(取最大值)
    Long maxRiskFragilityCount = targetReApiList.parallelStream().mapToLong(ResApi::getApiRiskFragilityCount).max()
        .orElse(0);

    //合并恒脑AI解读业务类型 取出现次数最多的那条的业务类型，业务类型描述与之对应
    Map<String, ResApiAiInterpretationMergeBo> businessTypeMap = new HashMap<>();
    List<ResApi> tempList = new ArrayList<>(targetReApiList);
    tempList.add(srcResApi);
    List<ResApiAiInterpretationMergeBo> mergeBoList = tempList.stream()
        .filter(v -> CharSequenceUtil.isNotBlank(v.getAiInterpretationBusinessType()))
        .map(
            v -> new ResApiAiInterpretationMergeBo()
                .setAiInterpretationBusinessType(v.getAiInterpretationBusinessType())
                .setAiInterpretationBusinessTypeAnalysis(v.getAiInterpretationBusinessTypeAnalysis())
                .setApiNum(1))
        .toList();
    mergeBoList.forEach(el -> {
      String key = el.getAiInterpretationBusinessType();
      businessTypeMap.merge(key, el, (k, v) -> v.setApiNum(v.getApiNum() + 1));
    });
    if (CollUtil.isNotEmpty(businessTypeMap)) {
      Entry<String, ResApiAiInterpretationMergeBo> maxEntry = businessTypeMap.entrySet().stream()
          .max(Comparator.comparingInt(entry -> entry.getValue().getApiNum())).get();
      srcResApi.setAiInterpretationBusinessType(maxEntry.getKey());
      srcResApi.setAiInterpretationBusinessTypeAnalysis(maxEntry.getValue().getAiInterpretationBusinessTypeAnalysis());
    }

    //合并恒脑AI解读业务数据，去重聚合
    Set<String> aiInterpretationBusinessDataSet = mergeApiColumnData(targetReApiList,
        srcResApi.getAiInterpretationBusinessData(),
        el -> CharSequenceUtil.split(el.getAiInterpretationBusinessData(), StrPool.COMMA, 0, true, true).stream());
    //合并恒脑AI解读业务数据分析描述，如果没有重复的业务数据，直接聚合，如果与当前API重复的，以当前的API为准，否则直接取第一条即可
    String businessDataAnalysis = this.mergeAiInterpretationBusinessDataAnalysis(targetReApiList,
        srcResApi.getAiInterpretationBusinessDataAnalysis());

    srcResApi
        .setReqDataTagName(CollectionUtil.join(reqDataTagNameSet, StrPool.COMMA))
        .setRspDataTagName(CollectionUtil.join(rspDataTagNameSet, StrPool.COMMA))
        .setDiscoverTime(maxDiscoverTime)
        .setLastActiveTime(minLastActiveTime)
        .setApiVisitNum(srcResApi.getApiVisitNum() + sum)
        .setApiType(StrUtil.join(StrPool.COMMA, apiTypeSet))
        .setApiContentType(StrUtil.join(StrPool.COMMA, apiContentTypeSet))
        .setApiSrcDomain(StrUtil.join(StrPool.COMMA, apiSrcDomainSet))
        .setApiDestDomain(StrUtil.join(StrPool.COMMA, apiDestDomainSet))
        .setApiRiskFragilityCount(maxRiskFragilityCount)
        .setAiInterpretationBusinessData(StrUtil.join(StrPool.COMMA, aiInterpretationBusinessDataSet))
        .setAiInterpretationBusinessDataAnalysis(businessDataAnalysis);

    //合并去重敏感数据统计
    long apiNoRepeatDataVolume = this.resApiDataTagHitLogService.mergeApiDataTagHitDetails(srcResApi.getApiId(),
        targetReApiList.stream().map(ResApi::getApiId).collect(
            Collectors.toList()));
    srcResApi.setApiNoRepeatDataVolume(apiNoRepeatDataVolume);

    // 引入识别扫描类资产需求后，需要合并是否扫描类资产状态字段
    // 具体逻辑：所有资产中，只要有一个是非扫描类资产，则合并后的API就是非扫描类资产
    if (srcResApi.getIsScanningAssets().equals(0)) {
      srcResApi.setIsScanningAssets(0);
    } else {
      // 提取被合并的目标API资源的扫描类资产状态字段
      List<Integer> scanningAssetsList = targetReApiList.stream().map(ResApi::getIsScanningAssets).toList();
      // 如果包含非扫描类资产状态，则设置成0，否在设置成1
      srcResApi.setIsScanningAssets(scanningAssetsList.contains(0) ? 0 : 1);
    }

    //修改账号提取配置表中的apiId
    List<String> targetApiIds = targetReApiList.parallelStream().map(ResApi::getApiId).collect(Collectors.toList());
    List<List<String>> targetApiBatchIds = CollectionUtil.split(targetApiIds, 30_000);
    for (List<String> list : targetApiBatchIds) {
      accountPickService.getBaseMapper().updateApiIdByIds(srcResApi.getApiId(), list);
    }

    //批量删除ResApi
    int count = 0;
    for (List<String> list : targetApiBatchIds) {
      count += this.baseMapper.deleteByIds(list);
    }

    for (List<String> list : targetApiBatchIds) {
      //分批合并各种关系，避免同时合并时参数超过65535
      // API合并之后，同步处理脆弱性风险策略和行为风险策略与API资源的关联关系
      // API合并之后，同步处理行为风险指定API与API资源的关联关系
      this.policyResApiIgnoreRelationService.updatePolicyIgnoreRuleAndApiAfterMergeApi(srcResApi.getApiId(),
          list);
      // API合并之后，同步处理脆弱性风险信息
      this.policyResApiIgnoreRelationService.mergeRiskFragilityAfterMergeApi(srcResApi.getAppId(),srcResApi.getApiId(), list);
      // API合并之后，同步处理API审计日志聚合数据
      this.logAuditAggService.updateBatchAuditAggLogsByApi(srcResApi, list);
      // API合并之后，处理与API资源有关的查询视图
      searchConditionService.handleSearchConditionAfterApiMerge(srcResApi.getApiId(), list);
      // API合并之后，处理与行为风险的关联关系
      this.riskBehaviorResApiRelationService.handleRiskBehaviorResApiRelationByResApiMerge(srcResApi.getApiId(), list);
      // API合并之后，合并行为风险
      this.riskBehaviorResApiRelationService.mergeRiskBehaviorAfterMergeApi(srcResApi.getApiMethod(),srcResApi.getApiPath(),srcResApi.getApiId(),list);
    }

    //更新ResApi合并基准数据
    this.baseMapper.updateById(srcResApi);

    ResApiMergeEvent resApiMergeEvent = new ResApiMergeEvent()
        .setMergeToApiId(srcResApi.getApiId())
        .setMergedApiIdList(targetApiIds)
        .setAppId(srcResApi.getAppId());
    EventPublisher.publishEventAsync(resApiMergeEvent);

    ResApiMergeCkSyncEvent resApiMergeCkSyncEvent = new ResApiMergeCkSyncEvent()
        .setMergeToApiId(srcResApi.getApiId())
        .setMergedApiIdList(targetApiIds)
        .setAppId(srcResApi.getAppId());
    EventPublisher.publishEventAsync(resApiMergeCkSyncEvent);

    return count;
  }


  private void selectForUpdate(List<ResApi> targetResApiList) {
    int step = 10000;
    for (int fromIndex = 0; fromIndex < targetResApiList.size(); fromIndex += step) {
      int toIndexExclude = Math.min(targetResApiList.size(), fromIndex + step);

      Map<String, Integer> apiIdIndexMapping = HashMap.newHashMap(toIndexExclude - fromIndex);
      for (int i = fromIndex; i < toIndexExclude; i++) {
        String apiId = targetResApiList.get(i).getApiId();
        apiIdIndexMapping.put(apiId, i);
      }

      List<ResApi> lockedApiList = this.baseMapper.selectResApiForUpdate(apiIdIndexMapping.keySet());
      for (ResApi resApi : lockedApiList) {
        String apiId = resApi.getApiId();
        Integer index = apiIdIndexMapping.get(apiId);
        if (index != null) {
          targetResApiList.set(index, resApi);
        }
      }
    }
  }


  private Set<String> mergeApiColumnData(List<ResApi> targetReApiList, String srcApiColumnData,
      Function<? super ResApi, ? extends Stream<? extends String>> mapper) {
    Set<String> srcApiColumnDataSet = targetReApiList.stream().flatMap(mapper).collect(Collectors.toSet());
    srcApiColumnDataSet.addAll(StrUtil.split(srcApiColumnData, StrPool.COMMA, 0, true, true));
    return srcApiColumnDataSet;
  }

  /**
   * 合并API应用资源(Kafka入库数据合并)
   *
   * @param srcResApi   基准API应用资源对象，其他相同的API都将合并到这条数据中
   * @param targetReApi 目标API应用资源对象
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/8/23 14:49
   */
  @Transactional(rollbackFor = Exception.class)
  public void mergeApiResFromKafka(ResApi srcResApi, ResApi targetReApi) {
    // 获取API生命周期打标周期配置
    ResApiLifeCycleConfig resApiLifeCycleConfig = this.getResApiLifeCycleConfig();

    srcResApi.setReqDataTagName(mergeJoinedStr(srcResApi.getReqDataTagName(), targetReApi.getReqDataTagName()));

    srcResApi.setRspDataTagName(mergeJoinedStr(srcResApi.getRspDataTagName(), targetReApi.getReqDataTagName()));

    LocalDateTime anotherLastActiveTime = targetReApi.getLastActiveTime();
    if (anotherLastActiveTime != null && anotherLastActiveTime.isAfter(srcResApi.getLastActiveTime())) {
      srcResApi.setLastActiveTime(anotherLastActiveTime);
    }

    LocalDateTime anotherLastReliveTime = targetReApi.getLastReliveTime();
    if (anotherLastReliveTime != null && anotherLastReliveTime.isAfter(srcResApi.getLastReliveTime())) {
      srcResApi.setLastReliveTime(anotherLastReliveTime);
    }

    // 正常情况下，API的访问量不可能为空，但也存在该API是从告警日志日库的情况
    if (ObjectUtil.isNotNull(srcResApi.getApiVisitNum())) {
      srcResApi.setApiVisitNum(srcResApi.getApiVisitNum() + 1L);
    } else {
      srcResApi.setApiVisitNum(1L);
    }

    srcResApi.setApiContentType(mergeJoinedStr(srcResApi.getApiContentType(), targetReApi.getApiContentType()));

    srcResApi.setApiType(mergeJoinedStr(srcResApi.getApiType(), targetReApi.getApiType()));

    srcResApi.setApiSrcDomain(mergeJoinedStr(srcResApi.getApiSrcDomain(), targetReApi.getApiSrcDomain()));

    srcResApi.setApiDestDomain(mergeJoinedStr(srcResApi.getApiDestDomain(), targetReApi.getApiDestDomain()));

    ResLifeCycleEnum lifeCycle = ResLifeCycleEnum.getLifeCycle(
        srcResApi.getDiscoverTime(),
        srcResApi.getLastActiveTime(),
        srcResApi.getLastReliveTime(),
        srcResApi.getApiLifeCycle(),
        resApiLifeCycleConfig.getApiLifeCycleMarkPeriod()
    );
    srcResApi.setApiLifeCycle(lifeCycle);

    if (targetReApi.getIsScanningAssets() == 0) {
      srcResApi.setIsScanningAssets(0);
    }

    this.baseMapper.updateById(srcResApi);
  }

  /**
   * 合并业务敏感数据分析描述
   *
   * @param targetReApiList      需要合并的API资源集合
   * @param businessDataAnalysis 业务敏感数据分析描述
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/7/2 13:49
   */
  public String mergeAiInterpretationBusinessDataAnalysis(List<ResApi> targetReApiList, String businessDataAnalysis) {
    Set<String> businessDataAnalysisSet = targetReApiList.stream().map(ResApi::getAiInterpretationBusinessDataAnalysis)
        .collect(Collectors.toSet());
    if (CollUtil.isEmpty(businessDataAnalysisSet)) {
      return businessDataAnalysis;
    }
    // 合并到API资源的数据标签分析描述
    List<AiIntelligenceDataTagAnalysis> srcDataTagAnalysisList = new ArrayList<>();
    // 提取数据标签名称集合
    Set<String> srcDataTagNameSet = new HashSet<>();
    if (CharSequenceUtil.isNotBlank(businessDataAnalysis)) {
      srcDataTagAnalysisList = JSON.parseArray(businessDataAnalysis,
          AiIntelligenceDataTagAnalysis.class);
      srcDataTagAnalysisList.forEach(el -> srcDataTagNameSet.add(el.getTag()));
    }
    for (String dataTagAnalysis : businessDataAnalysisSet) {
      List<AiIntelligenceDataTagAnalysis> dataTagAnalysisList = JSON.parseArray(dataTagAnalysis,
          AiIntelligenceDataTagAnalysis.class);
      if (CollUtil.isNotEmpty(dataTagAnalysisList)) {
        for (AiIntelligenceDataTagAnalysis analysis : dataTagAnalysisList) {
          if (!srcDataTagNameSet.contains(analysis.getTag())) {
            srcDataTagAnalysisList.add(analysis);
            srcDataTagNameSet.add(analysis.getTag());
          }
        }
      }
    }
    return JSON.toJSONString(srcDataTagAnalysisList);
  }

  private String mergeJoinedStr(String existingStr, String newIncrementStr) {
    Set<String> resultSet = new HashSet<>(
        CharSequenceUtil.split(existingStr, StringPool.COMMA, 0, true, true));
    resultSet.addAll(CharSequenceUtil.split(newIncrementStr, StringPool.COMMA, 0, true, true));
    return CollUtil.join(resultSet, StringPool.COMMA);
  }

  /**
   * API部署域分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResAppVO>
   *
   * @author stream.shen
   * @date 2022/11/22 16:18
   */
  public ArrayList<ResApiChart> resApiDestDomainDistribution(ResApiQuery resApiQuery) {
    return this.getBaseMapper().resApiDestDomainDistribution(resApiQuery);
  }

  /**
   * 获取API生命周期自动打标周期配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApiLifeCycleConfig
   *
   * @author zhen.li
   * @date 2022/11/22 15:13
   */
  @Cacheable(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public ResApiLifeCycleConfig getResApiLifeCycleConfig() {
    return systemConfigService.getConfigBean(ResApiLifeCycleConfig.class);
  }

  /**
   * 更新API生命周期自动打标周期配置
   *
   * @param apiLifeCycleConfig API生命周期自动打标周期配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApiLifeCycleConfig
   *
   * @author zhen.li
   * @date 2022/11/22 15:14
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public ResApiLifeCycleConfig updateResApiLifeCycleConfig(ResApiLifeCycleConfig apiLifeCycleConfig) {
    ResApiLifeCycleConfig resApiLifeCycleConfig = systemConfigService.updateByConfigBean(apiLifeCycleConfig);
    EventPublisher.publishEventAsync(resApiLifeCycleConfig);

    return resApiLifeCycleConfig;
  }

  /**
   * 将复活API打上复活标签
   *
   * @param apiLifeCycleMarkPeriod API生命周期打标周期
   *
   * @author zhen.li
   * @date 2023/1/9 11:28
   */
  public void markResApiAsRelive(Integer apiLifeCycleMarkPeriod) {
    this.baseMapper.markResApiAsRelive(apiLifeCycleMarkPeriod);
  }

  /**
   * 将活跃应用打上活跃标签
   *
   * @param apiLifeCycleMarkPeriod API生命周期打标周期
   *
   * @author zhen.li
   * @date 2022/12/20 16:07
   */
  public void markResApiAsActive(Integer apiLifeCycleMarkPeriod) {
    this.baseMapper.markResApiAsActive(apiLifeCycleMarkPeriod);
  }

  /**
   * 将疑似下线API打上疑似下线标签
   *
   * @param apiLifeCycleMarkPeriod API生命周期打标周期
   *
   * @author zhen.li
   * @date 2022/11/22 17:17
   */
  public void markResApiAsOffline(Integer apiLifeCycleMarkPeriod) {
    this.baseMapper.markResApiAsOffline(apiLifeCycleMarkPeriod);
  }

  /**
   * 统计API生命周期分布
   *
   * @param resApi 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 11:40
   */
  public ArrayList<ReportChart> getResApiLifeCycleDistribution(ResApiQuery resApi) {
    return this.baseMapper.findResApiLifeCycleDistribution(resApi);
  }

  /**
   * 统计返回类型分布
   *
   * @param resApi 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 13:37
   */
  public ArrayList<ReportChart> getResApiContentTypeDistribution(ResApiQuery resApi) {
    return this.baseMapper.findResApiContentTypeDistribution(resApi);
  }

  /**
   * 统计请求敏感数据特征分布
   *
   * @param resApi 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 13:37
   */
  public ArrayList<ReportChart> getResApiReqSensitiveDataDistribution(ResApiQuery resApi) {
    ArrayList<ReportChart> reportCharts = this.getBaseMapper().findResApiReqSensitiveDataDistribution(resApi);
    return CollectionUtil.size(reportCharts) == 1 ? CollectionUtil.newArrayList():reportCharts;
  }

  /**
   * 统计返回敏感数据特征分布
   *
   * @param resApi 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author stream.shen
   * @date 2023/6/2 10:44
   */
  public ArrayList<ReportChart> getResApiRspSensitiveDataDistribution(ResApiQuery resApi) {
    ArrayList<ReportChart> reportCharts = this.getBaseMapper().findResApiRspSensitiveDataDistribution(resApi);
    return CollectionUtil.size(reportCharts) == 1 ? CollectionUtil.newArrayList():reportCharts;
  }

  /**
   * API资源对应脆弱性风险等级分布
   *
   * @param resApi API资源查询条件对象
   *
   * @return java.util.LinkedList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author stream.shen
   * @date 2024/7/1 18:46
   */
  public LinkedList<ReportChart> riskFragilityLevelDistribution(ResApiQuery resApi) {
    return this.getBaseMapper().riskFragilityLevelDistribution(resApi);
  }

  /**
   * API资源对应脆弱性策略分布接口
   *
   * @param resApi API资源查询条件对象
   *
   * @return java.util.LinkedList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author stream.shen
   * @date 2024/7/1 18:48
   */
  public LinkedList<ReportChart> riskFragilityPolicyDistribution(ResApiQuery resApi) {
    return this.getBaseMapper().riskFragilityPolicyDistribution(resApi);
  }

  /**
   * API资源对应脆弱性风险概况分布接口
   *
   * @param resApi API资源查询条件对象
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApiRiskFragilityProfileDistributionVO
   *
   * @author stream.shen
   * @date 2024/7/11 16:59
   */
  public ResApiRiskFragilityProfileDistributionVO resApiRiskFragilityProfileDistribution(ResApiQuery resApi) {
    ResApiRiskFragilityProfileDistributionVO vo = new ResApiRiskFragilityProfileDistributionVO();

    List<String> policyLevelList = CharSequenceUtil.split(resApi.getPolicyFragilityLevel(), StringPool.COMMA, 0, true,
        true);

    LinkedList<ReportChart> all = this.riskFragilityPolicyDistribution(resApi);

    LinkedList<ReportChart> low = new LinkedList<>();
    if (policyLevelList.isEmpty() || policyLevelList.contains("1")) {
      resApi.setPolicyFragilityLevel("1");
      low = this.riskFragilityPolicyDistribution(resApi);
    }

    LinkedList<ReportChart> middle = new LinkedList<>();
    if (policyLevelList.isEmpty() || policyLevelList.contains("2")) {
      resApi.setPolicyFragilityLevel("2");
      middle = this.riskFragilityPolicyDistribution(resApi);
    }

    LinkedList<ReportChart> high = new LinkedList<>();
    if (policyLevelList.isEmpty() || policyLevelList.contains("3")) {
      resApi.setPolicyFragilityLevel("3");
      high = this.riskFragilityPolicyDistribution(resApi);
    }

    vo.setAllPolicyFragilityDistribution(all.stream().map(this::reportChartMapping).toList());
    vo.setLowLevelPolicyFragilityDistribution(low.stream().map(this::reportChartMapping).toList());
    vo.setMiddleLevelPolicyFragilityDistribution(middle.stream().map(this::reportChartMapping).toList());
    vo.setHighLevelPolicyFragilityDistribution(high.stream().map(this::reportChartMapping).toList());
    return vo;
  }

  private ResApiRiskFragilityProfileDistribution reportChartMapping(ReportChart reportChart) {
    ResApiRiskFragilityProfileDistribution distribution = new ResApiRiskFragilityProfileDistribution();
    distribution.setCount(reportChart.getValue())
        .setPolicyFragilityId(reportChart.getBusinessId())
        .setPolicyFragilityName(reportChart.getName());
    return distribution;
  }

  /**
   * 获取API部署域下拉框集合
   *
   * @param resApi 查询条件对象
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2022/11/23 21:39
   */
  public ArrayList<ResApiDestDomainSelectVO> getResApiDestDomainSelect(ResApiQuery resApi) {
    return this.baseMapper.findResApiDestDomainSelect(resApi);
  }

  /**
   * 获取API访问域下拉框集合
   *
   * @param resApi 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiSrcDomainSelectVO>
   *
   * @author zhen.li
   * @date 2023/5/22 17:04
   */
  public ArrayList<ResApiSrcDomainSelectVO> getResApiSrcDomainSelect(ResApiQuery resApi) {
    return this.baseMapper.findResApiSrcDomainSelect(resApi);
  }

  /**
   * 获取API返回类型下拉框集合
   *
   * @param resApi 查询条件对象
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2022/11/23 21:39
   */
  public ArrayList<ResApiContentTypeSelectVO> getResApiContentTypeSelect(ResApiQuery resApi) {
    return this.baseMapper.findResApiContentTypeSelect(resApi);
  }


  public void apiAutoMerge() {
    try {
      EventPublisher.publishEvent(new LogKafkaConsumerStopCommand(""));
      ApiAutoMergeJob apiAutoMergeJob = SpringUtil.getBean("apiAutoMergeJob", ApiAutoMergeJob.class);
      apiAutoMergeJob.exec();
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    } finally {
      EventPublisher.publishEvent(new LogKafkaConsumerStartCommand(""));
      kafkaSender.sendMessage(PolicyConfHandler.POLICY_CONF_TOPIC, "");
      kafkaSender.sendMessage(AccountPickHandler.ACCOUNT_PICK_TOPIC, "");
    }
  }

  /**
   * 根据API资源ID查询应用名称
   *
   * @param apiId API资源ID
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2023/9/13 15:50
   */
  public ResApiVO getAppNameByApiId(String apiId) {
    return this.baseMapper.findResApiInfoByApiId(apiId);
  }


  public ResApi getByIdWithSelectiveColumns(Long apiId, final String... columns) {
    QueryWrapper<ResApi> queryWrapper = new QueryWrapper<ResApi>()
        //columns为空的情况下，自动select全部字段
        .select(columns.length > 0, columns)
        .eq(ResApi.API_ID, apiId);

    return this.getOne(queryWrapper, false);
  }


  @Transactional // PG的流式查询要求setAutoCommit(false)
  public void listApiStreamingByApp(String appId, Consumer<ResApi> resApiConsumer) {
    this.baseMapper.listApiStreamingByApp(appId,
        resultContext -> resApiConsumer.accept(resultContext.getResultObject()));
  }

  /**
   * 获取API资源关联应用分组筛选
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO>
   *
   * @author stream.shen
   * @date 2024/8/22 17:51
   */
  public ArrayList<RelateAppGroupVO> resApiRelateAppGroup(ResApiQuery resApi) {
    return this.baseMapper.resApiRelateAppGroup(resApi);
  }

  /**
   * API资源AI解读
   *
   * @param aiInterpretation AI解读对象
   *
   * @author zhen.li
   * @date 2024/4/24 14:57
   */
  public ResApiVO aiInterpretation(ResApiAiInterpretationBO aiInterpretation) {
    // 执行API资源AI解读
    HengnaoDbConfig hengnaoDbConfig = resApiAiIdentifyHengnaoJob.getHengnaoDbConfig();
    // 如果API对接恒脑服务未启用，则直接返回异常提示
    if (StatusEnum.DISABLE.getValue().equals(hengnaoDbConfig.getHengnaoEnable())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.HENGNAO_API_CALL_FAILED,
          (Object) "API对接AI服务未启用");
    }
    List<ResApiVO> resApiList = Collections.synchronizedList(new ArrayList<>());
    List<String> apiIdList = CharSequenceUtil.split(aiInterpretation.getApiId(), ",");
    ThreadPoolExecutor executor = this.resApiAiIdentifyHengnaoJob.getThreadPoolExecutor();
    List<CompletableFuture<Void>> futureList = new ArrayList<>();
    for (String apiId : apiIdList) {
      // 判断当前API资源是否存在
      ResApi resApi = this.getById(apiId);
      if (resApi == null) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.HENGNAO_API_CALL_FAILED, (Object) "API资源不存在");
      }
      CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
        ResApiAiInterpretationBO resApiAiInterpretationBO = new ResApiAiInterpretationBO().setApiId(apiId)
            .setAuditLogId(aiInterpretation.getAuditLogId());
        ResApi aiInterpretationResult = this.resApiAiInterpretationHengnaoJob.aiInterpretation(
            resApiAiInterpretationBO);
        if (aiInterpretationResult == null) {
          return;
        }
        ResApi aiInterpretationResult2 = this.resApiAiIdentifyHengnaoJob.aiInterpretation(resApiAiInterpretationBO);
        ResApiVO resApiVO = new ResApiVO();
        BeanUtils.copyProperties(aiInterpretationResult, resApiVO);
        resApiVO.setAiInterpretationIsApi(aiInterpretationResult2.getAiInterpretationIsApi());
        resApiList.add(resApiVO);
      }, executor);
      futureList.add(future);
    }
    try {
      CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();
    } catch (Exception e) {
      List<String> expMsgList = CollUtil.toList(e.getCause().getMessage().split("\\."));
      throw ServiceExceptionUtil.buildException(ExceptionEnum.HENGNAO_API_CALL_FAILED, (Object) expMsgList.getLast());
    }

    if (CollUtil.isEmpty(resApiList)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.HENGNAO_API_CALL_FAILED,
          (Object) "没有找到满足条件的审计日志");
    }
    return resApiList.getFirst();
  }

  /**
   * 获取ai解读业务数据标签下拉框集合
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/4/29 14:12
   */
  public ArrayList<String> aiInInterpretationBusinessDataSelect(ResApiQuery resApi) {
    return this.getBaseMapper().aiInInterpretationBusinessDataSelect(resApi);
  }

  /**
   * 获取ai解读业务类型下拉框集合
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/4/29 14:12
   */
  public ArrayList<String> aiInterpretationBusinessTypeSelect(ResApiQuery resApi) {
    return this.getBaseMapper().aiInterpretationBusinessTypeSelect(resApi);
  }
}
