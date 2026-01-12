package com.dbappsecurity.aas.module.risk.behavior.service;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.LogKafkaConsumerStartCommand;
import com.dbappsecurity.aas.event.LogKafkaConsumerStopCommand;
import com.dbappsecurity.aas.event.ResApiToUrlEvent;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLogRiskBehaviorApiInfo;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.BehaviorQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.audit.log.entity.json.ApiIds2PathSegmentsConverter;
import com.dbappsecurity.aas.module.audit.log.entity.json.RiskBehaviorId2BehaviorQueryConverter;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAlarmMapper;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditMapper;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIp;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.entity.riskbehavior.HengnaoRiskTypeEnum;
import com.dbappsecurity.aas.module.hengnao.task.RiskBehaviorAiInterpretationHengnaoJob;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyIgnoreRuleConfig;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyBehaviorService;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.report.query.utils.TrendUtil;
import com.dbappsecurity.aas.module.resources.collect.api.ApiMatchService;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.entity.json.ApiPathSegmentsTypeHandler;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker.ExecutionStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ResAccountService;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.dbappsecurity.aas.module.risk.behavior.RiskBehaviorHandleEndEvent;
import com.dbappsecurity.aas.module.risk.behavior.RiskBehaviorHandleStartEvent;
import com.dbappsecurity.aas.module.risk.behavior.entity.*;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccessAppInfo.AppInfo;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoConfig;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoViewConfig;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorSystemConfig;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyBehaviorRiskTypeEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorBodyClassEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorMapper;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskBehaviorPolicyTypeAggregationVO;
import com.dbappsecurity.aas.module.sensitive.shield.service.SensitiveShieldService;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import com.dbappsecurity.aas.utils.NetIpUtil;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 行为风险表 服务类
 *
 * @author stream.shen
 * @createTime 2022/12/22 13:11:00
 */
@Slf4j
@Service
public class RiskBehaviorService extends ServiceImpl<RiskBehaviorMapper, RiskBehavior> {

  private final LogAlarmMapper logAlarmMapper;

  private final LogAuditMapper logAuditMapper;

  private final AppConfig appConfig;

  private final RiskBehaviorHandleLogService riskBehaviorHandleLogService;

  private final PolicyBehaviorService policyBehaviorService;

  private final ResAccountService resAccountService;

  private final ResAppMapper resAppMapper;

  private final ResApiService resApiService;

  private final ApiPathSegmentsTypeHandler apiPathSegmentsTypeHandler;

  private final SystemConfigService systemConfigService;

  private final ResAppMergeExecutionStatusLocker statusLocker;

  private final ApiMatchService apiMatchService;

  private final RiskBehaviorIpPortRelationService riskBehaviorIpPortRelationService;

  private final RiskBehaviorResApiRelationService riskBehaviorResApiRelationService;

  private final SensitiveShieldService sensitiveShieldService;

  private final RiskBehaviorAiInterpretationHengnaoJob riskBehaviorAiInterpretationHengnaoJob;

  ThreadPoolExecutor executor = new ThreadPoolExecutor(20, 20, 0, TimeUnit.SECONDS,
      new LinkedBlockingQueue<>(), new CustomizableThreadFactory("riskBehavior-apiList-task-thread-pool-"));

  public RiskBehaviorService(LogAlarmMapper logAlarmMapper, LogAuditMapper logAuditMapper, AppConfig appConfig,
      RiskBehaviorHandleLogService riskBehaviorHandleLogService, PolicyBehaviorService policyBehaviorService,
      ResAccountService resAccountService, ResAppMapper resAppMapper, ResApiService resApiService,
      ApiPathSegmentsTypeHandler apiPathSegmentsTypeHandler, SystemConfigService systemConfigService,
      ResAppMergeExecutionStatusLocker statusLocker, ApiMatchService apiMatchService,
      RiskBehaviorIpPortRelationService riskBehaviorIpPortRelationService,
      RiskBehaviorResApiRelationService riskBehaviorResApiRelationService,
      SensitiveShieldService sensitiveShieldService,
      RiskBehaviorAiInterpretationHengnaoJob riskBehaviorAiInterpretationHengnaoJob) {
    this.logAlarmMapper = logAlarmMapper;
    this.logAuditMapper = logAuditMapper;
    this.appConfig = appConfig;
    this.riskBehaviorHandleLogService = riskBehaviorHandleLogService;
    this.policyBehaviorService = policyBehaviorService;
    this.resAccountService = resAccountService;
    this.resAppMapper = resAppMapper;
    this.resApiService = resApiService;
    this.apiPathSegmentsTypeHandler = apiPathSegmentsTypeHandler;
    this.systemConfigService = systemConfigService;
    this.statusLocker = statusLocker;
    this.apiMatchService = apiMatchService;
    this.riskBehaviorIpPortRelationService = riskBehaviorIpPortRelationService;
    this.riskBehaviorResApiRelationService = riskBehaviorResApiRelationService;
    this.sensitiveShieldService = sensitiveShieldService;
    this.riskBehaviorAiInterpretationHengnaoJob = riskBehaviorAiInterpretationHengnaoJob;
  }

  /**
   * 修改行为风险表
   *
   * @param riskBehavior 修改行为风险表实体对象
   *
   * @return com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior
   *
   * @author stream.shen
   * @date 2022/12/22 13:11:00
   */
  @Transactional(rollbackFor = Exception.class)
  public RiskBehaviorBO updateRiskBehavior(RiskBehaviorBO riskBehavior) {
    this.updateById(riskBehavior);
    return riskBehavior;
  }

  /**
   * 查询行为风险表列表
   *
   * @param riskBehavior 行为风险表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorVO>
   *
   * @author stream.shen
   * @date 2022/12/22 13:11:00
   */
  public Pages<RiskBehaviorVO> getRiskBehaviorPages(RiskBehaviorQuery riskBehavior) {
    this.handleRiskBehaviorQuery(riskBehavior);
    Page<RiskBehaviorVO> page = this.baseMapper.findRiskBehaviorPage(riskBehavior.getPages().toMpPage(), riskBehavior);
    if (Boolean.TRUE.equals(riskBehavior.getRelatedQuery())) {
      this.handleDataFill(page.getRecords());
    }
    return Pages.fromMpPage(page);
  }

  private void handleDataFill(List<RiskBehaviorVO> riskBehaviorList) {
    for (RiskBehaviorVO riskBehaviorVO : riskBehaviorList) {
      // 数据样例：
      // confirmed|http_59.63.226.78_80|zy.nje.cn,unidentified|http_202.119.162.44_80|202.119.162.44,unidentified|http_221.231.140.212_80|www.lyangel.com,unidentified|http_45.113.20.74_80|njtech.ctld.chaoxing.com,unidentified|http_45.113.20.77_80|www.chaoxing.com
      String appInfo = riskBehaviorVO.getAppInfo();
      // 填充行为风险类型名称
      this.handlePolicyBehaviorRiskTypeName(riskBehaviorVO);
      // 判断是否有关联的访问应用信息
      if (CharSequenceUtil.isBlank(appInfo) ||
          !CharSequenceUtil.containsAny(appInfo, ResStatusEnum.PIVOTAL.getValue(), ResStatusEnum.CONFIRMED.getValue(),
              ResStatusEnum.UN_IMPORTANT.getValue(), ResStatusEnum.UNIDENTIFIED.getValue())) {
        continue;
      }
      List<RiskBehaviorAccessAppInfo> riskBehaviorAccessAppInfos = new ArrayList<>();
      for (String str : CollUtil.toList(appInfo.split(StrPool.COMMA))) {
        String[] split = str.split("\\|");
        // 当行为风险某个关联的应用已被清理，查询出的应用信息可能为空 '|'，抛弃空应用信息
        if (split.length < 3) {
          continue;
        }
        RiskBehaviorAccessAppInfo accessAppInfo = new RiskBehaviorAccessAppInfo().setAppStatus(split[0])
            .setAppInfo(CollectionUtil.newArrayList(new AppInfo(split[1],split[2])));
        riskBehaviorAccessAppInfos.add(accessAppInfo);
      }
      Map<String, RiskBehaviorAccessAppInfo> collect = riskBehaviorAccessAppInfos.stream()
          .collect(Collectors.groupingBy(RiskBehaviorAccessAppInfo::getAppStatus,HashMap::new,new GroupsCollector<>(vos->{
            if(CollectionUtil.isNotEmpty(vos)){
              RiskBehaviorAccessAppInfo riskBehaviorAccessAppInfo = new RiskBehaviorAccessAppInfo();
              riskBehaviorAccessAppInfo.setAppStatus(vos.getFirst().getAppStatus());
              riskBehaviorAccessAppInfo.setOrder(vos.getFirst().getAppStatus());
              riskBehaviorAccessAppInfo.setAppInfo(vos.stream().flatMap(el->el.getAppInfo().stream()).toList());
              return riskBehaviorAccessAppInfo;
            }else {
              return null;
            }
          })));
      StringBuilder appInfoBuilder = new StringBuilder();
      List<RiskBehaviorAccessAppInfo> appInfoList = collect.values().stream()
          .sorted(Comparator.comparingInt(RiskBehaviorAccessAppInfo::getOrder))
          .peek(el->{
        //生成excel格式应用信息
        //防止应用合并导致填充到excel的app_info字段长度超过excel单元格上限
        List<AppInfo> subAppInfos = CollectionUtil.sub(el.getAppInfo(),0,30);
        ResStatusEnum resStatusEnum = ResStatusEnum.getStatus(el.getAppStatus());
        if (null != resStatusEnum) {
          String statusName = resStatusEnum.getDesc();
          appInfoBuilder
              .append(statusName)
              .append(" ")
              .append(subAppInfos.stream().map(info->info.getAppName()+"("+info.getAppDomain()+")").collect(Collectors.joining("、")))
              .append("\n");
        }
      }).toList();
      riskBehaviorVO.setAppInfoList(appInfoList);
      riskBehaviorVO.setAppInfo(appInfoBuilder.toString());
    }
  }

  private void handleRiskBehaviorQuery(RiskBehaviorQuery query) {
    if (StrUtil.isNotBlank(query.getRiskBehaviorBodyIp())) {
      return;
    }
    if (StrUtil.isNotBlank(query.getRiskBehaviorIpExp())) {
      ArrayList<String> riskBehaviorIpSelect = this.getRiskBehaviorIpSelect(query);
      String riskBehaviorBodyIp;
      if (CollUtil.isNotEmpty(riskBehaviorIpSelect)) {
        riskBehaviorBodyIp = CollUtil.join(riskBehaviorIpSelect, StrPool.COMMA);
      } else {
        riskBehaviorBodyIp = query.getRiskBehaviorIpExp();
      }
      query.setRiskBehaviorBodyIp(riskBehaviorBodyIp);
    }
  }

  /***
   * 填充行为风险类型名称
   *
   * @param riskBehaviorVO
   * @return void
   * @throws
   * @author dylan.zhang1
   * @date 2025/10/28 10:22
  */
  private void handlePolicyBehaviorRiskTypeName(RiskBehaviorVO riskBehaviorVO){
    if (riskBehaviorVO != null && CharSequenceUtil.isNotBlank(riskBehaviorVO.getPolicyBehaviorRiskType())){
      riskBehaviorVO.setPolicyBehaviorRiskTypeName(PolicyBehaviorRiskTypeEnum.getDescByValue(riskBehaviorVO.getPolicyBehaviorRiskType()));
    }
  }

  /**
   * 获取单个行为风险表
   *
   * @param riskBehaviorId 行为风险表ID
   *
   * @return com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorVO
   *
   * @author stream.shen
   * @date 2022/12/22 13:11:00
   */
  public RiskBehaviorDetailVO getRiskBehavior(Long riskBehaviorId) {
    RiskBehaviorVO riskBehaviorVO = new RiskBehaviorVO();
    RiskBehavior riskBehavior = this.getById(riskBehaviorId);
    if (ObjectUtil.isNull(riskBehavior)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    BeanUtil.copyProperties(riskBehavior, riskBehaviorVO);
    RiskBehaviorDetailVO detailVO = new RiskBehaviorDetailVO();
    detailVO.setRiskBehaviorId(riskBehaviorVO.getRiskBehaviorId())
        .setPolicyBehaviorId(riskBehaviorVO.getPolicyBehaviorId())
        .setAlarmId(riskBehaviorVO.getAlarmId())
        .setPolicyBehaviorLevel(riskBehavior.getPolicyBehaviorLevel())
        .setPolicyBehaviorName(riskBehavior.getPolicyBehaviorName())
        .setRiskBehaviorBodyInfo(riskBehaviorVO.getRiskBehaviorBodyInfo())
        .setRiskBehaviorBodyClass(riskBehaviorVO.getRiskBehaviorBodyClass())
        .setRiskBehaviorHitNum(riskBehaviorVO.getRiskBehaviorHitNum())
        .setRiskBehaviorDataTagNum(riskBehaviorVO.getRiskBehaviorDataTagNum())
        .setRiskBehaviorReqDataTagName(riskBehavior.getRiskBehaviorReqDataTagName())
        .setRiskBehaviorRspDataTagName(riskBehavior.getRiskBehaviorRspDataTagName())
        .setRiskBehaviorCurrHandleStatus(riskBehaviorVO.getRiskBehaviorCurrHandleStatus())
        .setRiskBehaviorCurrHandleComment(riskBehaviorVO.getRiskBehaviorCurrHandleComment())
        .setRiskBehaviorCurrHandleUserId(riskBehaviorVO.getRiskBehaviorCurrHandleUserId())
        .setRiskBehaviorCurrHandleTime(riskBehaviorVO.getRiskBehaviorCurrHandleTime())
        .setIsNoMoreAlarm(riskBehaviorVO.getIsNoMoreAlarm())
        .setRiskBehaviorCurrHandleComment(riskBehaviorVO.getRiskBehaviorCurrHandleComment())
        .setRiskBehaviorCurrHandleStatus(riskBehaviorVO.getRiskBehaviorCurrHandleStatus())
        .setDiscoverTime(riskBehaviorVO.getDiscoverTime()).setLastActiveTime(riskBehaviorVO.getLastActiveTime())
        .setRiskBehaviorSipRegionName(riskBehaviorVO.getRiskBehaviorSipRegionName());

    //查询对应的告警日志信息
    AlarmLog alarmLog = new LambdaQueryChainWrapper<>(logAlarmMapper).eq(AlarmLog::getAlarmId,
        riskBehaviorVO.getAlarmId()).one();
    if (ObjectUtil.isNotNull(alarmLog)) {
      this.sensitiveShieldService.doMaskAlarmLog(alarmLog);
      detailVO.setAlarmMatchText(alarmLog.getMatchText());
      detailVO.setAuditIdAll(alarmLog.getAuditIdAll());
    }
    // 查询对应的行为策略风险类型
    if (CharSequenceUtil.isNotBlank(riskBehavior.getPolicyBehaviorId())){
      PolicyBehavior policyBehavior = policyBehaviorService.getBaseMapper().selectById(riskBehavior.getPolicyBehaviorId());
      Optional.ofNullable(policyBehavior).ifPresent(el->detailVO.setPolicyBehaviorRiskType(el.getPolicyBehaviorRiskType()));
    }

    return detailVO;
  }

  /**
   * 获取行为风险详情告警信息
   *
   * @param query	行为风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDetailVO>
   * @throws
   * @author stream.shen
   * @date 2024/5/10 15:14
   */
  public RiskBehaviorDetailVO getRiskBehaviorAlarmInfo(RiskBehaviorAnalyzeQuery query){
    String riskBehaviorId = query.getRiskBehaviorId();
    RiskBehavior riskBehavior = this.getById(riskBehaviorId);
    if (ObjectUtil.isNull(riskBehavior)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }

    RiskBehaviorDetailVO detailVO = new RiskBehaviorDetailVO();
    // 数据统计
    // 该主体共触发策略 1 次，涉及到 2 条操作日志，获取 手机号码 等共 2 个敏感数据
    long bodyTriggerNum;
    long involveAlarmNum;
    String dataTagName;
    query.setPolicyBehaviorId(riskBehavior.getPolicyBehaviorId());
    query.setRiskBehaviorBodyClass(riskBehavior.getRiskBehaviorBodyClass());
    query.setRiskBehaviorBodyInfoConfig(
        JSONObject.parseObject(riskBehavior.getRiskBehaviorBodyInfo(), RiskBehaviorBodyInfoConfig.class));
    query.getRiskBehaviorBodyInfoConfig().generateApiPathQueryCondition();
    involveAlarmNum = logAlarmMapper.riskBehaviorAnalyzeAuditIdNum(query);
    bodyTriggerNum = riskBehavior.getRiskBehaviorHitNum();

    Set<String> dataTagNameSet = new HashSet<>();
    dataTagNameSet.addAll(
        CharSequenceUtil.split(riskBehavior.getRiskBehaviorReqDataTagName(), StringPool.COMMA, 0, true, true));
    dataTagNameSet.addAll(
        CharSequenceUtil.split(riskBehavior.getRiskBehaviorRspDataTagName(), StringPool.COMMA, 0, true, true));
    dataTagName = CollectionUtil.join(dataTagNameSet, "、");

    detailVO.setBodyTriggerNum(bodyTriggerNum).setInvolveAlarmNum(involveAlarmNum).setDataTagName(dataTagName)
        .setRiskBehaviorDataTagNum(riskBehavior.getRiskBehaviorDataTagNum());
    return detailVO;
  }

  /**
   * 获取行为风险处置记录
   *
   * @param riskBehaviorId	行为风险表ID
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleLogVO>
   * @throws
   * @author stream.shen
   * @date 2024/5/10 15:07
   */
  public ArrayList<RiskBehaviorHandleLogVO> getRiskBehaviorHandleLog(Long riskBehaviorId){
    return CollectionUtil.newArrayList(riskBehaviorHandleLogService.getBaseMapper()
        .findRiskFragilityHandleLogList(riskBehaviorId));
  }

  /**
   * 批量处置行为风险
   * <br>
   * <ul>
   *   <li>1.修改行为风险表等当前处置信息。</li>
   *   <li>2.新增行为风险记录信息到行为风险记录表。</li>
   *   <li>3.当行为风险处理状态为 已排除 时，判断是否不再告警，对当前行为风险对应的行为风险策略添加例外规则。</li>
   * </ul>
   *
   * @return java.util.ArrayList < java.lang.String>
   *
   * @author stream.shen
   * @date 2022/12/26 15:14
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<String> batchHandle(RiskBehaviorBO riskBehavior) {
    List<RiskBehavior> riskBehaviorList = new ArrayList<>();

    statusLocker.setLock(ExecutionStatusEnum.RISK_BEHAVIOR_BATCH_HANDLE);
    try {
      EventPublisher.publishEvent(new LogKafkaConsumerStopCommand(riskBehavior));
      EventPublisher.publishEvent(new RiskBehaviorHandleStartEvent(riskBehavior));
      riskBehaviorList = getRiskBehaviors(riskBehavior);
      if (CollectionUtil.isEmpty(riskBehaviorList)) {
        log.warn("入参条件riskBehaviorId-{}在数据库中查询不到对应行为风险，忽略当前请求。",
            riskBehavior.getRiskBehaviorId());
        return new ArrayList();
      }
      List<RiskBehaviorHandleLog> riskBehaviorHandleLogList = new ArrayList<>(riskBehaviorList.size());
      RiskBehaviorHandleStatusEnum handleStatus = riskBehavior.getRiskBehaviorHandleStatus();
      LocalDateTime handleTime = LocalDateTime.now();
      String handleComment = riskBehavior.getRiskBehaviorHandleComment();
      String handleUserId = riskBehavior.getRiskBehaviorHandleUserId();
      for (RiskBehavior behavior : riskBehaviorList) {
        behavior.setRiskBehaviorCurrHandleStatus(handleStatus).setRiskBehaviorCurrHandleTime(handleTime)
            .setRiskBehaviorCurrHandleComment(handleComment).setRiskBehaviorCurrHandleUserId(handleUserId)
            .setIsNoMoreAlarm(riskBehavior.getRiskBehaviorIsNotAlarm());
        RiskBehaviorHandleLog handleLog = new RiskBehaviorHandleLog().setRiskBehaviorId(behavior.getRiskBehaviorId())
            .setRiskBehaviorHandleStatus(handleStatus).setRiskBehaviorHandleTime(handleTime)
            .setRiskBehaviorHandleComment(handleComment).setRiskBehaviorHandleUserId(handleUserId);
        riskBehaviorHandleLogList.add(handleLog);
      }
      //批量修改当前行为风险
      this.updateBatchById(riskBehaviorList);
      //批量新增当前行为风险处置记录
      this.riskBehaviorHandleLogService.saveBatch(riskBehaviorHandleLogList);
      //不再告警，更新例外规则
      if (RiskBehaviorHandleStatusEnum.EXCLUDED.equals(riskBehavior.getRiskBehaviorHandleStatus())) {
        log.debug("更新例外规则");
        updateBatchPolicyBehaviorIgnoreRule(riskBehaviorList);
      }
    } catch (Exception e) {
      log.warn("行为风险批量处理失败", e);
    } finally {
      //发布合并结束事件
      EventPublisher.publishEvent(new RiskBehaviorHandleEndEvent(riskBehavior));
      EventPublisher.publishEvent(new LogKafkaConsumerStartCommand(riskBehavior));
      EventPublisher.publishEventAsync(new RiskBehaviorUpdateEvent(riskBehaviorList.stream().map(RiskBehavior::getRiskBehaviorId).toList()));
      statusLocker.releaseLock(ExecutionStatusEnum.RISK_BEHAVIOR_BATCH_HANDLE);
    }

    return riskBehaviorList.stream().map(RiskBehavior::getRiskBehaviorId)
        .collect(Collectors.toCollection(ArrayList::new));
  }

  /**
   * 行为风险不再告警
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2022/12/29 10:45
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<String> notAlarm(RiskBehavior riskBehavior) {
    List<RiskBehavior> riskBehaviorList = getRiskBehaviors(riskBehavior);
    if (CollectionUtil.isEmpty(riskBehaviorList)) {
      log.warn("入参条件riskBehaviorId-{}在数据库中查询不到对应行为风险，忽略当前请求。",
          riskBehavior.getRiskBehaviorId());
      return new ArrayList();
    }
    //修改行为风险为不再告警
    Wrapper<RiskBehavior> updateWrapper = new LambdaUpdateChainWrapper<>(this.getBaseMapper()).in(
        RiskBehavior::getRiskBehaviorId,
        riskBehaviorList.stream().map(RiskBehavior::getRiskBehaviorId).collect(Collectors.toList())).getWrapper();
    this.update(new RiskBehavior().setIsNoMoreAlarm(YesNoEnum.YES), updateWrapper);
    //更新例外规则
    updateBatchPolicyBehaviorIgnoreRule(riskBehaviorList);
    return riskBehaviorList.stream().map(RiskBehavior::getRiskBehaviorId)
        .collect(Collectors.toCollection(ArrayList::new));
  }

  /**
   * 导出行为风险
   *
   * @return com.alibaba.fastjson.JSONObject
   *
   * @author stream.shen
   * @date 2022/12/26 16:08
   */
  public JSONObject exportRiskBehavior(RiskBehaviorQuery riskBehaviorQuery) {
    String exportTemplatePath;
    String exportResultPath = "";

    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateRiskBehaviorName();
      exportResultPath =
          appConfig.getExcelExportDir() + "行为风险清单" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS")
              + ".xlsx";
      //输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出行为风险的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出行为风险的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      //查询数据库数据
      riskBehaviorQuery.getPages().setCurrentPage(-1L).setPageSize(-1L);
      this.handleRiskBehaviorQuery(riskBehaviorQuery);
      Page<RiskBehaviorVO> page = this.baseMapper.findRiskBehaviorPage(riskBehaviorQuery.getPages().toMpPage(), riskBehaviorQuery);
      this.handleDataFill(page.getRecords());
      EasyExcel.write(exportResultPath).withTemplate(exportTemplatePath).sheet(0, "行为风险清单")
          .doFill(page.getRecords());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出行为风险Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

  /**
   * 行为风险用户行为画像趋势图(风险性分析)
   *
   * <br>
   * 统计最近三十天告警日志
   *
   * @return com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAnalyzeUserPortraitTrendVO
   *
   * @author stream.shen
   * @date 2022/12/27 19:18
   */
  public RiskBehaviorAnalyzeUserPortraitTrendVO riskBehaviorAnalyzeUserPortraitTrend(RiskBehaviorAnalyzeQuery query) {
    RiskBehaviorSystemConfig riskBehaviorSystemConfig = this.getRiskBehaviorSystemConfig();
    // 行为风险用户画像分析周期
    Integer riskBehaviorUserPortraitAnalysisPeriod = riskBehaviorSystemConfig.getRiskBehaviorUserPortraitAnalysisPeriod();
    if (ObjectUtil.isAllEmpty(query.getStartTime(), query.getEndTime())) {
      //生成当前时间向前推30天的时间范围
      Calendar calendar = Calendar.getInstance();
      calendar.setTime(new Date());
      query.setEndTime(calendar.getTimeInMillis() * 1000L + 999L);
      // 为了提升查询性能,把时间范围改成默认查询1天
      calendar.add(Calendar.DATE, -riskBehaviorUserPortraitAnalysisPeriod);
      query.setStartTime(calendar.getTimeInMillis() * 1000L);
    }

    long startSecond = query.getStartTime() / 1000_000L;
    long endSecond = query.getEndTime() / 1000_000L;
    long timeDifferenceSecond = endSecond - startSecond;
    String timeInterval = TrendUtil.getTimeInterval(timeDifferenceSecond);
    String interval = TrendUtil.generateIntervalXUnit(timeInterval);

    RiskBehaviorAnalyzeUserPortraitTrendVO trendVO = new RiskBehaviorAnalyzeUserPortraitTrendVO();
    CompletableFuture<List<TrendVO>> downloadFileNumCompletableFuture = CompletableFuture.supplyAsync(() -> {
      ArrayList<TrendVO> trendVOS = logAuditMapper.riskBehaviorUserPortraitDownloadFileNumTrendList(interval,
          query);
      return TrendUtil.buildTrend(startSecond, endSecond, timeInterval, trendVOS,
          TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
    });
    CompletableFuture<List<TrendVO>> uploadFileNumCompletableFuture = CompletableFuture.supplyAsync(() -> {
      ArrayList<TrendVO> trendVOS = logAuditMapper.riskBehaviorUserPortraitUploadFileNumTrendList(interval, query);
      return TrendUtil.buildTrend(startSecond, endSecond, timeInterval, trendVOS,
          TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
    });
    CompletableFuture<List<TrendVO>> visitNumCompletableFuture = CompletableFuture.supplyAsync(() -> {
      ArrayList<TrendVO> trendVOS = logAuditMapper.riskBehaviorUserPortraitVisitNumTrendList(interval, query);
      return TrendUtil.buildTrend(startSecond, endSecond, timeInterval, trendVOS,
          TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
    });
    CompletableFuture<List<TrendVO>> dataTagNumCompletableFuture = CompletableFuture.supplyAsync(()->{
      ArrayList<TrendVO> trendVOS = logAuditMapper.riskBehaviorUserPortraitDataTagNumList(interval, query);
      return TrendUtil.buildTrend(startSecond, endSecond, timeInterval, trendVOS,
          TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
    });

    List<TrendVO> downloadFileNumTrendListReturn = null;
    try {
      downloadFileNumTrendListReturn = downloadFileNumCompletableFuture.get(10, TimeUnit.MINUTES);
    } catch (Exception e) {
      log.error("行为风险用户行为画像趋势图(风险性分析)查询文件下载量趋势图异常：{}", e.getMessage(), e);
      downloadFileNumTrendListReturn = CollectionUtil.empty(List.class);
    } finally {
      trendVO.setRiskBehaviorUserPortraitDownloadFileNumTrendList(downloadFileNumTrendListReturn);
    }

    List<TrendVO> uploadFileNumTrendListReturn = null;
    try {
      uploadFileNumTrendListReturn = uploadFileNumCompletableFuture.get(10, TimeUnit.MINUTES);
    } catch (Exception e) {
      log.error("行为风险用户行为画像趋势图(风险性分析)查询文件上传量趋势图异常：{}", e.getMessage(), e);
      uploadFileNumTrendListReturn = CollectionUtil.empty(List.class);
    } finally {
      trendVO.setRiskBehaviorUserPortraitUploadFileNumTrendList(uploadFileNumTrendListReturn);
    }

    List<TrendVO> visitNumTrendListReturn = null;
    try {
      visitNumTrendListReturn = visitNumCompletableFuture.get(10, TimeUnit.MINUTES);
    } catch (Exception e) {
      log.error("行为风险用户行为画像趋势图(风险性分析)查询用户访问量趋势图异常：{}", e.getMessage(), e);
      visitNumTrendListReturn = CollectionUtil.empty(List.class);
    } finally {
      trendVO.setRiskBehaviorUserPortraitVisitNumTrendList(visitNumTrendListReturn);
    }

    List<TrendVO> dataTagNumTrendListReturn = null;
    try {
      //行为风险用户画像数据量趋势集合
      dataTagNumTrendListReturn = dataTagNumCompletableFuture.get(10, TimeUnit.MINUTES);
    } catch (Exception e) {
      log.error("行为风险用户行为画像趋势图(风险性分析)查询数据量趋势图异常：{}", e.getMessage(), e);
      dataTagNumTrendListReturn = CollectionUtil.empty(List.class);
    } finally {
      trendVO.setRiskBehaviorUserPortraitDataTagNumTrendList(dataTagNumTrendListReturn);
    }

    return trendVO;
  }

  /**
   * 行为风险应用访问分布(风险性分析)
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAppDistributionVO>
   *
   * @author stream.shen
   * @date 2022/12/27 21:06
   */
  public ArrayList<RiskBehaviorAppDistributionVO> riskBehaviorAnalyzeAppDistribution(RiskBehaviorAnalyzeQuery query) {
    return this.logAuditMapper.findRiskBehaviorAppDistributionList(query);
  }

  /**
   * 行为风险访问Ip/Account分布(风险性分析)
   *
   * @return com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAnalyzeIpAccountDistributionVO
   *
   * @author stream.shen
   * @date 2023/3/14 15:10
   */
  public RiskBehaviorAnalyzeIpAccountDistributionVO riskBehaviorAnalyzeIpAccountDistribution(
      RiskBehaviorAnalyzeQuery query) {
    RiskBehaviorAnalyzeIpAccountDistributionVO vo = new RiskBehaviorAnalyzeIpAccountDistributionVO();
    RiskBehavior riskBehavior = this.getById(query.getRiskBehaviorId());
    RiskBehaviorBodyClassEnum classEnum;
    if (ObjectUtil.isNotNull(riskBehavior)) {
      //判断查询Ip分布还是账号分布
      if (RiskBehaviorBodyClassEnum.IP.equals(riskBehavior.getRiskBehaviorBodyClass())) {
        classEnum = RiskBehaviorBodyClassEnum.ACCOUNT;
      } else if (RiskBehaviorBodyClassEnum.ACCOUNT.equals(riskBehavior.getRiskBehaviorBodyClass())) {
        classEnum = RiskBehaviorBodyClassEnum.IP;
      } else {
        PolicyBehavior policyBehavior = this.policyBehaviorService.getById(riskBehavior.getPolicyBehaviorId());
        if (ObjectUtil.isNotNull(policyBehavior)) {
          if (CharSequenceUtil.containsAny(policyBehavior.getPolicyBehaviorCheckRule(), "ruleBehaviorLoginAccount")) {
            classEnum = RiskBehaviorBodyClassEnum.ACCOUNT;
          } else {
            classEnum = RiskBehaviorBodyClassEnum.IP;
          }
        } else {
          classEnum = RiskBehaviorBodyClassEnum.IP;
        }
      }
      vo.setRiskBehaviorAccountDistributions(CollectionUtil.empty(List.class));
      vo.setRiskBehaviorIpDistributions(CollectionUtil.empty(List.class));
      if (RiskBehaviorBodyClassEnum.IP.equals(classEnum)) {
        List<RiskBehaviorIpDistributionVO> vosList = this.logAuditMapper.riskBehaviorAnalyzeIpDistribution(query);
        vo.setRiskBehaviorIpDistributions(vosList);
      } else {
        List<RiskBehaviorAccountDistributionVO> vosList = this.logAuditMapper.riskBehaviorAnalyzeAccountDistribution(
            query);
        vo.setRiskBehaviorAccountDistributions(vosList);
      }
      vo.setRiskBehaviorDistributionClass(classEnum);
    }
    return vo;
  }

  /**
   * 行为风险访问UA集合 用于恒脑研判 从审计日志中查询，保证有数据
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorUADistributionVO>
   *
   * @author stream.shen
   * @date 2022/12/28 19:35
   */
  public ArrayList<RiskBehaviorUADistributionVO> riskBehaviorAnalyzeUserAgentDistributionForHengnao(
      RiskBehaviorAnalyzeQuery query) {
    RiskBehavior riskBehavior = this.getById(query.getRiskBehaviorId());
    if (ObjectUtil.isNotNull(riskBehavior)) {
      query.setPolicyBehaviorId(riskBehavior.getPolicyBehaviorId());
      query.setRiskBehaviorBodyClass(riskBehavior.getRiskBehaviorBodyClass());
      query.setRiskBehaviorBodyInfoConfig(
          JSONObject.parseObject(riskBehavior.getRiskBehaviorBodyInfo(), RiskBehaviorBodyInfoConfig.class));
      List<RiskBehaviorUADistributionVO> vosList = this.logAuditMapper.riskBehaviorAnalyzeUserAgentDistributionForHengnao(query);
      return CollectionUtil.newArrayList(vosList);
    }
    return CollectionUtil.newArrayList();
  }

  /**
   * 行为风险访问UA分布(风险性分析) 从统计报表中查询，有延迟
   *
   * @param query 行为风险性分析查询类
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorUADistributionVO>
   *
   * @author zhen.li
   * @date 2025/12/26 15:12
  */
  public ArrayList<RiskBehaviorUADistributionVO> riskBehaviorAnalyzeUserAgentDistribution(
      RiskBehaviorAnalyzeQuery query) {
    List<RiskBehaviorUADistributionVO> vosList = this.logAuditMapper.riskBehaviorAnalyzeUserAgentDistribution(query);
    return CollectionUtil.newArrayList(vosList);
  }

  /**
   * 获取行为风险系统配置
   *
   * @return com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorSystemConfig
   * @author zhen.li
   * @date 2024/9/27 11:10
  */
  private RiskBehaviorSystemConfig getRiskBehaviorSystemConfig() {
    return systemConfigService.getConfigBean(RiskBehaviorSystemConfig.class);
  }

  /**
   * 行为风险访问api分布(风险性分析)
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorApiDistributionVO>
   *
   * @author stream.shen
   * @date 2023/4/3 13:51
   */
  public ArrayList<RiskBehaviorApiDistributionVO> riskBehaviorAnalyzeApiDistribution(RiskBehaviorAnalyzeQuery query) {
    return this.logAuditMapper.riskBehaviorAnalyzeApiDistribution(query);
  }

  /**
   * 行为风险访问账号分布(行为风险清单)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < *
      * com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/28 14:27
   */
  public ArrayList<RiskBehaviorAccountDistributionVO> riskBehaviorAccountDistribution(RiskBehaviorQuery query) {
    this.handleRiskBehaviorQuery(query);
    return this.getBaseMapper().riskBehaviorAccountDistribution(query);
  }

  /**
   * 行为风险访问IP分布(行为风险清单)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < *
      * com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/28 14:49
   */
  public ArrayList<RiskBehaviorIpDistributionVO> riskBehaviorIpDistribution(RiskBehaviorQuery query) {
    this.handleRiskBehaviorQuery(query);
    return this.getBaseMapper().riskBehaviorIpDistribution(query);
  }

  /**
   * 行为风险策略分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyDistributionVO>
   *
   * @author stream.shen
   * @date 2022/12/28 15:13
   */
  public ArrayList<RiskBehaviorPolicyDistributionVO> riskBehaviorPolicyDistribution(RiskBehaviorQuery query) {
    this.handleRiskBehaviorQuery(query);
    return this.getBaseMapper().riskBehaviorPolicyDistribution(query);
  }

  /**
   * 行为风险等级分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorLevelDistributionVO>
   *
   * @author stream.shen
   * @date 2022/12/28 15:25
   */
  public ArrayList<RiskBehaviorLevelDistributionVO> riskBehaviorLevelDistribution(RiskBehaviorQuery query) {
    this.handleRiskBehaviorQuery(query);
    return this.getBaseMapper().riskBehaviorLevelDistribution(query);
  }

  /**
   * 行为风险等级分组筛选
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorLevelDistributionVO>
   *
   * @author stream.shen
   * @date 2022/12/29 9:55
   */
  public ArrayList<RiskBehaviorLevelDistributionVO> riskBehaviorLevelGroup(RiskBehaviorQuery query) {
    this.handleRiskBehaviorQuery(query);
    return this.getBaseMapper().riskBehaviorLevelGroup(query);
  }

  /**
   * 行为风险处置状态分组筛选
   *
   * @return java.util.ArrayList<RiskBehaviorHandleStatusDistributionVO>
   *
   * @author stream.shen
   * @date 2023/2/17 15:48
   */
  public ArrayList<RiskBehaviorHandleStatusDistributionVO> riskBehaviorHandleStatusGroup(RiskBehaviorQuery query) {
    this.handleRiskBehaviorQuery(query);
    return this.getBaseMapper().riskBehaviorHandleStatusGroup(query);
  }

  /**
   * 风险行为策略分组筛选
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < *
      * com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/29 10:13
   */
  public ArrayList<RiskBehaviorPolicyDistributionVO> riskBehaviorPolicyGroup(RiskBehaviorQuery query) {
    this.handleRiskBehaviorQuery(query);
    return this.getBaseMapper().riskBehaviorPolicyGroup(query);
  }

  public RiskBehavior getRiskBehaviorByBodyInfoAndPolicyId(AlarmLogEvent alarmLogEvent) {
    //同一个主体(ip和account)和行为策略做唯一索引
    return new LambdaQueryChainWrapper<>(this.getBaseMapper()).eq(RiskBehavior::getRiskBehaviorBodyInfo,
            alarmLogEvent.getRiskBehaviorBodyInfo().toString())
        .eq(RiskBehavior::getPolicyBehaviorId, alarmLogEvent.getPolicyId()).one();
  }

  @Transactional
  public void deleteValueFromPolicyBehaviorIgnoreRule(String policyId, PolicyIgnoreRuleClassEnum ignoreRuleClassEnum,
      String value) {
    PolicyBehavior policyBehavior = this.policyBehaviorService.getBaseMapper().selectById(policyId);
    if (ObjectUtil.isNull(policyBehavior)) {
      log.warn("当前入参policyId-{}在数据库中查询不到数据，忽略后续步骤。", policyId);
      return;
    }
    List<PolicyIgnoreRuleConfig> ignoreRuleConfigList = JSONArray.parseArray(
        policyBehavior.getPolicyBehaviorIgnoreRule(), PolicyIgnoreRuleConfig.class);
    if (CollectionUtil.isEmpty(ignoreRuleConfigList)) {
      log.debug("当前策略对应例外规则为空，忽略后续步骤");
      return;
    }
    ignoreRuleConfigList.forEach(v -> {
      if (ignoreRuleClassEnum.equals(v.getIgnoreRuleClass())) {
        CollectionUtil.removeAny(v.getIgnoreValueList(), value);
      }
    });
    //过滤掉空的配置项
    List<PolicyIgnoreRuleConfig> withEmptyList = ignoreRuleConfigList.stream()
        .filter(el -> CollectionUtil.isNotEmpty(el.getIgnoreValueList())).collect(Collectors.toList());
    policyBehavior.setPolicyBehaviorIgnoreRule(JSONUtil.toJsonStr(withEmptyList));
    this.policyBehaviorService.getBaseMapper().updateById(policyBehavior);
  }


  /**
   * 获取行为风险请求数据标签下拉选择器
   *
   * @param query 行为风险表查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDataTagNameSelectVO>
   *
   * @author stream.shen
   * @date 2023/5/26 15:26
   */
  public ArrayList<RiskBehaviorDataTagNameSelectVO> getRiskBehaviorReqDataTagNameSelect(RiskBehaviorQuery query) {
    this.handleRiskBehaviorQuery(query);
    return this.baseMapper.findRiskBehaviorReqDataTagNameSelect(query);
  }

  /**
   * 获取行为风险返回数据标签下拉选择器
   *
   * @param query 行为风险表查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDataTagNameSelectVO>
   *
   * @author stream.shen
   * @date 2023/5/26 15:26
   */
  public ArrayList<RiskBehaviorDataTagNameSelectVO> getRiskBehaviorRspDataTagNameSelect(RiskBehaviorQuery query) {
    this.handleRiskBehaviorQuery(query);
    return this.baseMapper.findRiskBehaviorRspDataTagNameSelect(query);
  }

  /**
   * 行为风险清单IP下拉列表查询
   *
   * @param query 行为风险表查询条件对象
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2023/2/1 14:57
   */
  public ArrayList<String> getRiskBehaviorIpSelect(RiskBehaviorQuery query) {
    ArrayList<String> riskBehaviorIpSelect = this.baseMapper.findRiskBehaviorIpSelect(query);
    if (CharSequenceUtil.isNotBlank(query.getRiskBehaviorIpExp())) {
      riskBehaviorIpSelect = (ArrayList<String>) riskBehaviorIpSelect.stream()
          .filter(el -> el.contains(query.getRiskBehaviorIpExp())
              || NetIpUtil.isMatch(el, query.getRiskBehaviorIpExp())).collect(Collectors.toList());
    }
    return riskBehaviorIpSelect;
  }

  /**
   * 行为风险清单account下拉列表查询
   *
   * @param query 行为风险表查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountSelectVO>
   *
   * @author stream.shen
   * @date 2023/2/1 15:06
   */
  public ArrayList<RiskBehaviorAccountSelectVO> getRiskBehaviorAccountSelect(RiskBehaviorQuery query) {
    this.handleRiskBehaviorQuery(query);
    return this.baseMapper.findRiskBehaviorAccountSelect(query);
  }

  private List<RiskBehavior> getRiskBehaviors(RiskBehavior riskBehavior) {
    List<String> riskBehaviorIdList = CharSequenceUtil.split(riskBehavior.getRiskBehaviorId(), StringPool.COMMA, 0,
        true, true);
    return new LambdaQueryChainWrapper<>(this.getBaseMapper()).in(RiskBehavior::getRiskBehaviorId, riskBehaviorIdList)
        .list();
  }

  /**
   * 批量更新行为风险对应策略的例外规则
   *
   * @param riskBehaviorList 行为风险集合
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/1/4 18:39
   */
  public void updateBatchPolicyBehaviorIgnoreRule(List<RiskBehavior> riskBehaviorList) {
    List<String> policyBehaviorIdList = riskBehaviorList.stream().map(RiskBehavior::getPolicyBehaviorId)
        .filter(StrUtil::isNotBlank).collect(Collectors.toList());
    List<PolicyBehavior> policyBehaviorList = new LambdaQueryChainWrapper<>(
        this.policyBehaviorService.getBaseMapper()).in(PolicyBehavior::getPolicyBehaviorId, policyBehaviorIdList)
        .list();
    Map<String, PolicyBehavior> policyBehaviorMap = policyBehaviorList.stream()
        .collect(Collectors.toMap(PolicyBehavior::getPolicyBehaviorId, el -> el, (t1, t2) -> {
          log.warn("根据policyBehaviorId作为key构建map时出现key重复，丢弃数据：{}", t2);
          return t1;
        }));
    for (RiskBehavior behavior : riskBehaviorList) {
      try {
        PolicyBehavior policyBehavior = policyBehaviorMap.get(behavior.getPolicyBehaviorId());
        if (ObjectUtil.isNotNull(policyBehavior)) {
          String policyBehaviorIgnoreRuleStr = policyBehavior.getPolicyBehaviorIgnoreRule();
          List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigList = JSONObject.parseArray(policyBehaviorIgnoreRuleStr,
              PolicyIgnoreRuleConfig.class);
          RiskBehaviorBodyInfoConfig behaviorBodyInfoConfig = JSONObject.parseObject(behavior.getRiskBehaviorBodyInfo(),
              RiskBehaviorBodyInfoConfig.class);
          if (RiskBehaviorBodyClassEnum.IP.equals(behavior.getRiskBehaviorBodyClass())) {
            policyIgnoreRuleConfigList.stream().filter(
                el -> SourceEnum.SYSTEM.equals(el.getIgnoreRuleSource()) && PolicyIgnoreRuleClassEnum.IP.equals(
                    el.getIgnoreRuleClass())).findAny().ifPresentOrElse(policyIgnoreRuleConfig -> {
              Set<String> ignoreValueSet = CollectionUtil.newHashSet(policyIgnoreRuleConfig.getIgnoreValueList());
              ignoreValueSet.add(behaviorBodyInfoConfig.getIp());
              policyIgnoreRuleConfig.setIgnoreValueList(CollectionUtil.newArrayList(ignoreValueSet));
            }, () -> {
              PolicyIgnoreRuleConfig policyIgnoreRuleConfig = new PolicyIgnoreRuleConfig();
              policyIgnoreRuleConfig.setIgnoreRuleSource(SourceEnum.SYSTEM);
              policyIgnoreRuleConfig.setIgnoreRuleClass(PolicyIgnoreRuleClassEnum.IP);
              policyIgnoreRuleConfig.setIgnoreValueList(CollectionUtil.newArrayList(behaviorBodyInfoConfig.getIp()));
              policyIgnoreRuleConfigList.add(policyIgnoreRuleConfig);
            });
          } else {
            RiskBehaviorBodyInfoViewConfig viewConfig = resAccountService.getRiskBehaviorBodyInfoViewConfig(
                behaviorBodyInfoConfig);
            policyIgnoreRuleConfigList.stream().filter(
                el -> SourceEnum.SYSTEM.equals(el.getIgnoreRuleSource()) && PolicyIgnoreRuleClassEnum.ACCOUNT.equals(
                    el.getIgnoreRuleClass())).findAny().ifPresentOrElse(policyIgnoreRuleConfig -> {
              Set<String> ignoreValueSet = CollectionUtil.newHashSet(policyIgnoreRuleConfig.getIgnoreValueList());
              ignoreValueSet.add(viewConfig.getAccountId());
              policyIgnoreRuleConfig.setIgnoreValueList(CollectionUtil.newArrayList(ignoreValueSet));
            }, () -> {
              PolicyIgnoreRuleConfig policyIgnoreRuleConfig = new PolicyIgnoreRuleConfig();
              policyIgnoreRuleConfig.setIgnoreRuleSource(SourceEnum.SYSTEM);
              policyIgnoreRuleConfig.setIgnoreRuleClass(PolicyIgnoreRuleClassEnum.ACCOUNT);
              policyIgnoreRuleConfig.setIgnoreValueList(CollectionUtil.newArrayList(viewConfig.getAccountId()));
              policyIgnoreRuleConfigList.add(policyIgnoreRuleConfig);
            });
          }
          policyBehavior.setPolicyBehaviorIgnoreRule(JSONUtil.toJsonStr(policyIgnoreRuleConfigList));
        } else {
          log.error(
              "{}查询不到对应的行为策略信息，忽略当前行为风险：riskBehaviorId-{}，riskBehaviorBody-{}，riskBehaviorClass-{}",
              behavior.getPolicyBehaviorId(), behavior.getRiskBehaviorId(), behavior.getRiskBehaviorBodyInfo(),
              behavior.getRiskBehaviorBodyClass());
        }
      } catch (Exception e) {
        log.error("行为风险策略添加例外规则异常，忽略当前数据，行为风险数据为：{}", behavior);
      }
    }
    policyBehaviorService.updateBatchById(policyBehaviorMap.values());
  }

  public List<TrendVO> riskBehaviorUserPortraitDataTagNumTrendListWithMap(List<AlarmLog> alarmLogList, long startTime,
      long endTime, String interval) {
    List<TrendVO> groupList = new ArrayList<>();
    //集合遍历指针标识
    int recordPointer = 0;
    //当前时间片终点
    long thisPeriodLimit;
    for (long time = startTime; time < endTime; time = thisPeriodLimit) {
      Map<String, Set<String>> map = new HashMap<>();
      thisPeriodLimit = TrendUtil.getNextTimePoint(time, interval);
      //从指针位置开始,遍历原始结果集(原始结果集只进行一次遍历,因此必须要求是时间递增有序的)
      for (int recordIndex = recordPointer; recordIndex < alarmLogList.size(); ++recordIndex) {
        AlarmLog alarmLog = alarmLogList.get(recordIndex);
        if (alarmLog == null) {
          continue;
        }
        //此条原始结果集的记录时间
        long basicRecordTime = alarmLog.getEventTime() / 1000000L;
        if (basicRecordTime < thisPeriodLimit) {
          try {
            Map<String, List<String>> map1 = JSONObject.parseObject(alarmLog.getExt7(), Map.class);
            for (Entry<String, List<String>> entry : map1.entrySet()) {
              map.put(entry.getKey(), CollectionUtil.unionDistinct(map.get(entry.getKey()), entry.getValue()));
            }
          } catch (Exception e) {
            log.error("解析异常，原始解析数据为:{}", alarmLog.getExt7(), e);
          } finally {
            ++recordPointer;
          }
        } else {
          break;
        }
      }
      //构建当前时间区间的统计结果
      TrendVO trendVO = new TrendVO(time, map.values().stream().mapToLong(CollectionUtil::size).sum());
      //记录下统计结果
      groupList.add(trendVO);
    }
    return groupList;
  }

  /**
   * 二次封装链路图(风险性分析)
   *
   * @return java.util.ArrayList<java.util.ArrayList < *
      * com.dbappsecurity.aas.module.risk.behavior.entity.SecondaryPackagingVO>>
   *
   * @author stream.shen
   * @date 2023/4/12 16:23
   */
  public ArrayList<SecondaryPackagingRelation> riskBehaviorAnalyzeSecondaryPackaging(RiskBehaviorAnalyzeQuery query) {
    //判断行为风险是否存在
    RiskBehavior riskBehavior = this.getById(query.getRiskBehaviorId());
    if (ObjectUtil.isNull(riskBehavior)) {
      log.info("根据查询条件-{}，查询不到对应的行为风险", query.getRiskBehaviorId());
      return new ArrayList<>();
    } else {
      log.debug("根据查询条件-{}，查询到对应的行为风险-{}", query.getRiskBehaviorId(), riskBehavior);
    }
    //查询行为风险对应的所有告警日志中的auditIdAll
    query.setPolicyBehaviorId(riskBehavior.getPolicyBehaviorId());
    query.setRiskBehaviorBodyClass(riskBehavior.getRiskBehaviorBodyClass());
    query.setRiskBehaviorBodyInfoConfig(
        JSONObject.parseObject(riskBehavior.getRiskBehaviorBodyInfo(), RiskBehaviorBodyInfoConfig.class));
    List<SecondaryPackagingVO> secondaryPackagingVOList = this.logAuditMapper.getSecondaryPackagingVOList(query);
    if(CollectionUtil.isEmpty(secondaryPackagingVOList)){
      return new ArrayList<>();
    }
    Map<String,List<SecondaryPackagingVO>> secondaryPackagingVOMap = new ConcurrentHashMap<>();
    Map<String,Integer> secondaryPackagingVOCountMap = new ConcurrentHashMap<>();

    List<CompletableFuture<Void>> futures = CollectionUtil.split(secondaryPackagingVOList,1000).stream().map(el->
      CompletableFuture.runAsync(()->{
        for (SecondaryPackagingVO packagingVO : el) {
          secondaryPackagingVOMap.compute(packagingVO.getSecondaryPackingKey(),(string, secondaryPackagingVOS) -> {
            if(secondaryPackagingVOS == null){
              return CollectionUtil.newArrayList(packagingVO);
            }else {
              secondaryPackagingVOS.add(packagingVO);
              return secondaryPackagingVOS;
            }
          });
          secondaryPackagingVOCountMap.compute(packagingVO.getSecondaryPackingKey(),(string, integer) -> {
            if(integer == null){
              return 1;
            }else {
              return ++integer;
            }
          });
        }
      }, Executors.newVirtualThreadPerTaskExecutor())).toList();

    for (CompletableFuture<Void> future : futures) {
      try {
         future.get();
      } catch (Exception e) {
        log.warn("二次链路-等待分组完成异常",e);
      }
    }
    //根据TopLimitNum参数对链路调用关系进行排序筛选
    List<String> finalLinkCallKeyList = CollectionUtil.sub(MapUtil.sortByValue(secondaryPackagingVOCountMap, true).keySet(), 0,
        Math.abs(Optional.ofNullable(query.getTopLimitNum()).orElse(20)));
    return MapUtil.getAny(secondaryPackagingVOMap, finalLinkCallKeyList.toArray(new String[0])).values().stream().map(el -> {
      List<SecondaryPackagingVO> vos = CollectionUtil.newArrayList(el.stream().filter(ObjectUtil::isNotNull)
          .collect(Collectors.groupingBy(SecondaryPackagingVO::getSecondaryPackingKey, HashMap::new,
              new SecondaryPackagingVOCollector(query.getRiskBehaviorBodyInfoConfig().getDataTagNameList()))).values());
      return new SecondaryPackagingRelation().setSecondaryPackagingRelationList(vos);
    }).collect(Collectors.toCollection(ArrayList::new));
  }

  /**
   * 根据配置信息化简api
   *
   * @param beSimplifiedList      待化简的api集合
   * @param dipGetter             应用ip获取
   * @param dportGetter           应用端口获取
   * @param methodGetter          api请求方式获取
   * @param apiPathSegmentsGetter api路径获取
   * @param apiPathSegmentsSetter api路径设置
   *
   * @return java.util.List<T>
   *
   * @author stream.shen
   * @date 2023/4/21 15:38
   */
  private <T> List<T> handleApiWithApiParamConfig(List<T> beSimplifiedList, Function<? super T, String> dipGetter,
      Function<? super T, Integer> dportGetter, Function<? super T, String> methodGetter,
      Function<? super T, Map<String, String>> apiPathSegmentsGetter,
      BiConsumer<? super T, Map<String, String>> apiPathSegmentsSetter) {
    List<ResApp> resAppList = this.getResAppList(beSimplifiedList, dipGetter, dportGetter);
    if (CollectionUtil.isEmpty(resAppList)) {
      //这里可能存在资源应用为空的情况，因为java消费审计日志太慢，导致大量堆积没有提取到相对应的应用资源和API资源。
      return beSimplifiedList;
    }
    //获取所有应用的id
    List<String> appIdList = resAppList.stream().map(ResApp::getAppId).collect(Collectors.toList());
    log.debug("获取的所有应用ID为:{}", appIdList);
    //获取所有ip-port同应用资源的对应map
    Map<String, ResApp> ipPortResAppMap = new HashMap<>();
    for (ResApp resApp : resAppList) {
      for (String s : CharSequenceUtil.split(resApp.getAppIpPortCommandStr(), StringPool.COMMA, 0, true, true)) {
        ipPortResAppMap.put(s, resApp);
      }
    }
    //查询当前所有应用下的已经配置过api合并的api信息
    List<ResApi> resApiList = new LambdaQueryChainWrapper<>(this.resApiService.getBaseMapper()).and(
            wrapper1 -> wrapper1.isNotNull(ResApi::getApiParamConfig)
                .or(wrapper2 -> wrapper2.lt(ResApi::getApiParamConfig, "[]").gt(ResApi::getApiParamConfig, "[]")))
        .in(ResApi::getAppId, appIdList).list();
    //对API资源根据appId进行分组(最原始的API数据)
    Map<String, List<ResApi>> appIdResApiListMap = resApiList.stream().collect(Collectors.groupingBy(ResApi::getAppId));
    log.debug("对API资源根据appId进行分组(最原始的API数据):{}", appIdResApiListMap);
    //根据合并配置化简后的API资源
    Map<String, Map<String, String>> appIdResApiSimpleMap = new HashMap<>();
    for (Entry<String, List<ResApi>> listEntry : appIdResApiListMap.entrySet()) {
      for (ResApi resApi : listEntry.getValue()) {
        //最终替换的apiPathSegments
        Map<String, String> map = new HashMap<>();
        List<String> list = CharSequenceUtil.split(
            CharSequenceUtil.removePrefix(CharSequenceUtil.removeSuffix(resApi.getApiPath(), StringPool.SLASH),
                StringPool.SLASH), StringPool.SLASH);
        for (int i = 0; i < list.size(); ++i) {
          map.put(i + "", list.get(i));
        }
        appIdResApiSimpleMap.put(listEntry.getKey() + StringPool.DASH + resApi.getApiMethod() + StringPool.DASH
            + apiPathSegmentsTypeHandler.dealApiPathSegmentsWithApiParamConfigReturnJsonStr(resApi.getApiPathSegments(),
            resApi.getApiParamConfig()), map);
      }
    }
    log.debug("根据合并配置化简后的API资源：{}", appIdResApiSimpleMap);
    for (T vo : beSimplifiedList) {
      //获取已经存在的进行了配置的API资源
      ResApp resApp = ipPortResAppMap.get(dipGetter.apply(vo) + StringPool.UNDERSCORE + dportGetter.apply(vo));
      //可能存在一种情况 因为延时导致应用和api还没有入库 这里有可能存在空指针问题
      if (ObjectUtil.isNotNull(resApp)) {
        String appId = resApp.getAppId();
        List<ResApi> apiList = appIdResApiListMap.get(appId);
        if (CollectionUtil.isEmpty(apiList)) {
          continue;
        }
        for (ResApi api : apiList) {
          //对于请求方式不同的情况直接忽略
          if (api.getApiMethod().equals(methodGetter.apply(vo))) {
            //根据api合并配置化简审计日志中的apiPathSegments
            String simpleApiPathSegmentsJsonStr = apiPathSegmentsTypeHandler.dealApiPathSegmentsWithApiParamConfigReturnJsonStr(
                apiPathSegmentsGetter.apply(vo), api.getApiParamConfig());
            Map<String, String> simpleApiPathSegments = appIdResApiSimpleMap.get(
                appId + StringPool.DASH + methodGetter.apply(vo) + StringPool.DASH + simpleApiPathSegmentsJsonStr);
            if (ObjectUtil.isNotNull(simpleApiPathSegments)) {
              apiPathSegmentsSetter.accept(vo, simpleApiPathSegments);
              break;
            }
          }
        }
      }
    }
    return beSimplifiedList;
  }

  /**
   * 获取数据库中已经存在的应用资源集合
   *
   * @param list        任意数据类型的集合 必须包含 应用端口 和 应用ip 信息
   * @param dipGetter   应用ip获取
   * @param dportGetter 应用端口获取
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApp>
   *
   * @author stream.shen
   * @date 2023/4/21 15:47
   */
  private <T> List<ResApp> getResAppList(Collection<T> list, Function<? super T, String> dipGetter,
      Function<? super T, Integer> dportGetter) {
    if (CollectionUtil.isEmpty(list)) {
      return CollectionUtil.empty(List.class);
    }
    List<String> dipDportList = list.stream()
        .map(el -> dipGetter.apply(el) + StringPool.UNDERSCORE + dportGetter.apply(el))
        .distinct().collect(Collectors.toList());
    List<ResApp> resAppList = new ArrayList<>();
    for (List<String> strings : CollectionUtil.split(dipDportList, 200)) {
      QueryWrapper<ResApp> wrapper = new QueryWrapper<>();
      wrapper.select(ResApp.APP_ID, ResApp.APP_IP_PORT);
      wrapper.apply("app_ip_port && string_to_array('" + CollectionUtil.join(strings, ",") + "',',')");
      resAppList.addAll(this.resAppMapper.selectList(wrapper));
    }
    return resAppList;
  }

  /**
   * 根据行为风险策略ID查询风险策略相关信息
   *
   * @param policyBehaviorId 行为风险策略ID
   * @param riskBehaviorId   行为风险ID
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyInfoVO>
   *
   * @author zhen.li
   * @date 2023/8/3 11:38
   */
  public ArrayList<RiskBehaviorPolicyInfoVO> getRiskBehaviorPolicyInfo(String policyBehaviorId, String riskBehaviorId) {
    return this.baseMapper.findRiskBehaviorPolicyInfo(policyBehaviorId, riskBehaviorId);
  }

  /**
   * 查询行为风险关联的API资源列表
   *
   * @param query	行为风险查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.audit.log.entity.AuditLogRiskBehaviorApiInfo>
   * @author zhen.li
   * @date 2024/9/27 10:51
  */
  public ArrayList<AuditLogRiskBehaviorApiInfo> getRiskBehaviorApiList(RiskBehaviorQuery query) {
    ArrayList<AuditLogRiskBehaviorApiInfo> behaviorApiInfoList = this.baseMapper.findRiskBehaviorApiInfoList(query);
    if (CollectionUtil.isEmpty(behaviorApiInfoList)) {
      return behaviorApiInfoList;
    }
    List<AuditLogRiskBehaviorApiInfo> behaviorApiInfoListNew = Collections.synchronizedList(new ArrayList<>());
    List<CompletableFuture<Void>> futures = new ArrayList<>();
    for (AuditLogRiskBehaviorApiInfo behaviorApiInfo : behaviorApiInfoList) {
      CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
        LogAuditQuery auditQuery = new LogAuditQuery();
        BeanUtils.copyProperties(query, auditQuery);
        auditQuery.setIgnoreAuth(true);
        // 填充查询条件
        long startTime = LocalDateTimeUtil.toEpochMilli(query.getLastActiveStartTime());
        auditQuery.setStartTime(String.valueOf(startTime));
        long endTime = LocalDateTimeUtil.toEpochMilli(query.getLastActiveEndTime());
        auditQuery.setEndTime(String.valueOf(endTime));
        BehaviorQueryCondition behaviorQueryCondition = new RiskBehaviorId2BehaviorQueryConverter().convert(
            query.getRiskBehaviorId());
        auditQuery.setBehaviorQueryCondition(behaviorQueryCondition);
        List<ApiPathQueryCondition> apiPathQueryConditions = new ApiIds2PathSegmentsConverter().convert(
            behaviorApiInfo.getApiId());
        auditQuery.setApiPathQueryConditionList(apiPathQueryConditions);
        Long auditLogCount = this.logAuditMapper.findRiskBehaviorApiAuditLogCount(auditQuery);
        if (auditLogCount > 0) {
          behaviorApiInfoListNew.add(behaviorApiInfo);
        }
      }, executor);
      futures.add(future);
    }
    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    return new ArrayList<>(behaviorApiInfoListNew);
  }

  /**
   * 查询行为风险API资源分组集合
   *
   * @param query 查询参数传输对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.audit.log.entity.AuditLogRiskBehaviorApiInfo>
   *
   * @author zhen.li
   * @date 2023/9/14 14:26
   */
  public ArrayList<AuditLogRiskBehaviorApiInfo> getRiskBehaviorApiList(LogAuditQuery query) {
    long startMills = System.currentTimeMillis();
    List<AuditLogRiskBehaviorApiInfo> apiInfoList = logAuditMapper.findRiskBehaviorApiList(query);
    log.info("根据行为风险ID查询相关审计日志数据耗时：{} ms", System.currentTimeMillis() - startMills);
    Map<String, AuditLogRiskBehaviorApiInfo> apiAuditLogMap = new ConcurrentHashMap<>();
    CountDownLatch countDownLatch = new CountDownLatch(apiInfoList.size());
    try {
      apiInfoList.forEach(apiInfo -> executor.submit(() -> {
        try {
          long executorStartMills = System.currentTimeMillis();
          Map<String, String> apiPathSegments = JSONUtil.toBean(apiInfo.getApiPathSegments(), Map.class);
          Long apiId = apiMatchService.getApiId(apiInfo.getAppId(), apiInfo.getApiMethod(),
              apiPathSegments, apiInfo.getApiPath());
          log.debug("API路径匹配，应用资源ID：{}，API路径：{}，API请求方法：{}，匹配耗时：{} ms", apiInfo.getAppId(),
              apiInfo.getApiPath(),
              apiInfo.getApiMethod(),
              System.currentTimeMillis() - executorStartMills);
          if (apiId != null) {
            ResApi resApi = resApiService.getById(apiId);
            if (resApi != null) {
              Long auditLogNum = apiInfo.getAuditLogNum();
              apiAuditLogMap.compute(resApi.getApiId(),(s, auditLogRiskBehaviorApiInfo) -> {
                if(auditLogRiskBehaviorApiInfo==null){
                  return new AuditLogRiskBehaviorApiInfo()
                      .setApiId(String.valueOf(apiId))
                      .setApiPath(resApi.getApiPath())
                      .setApiMethod(apiInfo.getApiMethod())
                      .setAuditLogNum(auditLogNum);
                }else {
                  auditLogRiskBehaviorApiInfo.setAuditLogNum(auditLogRiskBehaviorApiInfo.getAuditLogNum()+auditLogNum);
                  return auditLogRiskBehaviorApiInfo;
                }
              });
            }
          }
        } catch (Exception e) {
          log.error("处理单个行为风险API资源异常", e);
        } finally {
          countDownLatch.countDown();
        }
      }));

      countDownLatch.await();
    } catch (Exception e) {
      log.error("查询行为风险API资源分组集合异常", e);
    }
    log.info("统计耗时：{} ms", System.currentTimeMillis() - startMills);
    List<AuditLogRiskBehaviorApiInfo> collect = apiAuditLogMap.values().stream()
        .sorted((o1, o2) -> o2.getAuditLogNum().compareTo(o1.getAuditLogNum())).collect(
            Collectors.toList());
    return (ArrayList<AuditLogRiskBehaviorApiInfo>) collect;
  }

  /**
   * 查询行为风险接口的审计日志热力图
   *
   * @param query 查询参数传输对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHeatMapVO>
   *
   * @author zhen.li
   * @date 2023/9/14 14:27
   */
  public ArrayList<RiskBehaviorHeatMapVO> getRiskBehaviorHeatMap(LogAuditQuery query) {
    ArrayList<RiskBehaviorTrendBO> riskBehaviorTrendList = logAuditMapper.findRiskBehaviorHeatMap(query);
    return this.doFillHeatMapData(riskBehaviorTrendList);
  }

  /**
   * 填充行为风险热力图数据
   *
   * @param riskBehaviorTrendList 审计日志数量按时间分布集合
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHeatMapVO>
   *
   * @author zhen.li
   * @date 2023/9/14 14:29
   */
  private ArrayList<RiskBehaviorHeatMapVO> doFillHeatMapData(ArrayList<RiskBehaviorTrendBO> riskBehaviorTrendList) {
    ArrayList<RiskBehaviorHeatMapVO> riskBehaviorHeatMapList = new ArrayList<>();
    riskBehaviorTrendList.stream().filter(el -> el.getTrendValue() > 0L).forEach(el -> {
      RiskBehaviorHeatMapVO heatMap = new RiskBehaviorHeatMapVO();
      // 统计日期(X轴)
      heatMap.setStatisticsDate(el.getTrendDate());
      // 审计日志数量
      heatMap.setHeatValue(el.getTrendValue());
      // 根据统计时间戳获取小时分段
      LocalDateTime trendDateTime = LocalDateTimeUtil.of(el.getTrendTime());
      int hour = trendDateTime.getHour();
      String statisticsHourSection = hour + "-" + (hour == 22 ? "0" : hour + 2);
      heatMap.setStatisticsHourSection(statisticsHourSection);
      heatMap.setStatisticsStartTimeLong(el.getTrendTime());
      long statisticsEndTimeLong = el.getTrendTime() + 2 * 60 * 60 * 1000L;
      heatMap.setStatisticsEndTimeLong(statisticsEndTimeLong);
      riskBehaviorHeatMapList.add(heatMap);
    });

    riskBehaviorHeatMapList.sort(
        Comparator.comparing(RiskBehaviorHeatMapVO::getStatisticsStartTimeLong));
    return riskBehaviorHeatMapList;
  }

  public void riskBehaviorIpPortRelationInit() {
    List<RiskBehavior> riskBehaviorList = new LambdaQueryChainWrapper<>(this.baseMapper).list();
    ThreadPoolExecutor poolExecutor = new ThreadPoolExecutor(20, 20, 0, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(), new CustomizableThreadFactory("riskBehavior-thread-pool-"));
    CountDownLatch countDownLatch = new CountDownLatch(riskBehaviorList.size());
    riskBehaviorList.forEach(riskBehavior -> poolExecutor.submit(() -> {
      try {
        long startMills = System.currentTimeMillis();
        log.info("行为风险ID：{} 映射ip和port关联关系初始化开始", riskBehavior.getRiskBehaviorId());
        RiskBehaviorAnalyzeQuery query = new RiskBehaviorAnalyzeQuery();
        query.setRiskBehaviorId(riskBehavior.getRiskBehaviorId());
        query.setPolicyBehaviorId(riskBehavior.getPolicyBehaviorId());
        query.setRiskBehaviorBodyClass(riskBehavior.getRiskBehaviorBodyClass());
        query.setRiskBehaviorBodyInfoConfig(
            JSONObject.parseObject(riskBehavior.getRiskBehaviorBodyInfo(), RiskBehaviorBodyInfoConfig.class));
        List<RiskBehaviorIpPortRelation> riskBehaviorIpPortRelations = this.logAuditMapper.findRiskBehaviorIpPortRelationList(
            query);
        if (CollUtil.isNotEmpty(riskBehaviorIpPortRelations)) {
          riskBehaviorIpPortRelations.forEach(
              relation -> this.riskBehaviorIpPortRelationService.saveRiskBehaviorIpPortRelation(
                  Long.parseLong(riskBehavior.getRiskBehaviorId()), relation.getAppId(), relation.getAppIp(), relation.getAppPort()));
          log.info("行为风险ID：{} 映射ip和port关联关系初始化结束, 耗时：{} ms", riskBehavior.getRiskBehaviorId(),
              System.currentTimeMillis() - startMills);
        } else {
          log.info("行为风险ID：{} 暂无映射ip和port关联关系，初始化结束", riskBehavior.getRiskBehaviorId());
        }
      } catch (Exception e) {
        log.error("行为风险：{} 映射ip和port关联关系初始化异常", riskBehavior.getRiskBehaviorId(), e);
      } finally {
        countDownLatch.countDown();
      }
    }));

    try {
      countDownLatch.await();
    } catch (Exception e) {
      log.error("等待行为风险映射ip和port关联关系初始化异常", e);
    } finally {
      poolExecutor.shutdown();
    }
  }

  public ArrayList<RiskBehaviorAccessAppInfoSelectVO> getRiskBehaviorAccessAppNameSelect(RiskBehaviorQuery query) {
    return this.baseMapper.findRiskBehaviorAccessAppNameSelect(query);
  }

  public ArrayList<RiskBehaviorAccessAppInfoSelectVO> getRiskBehaviorAccessAppStatusSelect(RiskBehaviorQuery query) {
    return this.baseMapper.findRiskBehaviorAccessAppStatusSelect(query);
  }

  /**
   * 行为风险应用状态下拉查询(风险性分析)
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/1/10 14:09
   */
  public ArrayList<String> riskBehaviorAnalyzeAppStatusSelect(RiskBehaviorAnalyzeQuery query) {
      return CollectionUtil.newArrayList(this.logAuditMapper.riskBehaviorAnalyzeAppStatusSelect(query));
  }

  /**
   * 行为风险网段下拉框查询(风险性分析)
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.ip.entity.DictIp>
   *
   * @author stream.shen
   * @date 2024/1/10 14:37
   */
  public ArrayList<DictIp> riskBehaviorAnalyzeDictIpSelect(RiskBehaviorAnalyzeQuery query) {
    return this.logAuditMapper.riskBehaviorAnalyzeDictIpSelect(query);
  }

  /**
   * 行为风险与API资源的关联关系表初始化
   *
   * @author zhen.li
   * @date 2024/9/27 10:40
  */
  public void riskBehaviorResApiRelationInit() {
    List<String> riskBehaviorIdList = this.baseMapper.findRiskBehaviorIdListByRelationship();
    try (ThreadPoolExecutor poolExecutor = new ThreadPoolExecutor(20, 20, 0, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(), new CustomizableThreadFactory("riskBehavior-resApi-thread-pool-"))) {
      CountDownLatch countDownLatch = new CountDownLatch(riskBehaviorIdList.size());
      riskBehaviorIdList.forEach(riskBehaviorId -> poolExecutor.submit(() -> {
        try {
          long startMills = System.currentTimeMillis();
          log.debug("行为风险ID：{} 风险ID与API资源ID关联关系初始化开始", riskBehaviorId);
          LogAuditQuery query = new LogAuditQuery();
          BehaviorQueryCondition behaviorQueryCondition = new RiskBehaviorId2BehaviorQueryConverter().convert(
              riskBehaviorId);
          query.setBehaviorQueryCondition(behaviorQueryCondition);
          query.setIgnoreAuth(true);
          ArrayList<AuditLogRiskBehaviorApiInfo> riskBehaviorApiList = this.getRiskBehaviorApiList(query);
          if (CollUtil.isNotEmpty(riskBehaviorApiList)) {
            riskBehaviorApiList.forEach(
                relation -> this.riskBehaviorResApiRelationService.saveRiskBehaviorResApiRelation(
                    riskBehaviorId, relation.getApiId()));
            log.debug("行为风险ID：{} 风险ID与API资源ID关联关系初始化结束, 耗时：{} ms", riskBehaviorId,
                System.currentTimeMillis() - startMills);
          } else {
            log.warn("行为风险ID：{} 暂无风险ID与API资源ID关联关系，初始化结束", riskBehaviorId);
          }
        } catch (Exception e) {
          log.error("行为风险：{} 风险ID与API资源ID关联关系初始化异常", riskBehaviorId, e);
        } finally {
          countDownLatch.countDown();
        }
      }));

      try {
        countDownLatch.await();
      } catch (Exception e) {
        log.error("等待行为风险ID与API资源ID关联关系初始化异常", e);
      }
    }
  }

  /**
   * 行为风险AI解读
   *
   * @param riskBehaviorId 行为风险ID
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/11/8 9:32
   */
  public RiskBehaviorVO aiInterpretation(String riskBehaviorId) {
    RiskBehaviorVO riskBehaviorVO = new RiskBehaviorVO();
    List<String> riskBehaviorIdList = StrUtil.split(riskBehaviorId, ",");
    if (CollUtil.isEmpty(riskBehaviorIdList)) {
      return riskBehaviorVO;
    }
    // 获取恒脑系统配置
    HengnaoDbConfig hengnaoDbConfig = riskBehaviorAiInterpretationHengnaoJob.getHengnaoDbConfig();
    if (StatusEnum.DISABLE.getValue().equals(hengnaoDbConfig.getHengnaoEnable())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.HENGNAO_API_CALL_FAILED, (Object) "API对接AI服务未启用");
    }
    for (String id : riskBehaviorIdList) {
      RiskBehavior riskBehavior = this.getById(id);
      if (riskBehavior == null) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "当前行为风险不存在，请检查输入");
      }
      // 目前仅针对账号暴力破解和账号单日获取数据条数超10000条风险进行AI解读
      if (Arrays.stream(HengnaoRiskTypeEnum.values()).noneMatch(v -> v.getValue().equals(riskBehavior.getPolicyBehaviorId()))) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "当前风险策略暂时不支持AI解读");
      }
      // 执行AI解读
      riskBehaviorAiInterpretationHengnaoJob.riskBehaviorJudge(id);
    }
    RiskBehavior newRiskBehavior = this.getById(riskBehaviorIdList.getFirst());
    BeanUtils.copyProperties(newRiskBehavior, riskBehaviorVO);
    return riskBehaviorVO;
  }

  /***
   * 根据策略类型分类
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskBehaviorPolicyTypeAggregationVO>
   * @throws
   * @author dylan.zhang1
   * @date 2025/9/28 16:58
  */
  public ArrayList<RiskBehaviorPolicyTypeAggregationVO> getRiskBehaviorPolicyTypeAggregation(RiskBehaviorQuery riskBehavior){
    this.handleRiskBehaviorQuery(riskBehavior);
    ArrayList<RiskBehaviorPolicyTypeAggregationVO> riskBehaviorPolicyTypeAggregation = this.baseMapper.getRiskBehaviorPolicyTypeAggregation(riskBehavior);
    return riskBehaviorPolicyTypeAggregation.stream().map(o -> o.setPolicyTypeName(PolicyBehaviorRiskTypeEnum.getEnumByValue(o.getPolicyBehaviorRiskType()).getDesc())).collect(Collectors.toCollection(ArrayList::new));
  }

  /**
   * API转化为URL删除API维度的行为风险
   *
   * @param resApiToUrlEvent	API转化为URL记录
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/3/14 17:39
  */
  @EventListener(ResApiToUrlEvent.class)
  public void deletedRiskBehaviorByApiToUrl(ResApiToUrlEvent resApiToUrlEvent){
    if(MapUtil.isEmpty(resApiToUrlEvent.getApiUrlIdMapping())){
      return;
    }
    //获取所有转化的API
    Set<String> apiIdSet = resApiToUrlEvent.getApiUrlIdMapping().keySet();

    for (List<String> strings : CollectionUtil.split(apiIdSet, 1000)) {
      List<String> riskBehaviorIds =  new QueryChainWrapper<>(this.baseMapper)
          .select(RiskBehavior.RISK_BEHAVIOR_ID)
          .in(RiskBehavior.RISK_BEHAVIOR_BODY_INFO + " ->> 'apiId' ",strings)
          .eq(RiskBehavior.RISK_BEHAVIOR_BODY_CLASS,RiskBehaviorBodyClassEnum.API.getValue())
          .list().stream().map(RiskBehavior::getRiskBehaviorId).collect(Collectors.toList());

      if(CollectionUtil.isEmpty(riskBehaviorIds)){
        continue;
      }

      List<String> uniqueKeyList =  new QueryChainWrapper<>(this.baseMapper)
          .select("CONCAT(" + RiskBehavior.RISK_BEHAVIOR_ID +"::text" + ",'_'," + RiskBehavior.RISK_BEHAVIOR_BODY_INFO + " ->> 'apiId') AS " + RiskBehavior.RISK_BEHAVIOR_ID)
          .in(RiskBehavior.RISK_BEHAVIOR_BODY_INFO + " ->> 'apiId' ",strings)
          .eq(RiskBehavior.RISK_BEHAVIOR_BODY_CLASS,RiskBehaviorBodyClassEnum.API.getValue())
          .list().stream().map(RiskBehavior::getRiskBehaviorId).collect(Collectors.toList());
      this.riskBehaviorResApiRelationService.removeFromUniqueKeySet(uniqueKeyList);

      //删除所有对应的行为风险
      this.baseMapper.deleteByIds(riskBehaviorIds);

      //删除对应的所有行为风险关联API关联关系
      Wrapper<RiskBehaviorResApiRelation> riskBehaviorResApiRelationWrapper =
          new LambdaQueryChainWrapper<>(this.riskBehaviorResApiRelationService.getBaseMapper())
              .in(RiskBehaviorResApiRelation::getRiskBehaviorId,riskBehaviorIds)
              .getWrapper();
      this.riskBehaviorResApiRelationService.getBaseMapper().delete(riskBehaviorResApiRelationWrapper);

      //删除对应的所有行为风险关联端口的关联关系
      Wrapper<RiskBehaviorIpPortRelation> riskBehaviorIpPortRelationWrapper =
          new LambdaQueryChainWrapper<>(this.riskBehaviorIpPortRelationService.getBaseMapper())
              .in(RiskBehaviorIpPortRelation::getRiskBehaviorId,riskBehaviorIds)
              .getWrapper();
      this.riskBehaviorIpPortRelationService.getBaseMapper().delete(riskBehaviorIpPortRelationWrapper);
    }

  }
}
