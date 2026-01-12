package com.dbappsecurity.aas.module.risk.fragility.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAlarmMapper;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.hengnao.task.RiskFragilityCallHengnaoApiService;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyIgnoreRuleConfig;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.service.SelectSheetWriteHandler;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.NotificationGroupSelectVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.NotificationGroupVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyResApiIgnoreRelation;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAiInterpretationBO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAlarmLogVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityApiDestDomainSelectVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityApiSrcDomainSelectVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAppDistributionVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAppStatusSelectVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDataTagNameSelectVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDetailVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDistributionVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleBO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleInfoAggregationVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleLog;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleLogVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityLevelDistributionVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyAggregationVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyInfoVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyTypeAggregationVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityQuery;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityUpdateEvent;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityAiInterpretationMaliciousEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityAiInterpretationSuccessEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityHandleLogMapper;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityMapper;
import com.dbappsecurity.aas.module.sensitive.shield.service.SensitiveShieldService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 脆弱性风险 服务类
 *
 * @author zhen.li
 * @createTime 2022/12/08 14:07:00
 */
@Slf4j
@Service
public class RiskFragilityService extends ServiceImpl<RiskFragilityMapper, RiskFragility> {

  private static final String NOTIFICATION_GROUP = "sms,dingtalk,mail";
  private static final String POLICY_CONF_TOPIC = "conf.policy";
  private static final ThreadPoolExecutor poolExecutor = new ThreadPoolExecutor(10, 10, 0, TimeUnit.SECONDS,
      new LinkedBlockingQueue<>(), new CustomizableThreadFactory("riskFragility-thread-pool-"));
  private static final Integer BATCH_HANDLE_SIZE = 2000;

  private final DictIpService dictIpService;
  private final LogAlarmMapper logAlarmMapper;
  private final RiskFragilityHandleLogMapper riskFragilityHandleLogMapper;
  private final PolicyFragilityService policyFragilityService;
  private final AppConfig appConfig;
  private final KafkaSender kafkaSender;
  private final PolicyResApiIgnoreRelationService policyResApiIgnoreRelationService;
  private final SensitiveShieldService sensitiveShieldService;
  private final RiskFragilityCallHengnaoApiService riskFragilityCallHengnaoApiService;

  public RiskFragilityService(DictIpService dictIpService, LogAlarmMapper logAlarmMapper, RiskFragilityHandleLogMapper riskFragilityHandleLogMapper,
                              PolicyFragilityService policyFragilityService, AppConfig appConfig, KafkaSender kafkaSender,
                              PolicyResApiIgnoreRelationService policyResApiIgnoreRelationService,
                              SensitiveShieldService sensitiveShieldService, @Lazy RiskFragilityCallHengnaoApiService riskFragilityCallHengnaoApiService) {
    this.dictIpService = dictIpService;
    this.logAlarmMapper = logAlarmMapper;
    this.riskFragilityHandleLogMapper = riskFragilityHandleLogMapper;
    this.policyFragilityService = policyFragilityService;
    this.appConfig = appConfig;
    this.kafkaSender = kafkaSender;
    this.policyResApiIgnoreRelationService = policyResApiIgnoreRelationService;
    this.sensitiveShieldService = sensitiveShieldService;
    this.riskFragilityCallHengnaoApiService = riskFragilityCallHengnaoApiService;
  }

  /**
   * 获取脆弱性风险列表
   *
   * @param query 脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityVO>
   * @author zhen.li
   * @date 2022/12/9 16:56
   */
  public Pages<RiskFragilityVO> getRiskFragilityList(RiskFragilityQuery query) {
    Page<RiskFragilityVO> page = this.baseMapper.findRiskFragility(query.getPages().toMpPage(RiskFragilityVO.class), query);
    if (!query.getSubstepQuery() || query.getRelatedQuery()) {
      fillRiskFragilityVo(page.getRecords(), false);
    }
    return Pages.fromMpPage(page);
  }

  /**
   * 根据告警ID获取脆弱性风险相关告警信息
   *
   * @param alarmId	告警日志ID，多个用','拼接
   * @return java.util.List<com.dbappsecurity.aas.module.audit.log.entity.AlarmLog>
   * @author zhen.li
   * @date 2023/11/10 11:30
  */
  public List<AlarmLog> getLogAlarmMatchTexts(String alarmId) {
    return logAlarmMapper.findLogAlarmMatchTextById(alarmId);
  }

  /**
   * 处理脆弱性风险填充关联资源数据
   *
   * @param riskFragilityList	脆弱性风险集合
   * @author zhen.li
   * @date 2023/11/10 11:32
  */
  public void handleDataFill(List<RiskFragilityVO> riskFragilityList, boolean exportFlag) {
    long startMills = System.currentTimeMillis();
    List<String> alarmIdList = riskFragilityList.stream().map(RiskFragility::getAlarmId).collect(Collectors.toList());
    Map<String, AlarmLog> alarmLogMap = this.getLogAlarmMatchTexts(
            CollUtil.join(alarmIdList, StrPool.COMMA)).stream()
        .collect(Collectors.toMap(AlarmLog::getAlarmId, alarmLog -> alarmLog, (v1, v2) -> v1));
    for (RiskFragilityVO vo : riskFragilityList) {
      // 处理访问域和部署域数据填充
      this.handleDomainDataFill(vo);
      AlarmLog alarmLog = alarmLogMap.get(vo.getAlarmId());
      // 当数据迁移或者数据清理的时候，通过alarmId会找不到告警信息
      if (ObjectUtil.isNotNull(alarmLog)) {
        // 获取并处理告警信息命中详情信息
        this.sensitiveShieldService.doMaskAlarmLog(alarmLog);
        this.handleAlarmLogDataFill(vo, alarmLog, exportFlag);
      }
    }
    log.info("脆弱性风险处理数据填充耗时：{} ms", System.currentTimeMillis() - startMills);
  }

  /**
   * 处理脆弱性风险填充部署域和访问域信息
   *
   * @param riskFragilityVO	脆弱性风险信息
   * @author zhen.li
   * @date 2023/11/10 11:41
  */
  private void handleDomainDataFill(RiskFragilityVO riskFragilityVO) {
    String apiSrcDomain = dictIpService.convertIpDictIdToName(riskFragilityVO.getApiSrcDomain());
    if(StrUtil.isBlank(apiSrcDomain)){
      riskFragilityVO.setApiSrcDomain("互联网");
      riskFragilityVO.setApiSrcDomainId("-1");
    }else {
      riskFragilityVO.setApiSrcDomain(apiSrcDomain);
    }
    String apiDestDomain = dictIpService.convertIpDictIdToName(riskFragilityVO.getApiDestDomain());
    if(StrUtil.isBlank(apiDestDomain)){
      riskFragilityVO.setApiDestDomain("互联网");
      riskFragilityVO.setApiDestDomainId("-1");
    }else {
      riskFragilityVO.setApiDestDomain(apiDestDomain);
    }
    this.handlePolicyFragilityRiskTypeFill(riskFragilityVO);
  }

  /**
   *
   * 填充策略风险类型名称
   * @param riskFragilityVO – 脆弱性风险信息
   * @return void
   * @throws
   * @author dylan.zhang1
   * @date 2025/10/28 9:57
  */
  private void handlePolicyFragilityRiskTypeFill(RiskFragilityVO riskFragilityVO){
    if (riskFragilityVO != null && CharSequenceUtil.isNotBlank(riskFragilityVO.getPolicyFragilityRiskType())){
      riskFragilityVO.setPolicyFragilityRiskTypeName(PolicyFragilieyRiskTypeEnum.getDescByValue(riskFragilityVO.getPolicyFragilityRiskType()));
    }
  }

  /**
   * 处理脆弱性风险填充告警相关信息
   *
   * @param riskFragilityVO	脆弱性风险信息
   * @param alarmLog 告警日志信息
   * @author zhen.li
   * @date 2023/11/10 11:42
  */
  private void handleAlarmLogDataFill(RiskFragilityVO riskFragilityVO, AlarmLog alarmLog, boolean exportFlag) {
    String alarmInfo = alarmLog.getMatchText();
    if (exportFlag) {
      alarmInfo = convertAlarmInfo(alarmLog.getMatchText());
      if (CharSequenceUtil.isNotBlank(alarmInfo) && alarmInfo.length() > 32767) {
        alarmInfo = alarmInfo.substring(0, 32767);
      }
    }
    riskFragilityVO.setAlarmInfo(alarmInfo).setSip(alarmLog.getSip()).setSport(alarmLog.getSport())
        .setDip(alarmLog.getDip()).setDport(alarmLog.getDport()).setRspCode(alarmLog.getRspCode())
        .setRspSuccess(alarmLog.getRspSuccess()).setRspSuccessStr(alarmLog.getRspSuccess());
  }

  /**
   * 填充脆弱性风险列表字段
   *
   * @param fragilityVOList	脆弱性风险集合
   *
   * @author zhen.li
   * @date 2023/5/12 16:39
  */
  private void fillRiskFragilityVo(List<RiskFragilityVO> fragilityVOList, boolean exportFlag) {
    // 将数据集拆分成子集
    List<List<RiskFragilityVO>> dataSets = CollUtil.split(fragilityVOList, BATCH_HANDLE_SIZE);
    CountDownLatch countDownLatch = new CountDownLatch(dataSets.size());
    for (List<RiskFragilityVO> dataSet : dataSets) {
      poolExecutor.execute(() -> {
        try {
          this.handleDataFill(dataSet, exportFlag);
        } catch (Exception e) {
          log.error("脆弱性风险处理数据填充异常", e);
        } finally {
          countDownLatch.countDown();
        }
      });
    }
    try {
      countDownLatch.await();
    } catch (Exception e) {
      log.error("等待处理数据填充异常", e);
    }
  }

  /**
   * 填充脆弱性风险列表字段
   *
   * @param fragilityVOList
   * @return void
   * @throws
   * @author dylan.zhang1
   * @date 2025/12/18 17:49
  */
  private void fillRiskFragilityVo(List<RiskFragilityVO> fragilityVOList) {
    if (CollUtil.isNotEmpty(fragilityVOList)){
      for (RiskFragilityVO vo : fragilityVOList) {
        this.handlePolicyFragilityRiskTypeFill(vo);
      }
    }
  }

  /**
   * 导出脆弱性风险列表
   *
   * @param query 脆弱性风险查询条件
   * @return com.alibaba.fastjson.JSONObject
   * @author zhen.li
   * @date 2023/1/3 20:02
  */
  public JSONObject exportRiskFragilityList(RiskFragilityQuery query) {
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath = appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateRiskFragilityName();
      exportResultPath = appConfig.getExcelExportDir() + "脆弱性风险清单" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS") + ".xlsx";
      // 输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出脆弱性风险的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出脆弱性风险的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      log.info(">>> 脆弱性风险导出数据开始准备 <<<");
      query.getPages().setCurrentPage(-1L).setPageSize(-1L);
      Page<RiskFragilityVO> riskFragilityForExport = this.baseMapper.findRiskFragility(query.getPages().toMpPage(RiskFragilityVO.class),query);
      fillRiskFragilityVo(riskFragilityForExport.getRecords(), true);
      log.info(">>> 脆弱性风险导出数据准备完成 <<<");
      //查询下拉框数据
      Map<Integer, List<String>> selectMap = new HashMap<>();
      //应用状态
      selectMap.put(4, Arrays.stream(ResStatusEnum.values()).map(ResStatusEnum::getDesc)
          .filter(CharSequenceUtil::isNotBlank)
          .collect(Collectors.toList()));
      selectMap.put(6, Arrays.stream(RiskPolicyLevelEnum.values()).map(RiskPolicyLevelEnum::getDesc)
          .filter(CharSequenceUtil::isNotBlank)
          .collect(Collectors.toList()));
      // AI解读攻击行为
      selectMap.put(15, Arrays.stream(RiskFragilityAiInterpretationMaliciousEnum.values()).map(RiskFragilityAiInterpretationMaliciousEnum::getDesc)
          .filter(CharSequenceUtil::isNotBlank)
          .toList());
      // AI解读攻击成功
      selectMap.put(16, Arrays.stream(RiskFragilityAiInterpretationSuccessEnum.values()).map(RiskFragilityAiInterpretationSuccessEnum::getDesc)
          .filter(CharSequenceUtil::isNotBlank)
          .toList());
      selectMap.put(26, Arrays.stream(RiskFragilityHandleStatusEnum.values()).map(RiskFragilityHandleStatusEnum::getDesc)
          .filter(CharSequenceUtil::isNotBlank)
          .collect(Collectors.toList()));
      EasyExcel.write(exportResultPath)
          .withTemplate(exportTemplatePath)
          .sheet(0, "脆弱性风险")
          .registerWriteHandler(new SelectSheetWriteHandler(selectMap))
          .doFill(riskFragilityForExport.getRecords());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出脆弱性风险Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

  public Map<String, List<String>> handleMatchFailData(JSONArray array) {
    Map<String, List<String>> matchResultMap = new HashMap<>();
    for (Object data : array) {
      String text = JSON.toJSONString(data);
      List<String> list = CharSequenceUtil.split(text, "|~&~|");
      if (list.size() > 1) {
        String ruleNum = list.get(0);
        String detail = list.get(1);
        String matchResult = replaceStr(detail);
        String ruleKey = "规则" + ruleNum.replace("\"", "");
        if (matchResultMap.containsKey(matchResult)) {
          matchResultMap.get(matchResult).add(ruleKey);
        } else {
          matchResultMap.put(matchResult, CollUtil.toList(ruleKey));
        }
      }
    }
    return matchResultMap;
  }

  private void handleMatchSuccessData(JSONArray array, List<String> matchSuccess) {
    for (Object obj : array) {
      String text = JSON.toJSONString(obj);
      List<String> list = CharSequenceUtil.split(text, "|~&~|");
      if (list.size() > 1) {
        String ruleNum = list.get(0);
        String detail = list.get(1);
        String alarmInfo = replaceStr(detail);
        matchSuccess.add("规则" + ruleNum.replace("\"", "") + ": " + alarmInfo);
      }
    }
  }

  public String replaceStr(String detail) {
    return CharSequenceUtil.replace(detail, "|~HiGh~|", "").replace("\\n", "")
        .replace("\\", "").replace("\"", "");
  }

  private String convertAlarmInfo(String matchText) {
    JSONObject jsonObject = JSON.parseObject(matchText);
    List<String> matchSuccess = new ArrayList<>();
    String logicExp = "";
    List<String> matchFail = new ArrayList<>();
    for (Entry<String, Object> entry : jsonObject.entrySet()) {
      String key = entry.getKey();
      JSONArray array = JSON.parseArray(JSON.toJSONString(entry.getValue()));
      if ("matchFail".equals(key)) {
        Map<String, List<String>> matchResultMap = handleMatchFailData(array);
        if (!matchResultMap.isEmpty()) {
          for (Entry<String, List<String>> resultEntry : matchResultMap.entrySet()) {
            matchFail.add(CollUtil.join(resultEntry.getValue(), ",") + ": " + resultEntry.getKey() + "; ");
          }
        }
        continue;
      }
      if ("logic_exp".equals(key)) {
        logicExp =  JSON.toJSONString(array.getFirst());
        continue;
      }
      handleMatchSuccessData(array, matchSuccess);
    }
    StringBuilder result = new StringBuilder();
    matchSuccess.forEach(k ->  result.append(k).append("; "));
    matchFail.forEach(result::append);
    if (CharSequenceUtil.isNotEmpty(logicExp)) {
      result.append("规则关系: ")
          .append(logicExp.replace("\"", ""));
    }
    return result.toString();
  }

  /**
   * 获取脆弱性风险详情
   *
   * @param riskFragilityId 脆弱性风险ID
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDetailVO
   * @author zhen.li
   * @date 2022/12/13 14:39
   */
  public RiskFragilityDetailVO getRiskFragilityById(String riskFragilityId) {
    RiskFragilityDetailVO riskFragilityDetailVO = new RiskFragilityDetailVO();
    // 脆弱性风险详情信息
    RiskFragilityVO riskFragility = this.baseMapper.findRiskFragilityById(riskFragilityId);
    riskFragilityDetailVO.setRiskFragility(riskFragility);
    return riskFragilityDetailVO;
  }

  /**
   * 获取脆弱性风险的处理记录
   *
   * @param riskFragilityId	脆弱性风险ID
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleLogVO
   * @author zhen.li
   * @date 2024/5/9 20:23
  */
  public ArrayList<RiskFragilityHandleLogVO> getRiskFragilityHandleLog(String riskFragilityId) {
    // 脆弱性风险处理记录表
    return this.riskFragilityHandleLogMapper.findRiskFragilityHandleLogList(riskFragilityId);
  }

  /**
   * 获取脆弱性风险的告警信息
   *
   * @param riskFragilityId	脆弱性风险ID
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAlarmLogVO
   * @author zhen.li
   * @date 2024/5/10 11:38
  */
  public ArrayList<RiskFragilityAlarmLogVO> getRiskFragilityAlarmLog(String riskFragilityId) {
    // 脆弱性风险详情信息
    RiskFragilityVO riskFragility = this.baseMapper.findRiskFragilityById(riskFragilityId);
    if (riskFragility == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "1",
          "当前脆弱性风险ID");
    }
    Set<String> alarmIdSet = new HashSet<>();
    alarmIdSet.add(riskFragility.getAlarmId());
    // 根据脆弱性风险ID查询最早的一条风险研判的告警日志ID
    String latestAlarmId = this.baseMapper.findLatestAlarmIdByRiskFragilityId(riskFragilityId);
    if (CharSequenceUtil.isNotBlank(latestAlarmId)) {
      alarmIdSet.add(latestAlarmId);
    }
    // 告警日志信息
    ArrayList<RiskFragilityAlarmLogVO> riskFragilityAlarmLog = this.logAlarmMapper.findLogAlarmById(CollUtil.join(alarmIdSet, ","));
    for (RiskFragilityAlarmLogVO alarmLog : riskFragilityAlarmLog) {
      alarmLog.setPolicyFragilityUsableWay(riskFragility.getPolicyFragilityUsableWay())
              .setPolicyFragilityHandleProposal(riskFragility.getPolicyFragilityHandleProposal())
              .setPolicyFragilityRiskType(riskFragility.getPolicyFragilityRiskType());
      this.sensitiveShieldService.doMaskAlarmLog(alarmLog);
    }
    return riskFragilityAlarmLog;
  }

  /**
   * 获取通知方式配置下拉选择器
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.NotificationGroupSelectVO>
   * @author zhen.li
   * @date 2022/12/29 15:46
  */
  public ArrayList<NotificationGroupSelectVO> getRiskFragilityNotificationSelect() {
    ArrayList<NotificationGroupSelectVO> notificationGroupSelectVOS = new ArrayList<>();
    List<String> channels = CollUtil.toList(NOTIFICATION_GROUP.split(StringPool.COMMA));
    for (String channel : channels) {
      NotificationGroupSelectVO notificationGroupSelectVO = new NotificationGroupSelectVO();
      notificationGroupSelectVO.setNotificationGroupChannel(channel);
      List<NotificationGroupVO> notificationGroupList = this.baseMapper.getNotificationGroupList(channel);
      notificationGroupSelectVO.setNotificationGroupVOList(notificationGroupList);
      notificationGroupSelectVOS.add(notificationGroupSelectVO);
    }
    return notificationGroupSelectVOS;
  }

  /**
   * 获取脆弱性风险策略严重等级聚合
   *
   * @param query 脆弱性风险查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyAggregationVO>
   * @author zhen.li
   * @date 2023/1/4 10:36
  */
  public ArrayList<RiskFragilityPolicyAggregationVO> getRiskFragilityPolicyLevelAggregation(RiskFragilityQuery query) {
    return this.baseMapper.findRiskFragilityPolicyLevelAggregation(query);
  }

  /**
   * 获取脆弱性风险策略聚合
   *
   * @param query 脆弱性风险查询条件
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyAggregationVO>
   * @author zhen.li
   * @date 2022/12/13 15:27
   */
  public ArrayList<RiskFragilityPolicyAggregationVO> getRiskFragilityPolicyAggregation(RiskFragilityQuery query) {
    return this.baseMapper.findRiskFragilityPolicyAggregation(query);
  }

  /**
   * 获取脆弱性风险处理信息聚合
   *
   * @param query 脆弱性风险查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleInfoAggregationVO>
   * @author zhen.li
   * @date 2022/12/13 16:03
   */
  public ArrayList<RiskFragilityHandleInfoAggregationVO> getRiskFragilityHandleInfoAggregation(RiskFragilityQuery query) {
    return this.baseMapper.findRiskFragilityHandleInfoAggregation(query);
  }

  /**
   * 获取脆弱性风险请求数据标签下拉选择器
   *
   * @param query 脆弱性风险查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDataTagNameSelectVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/26 16:02
  */
  public ArrayList<RiskFragilityDataTagNameSelectVO> getRiskFragilityReqDataTagNameSelect(RiskFragilityQuery query){
    return this.baseMapper.findRiskFragilityReqDataTagNameSelect(query);
  }

  /**
   * 获取脆弱性风险返回数据标签下拉选择器
   *
   * @param query 脆弱性风险查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDataTagNameSelectVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/26 16:02
  */
  public ArrayList<RiskFragilityDataTagNameSelectVO> getRiskFragilityRspDataTagNameSelect(RiskFragilityQuery query){
    return this.baseMapper.findRiskFragilityRspDataTagNameSelect(query);
  }

  /**
   * 获取脆弱性风险访问域下拉选择器
   *
   * @param query 脆弱性风险查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityApiSrcDomainSelectVO>
   * @author zhen.li
   * @date 2022/12/13 17:27
   */
  public ArrayList<RiskFragilityApiSrcDomainSelectVO> getRiskFragilityApiSrcDomainSelect(RiskFragilityQuery query) {
    return this.baseMapper.findRiskFragilityApiSrcDomainSelect(query);
  }

  /**
   * 获取脆弱性风险部署域下拉选择器
   *
   * @param query 脆弱性风险查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityApiSrcDomainSelectVO>
   * @author zhen.li
   * @date 2022/12/13 17:27
   */
  public ArrayList<RiskFragilityApiDestDomainSelectVO> getRiskFragilityApiDestDomainSelect(RiskFragilityQuery query) {
    return this.baseMapper.findRiskFragilityApiDestDomainSelect(query);
  }

  /**
   * 获取脆弱性风险应用状态下拉选择器
   *
   * @param query	脆弱性风险查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAppStatusSelectVO>
   * @author zhen.li
   * @date 2023/12/25 15:46
  */
  public ArrayList<RiskFragilityAppStatusSelectVO> getRiskFragilityAppStatusSelect(RiskFragilityQuery query) {
    return this.baseMapper.findRiskFragilityAppStatusSelect(query);
  }

  /**
   * 获取脆弱性风险分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDistributionVO>
   * @author zhen.li
   * @date 2022/12/13 19:25
   */
  public ArrayList<RiskFragilityDistributionVO> getRiskFragilityDistribution(RiskFragilityQuery query) {
    return this.baseMapper.findRiskFragilityDistribution(query);
  }

  /**
   * 获取脆弱性风险等级分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityLevelDistributionVO>
   * @author zhen.li
   * @date 2022/12/13 19:59
   */
  public ArrayList<RiskFragilityLevelDistributionVO> getRiskFragilityLevelDistribution(RiskFragilityQuery query) {
    return this.baseMapper.findRiskFragilityLevelDistribution(query);
  }

  /**
   * 获取脆弱性风险应用分布
   *
   * @param query 脆弱性风险查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAppDistributionVO>
   * @author zhen.li
   * @date 2022/12/13 20:22
   */
  public ArrayList<RiskFragilityAppDistributionVO> getRiskFragilityAppDistribution(RiskFragilityQuery query) {
    return this.baseMapper.findRiskFragilityAppDistribution(query);
  }

  /**
   * 批量处理脆弱性风险
   * 1、修改脆弱性风险表的处理相关信息
   * 2、脆弱性风险记录表新增处理记录信息
   * 3、当脆弱性风险处理状态为已排除时，判断是否不再告警，如果不再告警，需要对当前风险策略添加例外规则
   *
   * 脆弱性风险处理状态流转
   * 未处理 --是否为真实脆弱性--> 否 -> 已排除  是 --> 已确认
   * 已确认 --下方研发修复--> 已下发
   * 已下发 --研发告知--> 可验证
   * 可验证 --安全部验证--> 验证不通过 --> 已下发  通过 --> 已修复
   *
   * @param riskFragilityHandleBO 脆弱性风险处理业务类
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityVO>
   * @author zhen.li
   * @date 2022/12/16 10:04
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<RiskFragilityVO> batchHandleRiskFragility(RiskFragilityHandleBO riskFragilityHandleBO) {
    ArrayList<RiskFragilityVO> riskFragilityVOList = new ArrayList<>();
    List<String> riskFragilityIdList = CollUtil.toList(riskFragilityHandleBO.getRiskFragilityId().split(StringPool.COMMA));
    for (String riskFragilityId : riskFragilityIdList) {
      // 1、修改脆弱性风险表的处理相关信息
      RiskFragility riskFragility = this.baseMapper.selectById(riskFragilityId);
      // 处理前的状态
      RiskFragilityHandleStatusEnum oldRiskFragilityCurrHandleStatus = riskFragility.getRiskFragilityCurrHandleStatus();
      // 当前时间
      LocalDateTime localDateTime = LocalDateTime.now();
      riskFragility.setRiskFragilityCurrHandleStatus(riskFragilityHandleBO.getRiskFragilityCurrHandleStatus());
      riskFragility.setRiskFragilityCurrHandleComment(riskFragilityHandleBO.getRiskFragilityCurrHandleComment());
      riskFragility.setRiskFragilityCurrHandleTime(localDateTime);
      riskFragility.setRiskFragilityCurrHandleUserId(riskFragilityHandleBO.getHandleUserId());
      riskFragility.setUpdateTime(localDateTime);
      this.baseMapper.updateById(riskFragility);

      // 2、脆弱性风险记录表新增处理记录信息
      RiskFragilityHandleLog riskFragilityHandleLog = new RiskFragilityHandleLog();
      riskFragilityHandleLog.setRiskFragilityId(Long.valueOf(riskFragilityId));
      riskFragilityHandleLog.setRiskFragilityHandleStatus(riskFragilityHandleBO.getRiskFragilityCurrHandleStatus().getValue());
      riskFragilityHandleLog.setRiskFragilityHandleComment(riskFragilityHandleBO.getRiskFragilityCurrHandleComment());
      riskFragilityHandleLog.setRiskFragilityHandleTime(localDateTime);
      riskFragilityHandleLog.setHandleUserId(riskFragilityHandleBO.getHandleUserId());
      this.riskFragilityHandleLogMapper.insert(riskFragilityHandleLog);

      // 3、前提是当前状态不是已排除状态，当脆弱性风险处理状态为已排除时，判断是否不再告警，如果不再告警，需要对当前风险策略添加例外规则
      if (!RiskFragilityHandleStatusEnum.EXCLUDED.equals(oldRiskFragilityCurrHandleStatus)
          && riskFragilityHandleBO.getRiskFragilityCurrHandleStatus().equals(RiskFragilityHandleStatusEnum.EXCLUDED)
          && YesNoEnum.YES.getValue().equals(riskFragilityHandleBO.getIsNoMoreAlarm())) {
        // 如果风险策略已被删除，则无须执行不再告警处理
        PolicyFragility policyFragility = policyFragilityService.getById(riskFragility.getPolicyFragilityId());
        if (ObjectUtil.isNull(policyFragility)) {
          log.warn("风险策略: {}-{} 已被删除，无须执行不再告警处理", riskFragility.getPolicyFragilityId(), riskFragility.getPolicyFragilityName());
        } else {
          // 脆弱性风险不再告警处理
          this.riskFragilityNoMoreAlarmHandle(riskFragility);
        }
      }

      // 4、如果处理前的状态为已排除状态，处理后改成其他的状态，要将已配置了当前API的例外规则删除掉
      if (RiskFragilityHandleStatusEnum.EXCLUDED.equals(oldRiskFragilityCurrHandleStatus) && !RiskFragilityHandleStatusEnum.EXCLUDED.equals(
          riskFragilityHandleBO.getRiskFragilityCurrHandleStatus())) {
        this.riskFragilityIgnoreRuleHandle(riskFragility);
      }

      RiskFragilityVO riskFragilityVO = new RiskFragilityVO();
      BeanUtil.copyProperties(riskFragility, riskFragilityVO);
      riskFragilityVOList.add(riskFragilityVO);
    }
    EventPublisher.publishEventAsync(new RiskFragilityUpdateEvent(riskFragilityIdList));
    return riskFragilityVOList;
  }

  /**
   * 从脆弱性风险的例外规则删除某个API的配置信息
   *
   * @param riskFragility	脆弱性风险信息
   * @author zhen.li
   * @date 2024/3/14 11:27
  */
  private void riskFragilityIgnoreRuleHandle(RiskFragility riskFragility) {
    PolicyFragility policyFragility = this.policyFragilityService.getById(riskFragility.getPolicyFragilityId());
    String policyFragilityIgnoreRule = policyFragility.getPolicyFragilityIgnoreRule();
    List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigs = JSON.parseArray(policyFragilityIgnoreRule,
        PolicyIgnoreRuleConfig.class);
    // 判断当前风险策略的例外规则是否为空，如果为空，就不需要处理
    if (CollUtil.isEmpty(policyIgnoreRuleConfigs)) {
      return;
    }
    // 风险对应的API资源ID
    String apiId = riskFragility.getApiId();
    // 判断当前系统内置例外规则是否存在
    List<PolicyIgnoreRuleConfig> ignoreRuleList = policyIgnoreRuleConfigs.stream()
        .filter(v -> SourceEnum.SYSTEM.equals(v.getIgnoreRuleSource()) &&
            PolicyIgnoreRuleClassEnum.API.equals(v.getIgnoreRuleClass()) &&
            v.getIgnoreValueList().contains(apiId))
        .toList();
    if (CollUtil.isEmpty(ignoreRuleList)) {
      return;
    }
    // 删除当前API的例外规则配置
    List<PolicyIgnoreRuleConfig> newPolicyIgnoreRuleConfigs = new LinkedList<>();
    for (PolicyIgnoreRuleConfig ignoreRuleConfig : policyIgnoreRuleConfigs) {
      if (SourceEnum.SYSTEM.equals(ignoreRuleConfig.getIgnoreRuleSource()) && PolicyIgnoreRuleClassEnum.API.equals(ignoreRuleConfig.getIgnoreRuleClass()) &&
          ignoreRuleConfig.getIgnoreValueList().contains(apiId)) {
        List<String> ignoreValueList = ignoreRuleConfig.getIgnoreValueList();
        // 如果当前例外规则ID配置集合大小为1，表明这一条就是当前的API，当前配置直接抛弃
        if (ignoreValueList.size() != 1) {
          ignoreValueList.remove(apiId);
          ignoreRuleConfig.setIgnoreValueList(ignoreValueList);
          newPolicyIgnoreRuleConfigs.add(ignoreRuleConfig);
        }
      } else {
        newPolicyIgnoreRuleConfigs.add(ignoreRuleConfig);
      }
    }
    policyFragility.setPolicyFragilityIgnoreRule(JSON.toJSONString(newPolicyIgnoreRuleConfigs));
    policyFragilityService.updateById(policyFragility);
  }

  /**
   * 脆弱性风险不再告警
   *
   * @param riskFragilityHandleBO 脆弱性风险处理业务类
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityVO
   * @author zhen.li
   * @date 2022/12/30 9:57
  */
  public RiskFragilityVO riskFragilityNoMoreAlarm(RiskFragilityHandleBO riskFragilityHandleBO) {
    RiskFragility riskFragility = this.baseMapper.selectById(riskFragilityHandleBO.getRiskFragilityId());
    if (riskFragility == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "1", "当前脆弱性风险ID");
    }
    // 脆弱性风险不再告警处理时，需要将当前脆弱性风险处理状态变更成已排除
    riskFragilityHandleBO.setRiskFragilityCurrHandleStatus(RiskFragilityHandleStatusEnum.EXCLUDED);
    riskFragilityHandleBO.setRiskFragilityCurrHandleComment("已排除该脆弱性风险");
    riskFragilityHandleBO.setIsNoMoreAlarm(YesNoEnum.YES.getValue());
    riskFragilityHandleBO.setHandleUserId("admin");
    ArrayList<RiskFragilityVO> riskFragilityVOS = this.batchHandleRiskFragility(riskFragilityHandleBO);
    return riskFragilityVOS.get(0);
  }

  /**
   * 脆弱性风险不再告警处理
   *
   * @param riskFragility 脆弱性风险信息
   * @author zhen.li
   * @date 2022/12/30 9:56
  */
  public void riskFragilityNoMoreAlarmHandle(RiskFragility riskFragility) {
    // 脆弱性风险策略ID
    String policyFragilityId = riskFragility.getPolicyFragilityId();
    // 脆弱性风险策略信息
    PolicyFragility policyFragility = policyFragilityService.getBaseMapper().selectById(policyFragilityId);
    String policyFragilityIgnoreRuleStr = policyFragility.getPolicyFragilityIgnoreRule();
    List<PolicyIgnoreRuleConfig> policyFragilityIgnoreRuleList = JSONObject.parseArray(policyFragilityIgnoreRuleStr, PolicyIgnoreRuleConfig.class);
    if (policyFragilityIgnoreRuleList == null) {
      policyFragilityIgnoreRuleList = new ArrayList<>();
    }
    // 判断当前系统内置例外规则是否已存在
    boolean isExistsFlag = false;
    List<PolicyIgnoreRuleConfig> ignoreRuleList = policyFragilityIgnoreRuleList.stream().filter(v -> SourceEnum.SYSTEM.equals(v.getIgnoreRuleSource()))
        .filter(v -> PolicyIgnoreRuleClassEnum.API.equals(v.getIgnoreRuleClass()) && v.getIgnoreValueList().contains(riskFragility.getApiId()))
        .collect(Collectors.toList());
    if (CollUtil.isNotEmpty(ignoreRuleList)) {
      isExistsFlag = true;
    }

    // 当系统内置例外规则不存在时，才去新增例外规则信息
    if (!isExistsFlag) {
      // 新增例外规则配置信息
      PolicyIgnoreRuleConfig policyFragilityIgnoreRule = new PolicyIgnoreRuleConfig();
      policyFragilityIgnoreRule.setIgnoreRuleSource(SourceEnum.SYSTEM);
      policyFragilityIgnoreRule.setIgnoreRuleClass(PolicyIgnoreRuleClassEnum.API);
      policyFragilityIgnoreRule.setIgnoreValueList(CollUtil.toList(riskFragility.getApiId()));
      policyFragilityIgnoreRuleList.add(policyFragilityIgnoreRule);
      policyFragility.setPolicyFragilityIgnoreRule(JSONUtil.toJsonStr(policyFragilityIgnoreRuleList));
      policyFragility.setUpdateTime(LocalDateTime.now());
      // 修改脆弱性风险策略信息
      policyFragilityService.getBaseMapper().updateById(policyFragility);
      // 修改脆弱性风险策略信息之后要触发Kafka推送给后台
      kafkaSender.sendMessage(POLICY_CONF_TOPIC, policyFragility);

      // 例外规则设置完成后，修改脆弱性风险的不再告警状态
      riskFragility.setIsNoMoreAlarm(YesNoEnum.YES.getValue());
      this.baseMapper.updateById(riskFragility);

      // 例外规则设置完成后，维护策略与API资源例外关联关系
      savePolicyResApiIgnoreRelation(policyFragilityId, riskFragility.getApiId());
    }
  }

  private void savePolicyResApiIgnoreRelation(String policyId, String apiId) {
    try {
      PolicyResApiIgnoreRelation relation = new PolicyResApiIgnoreRelation();
      relation.setApiId(apiId);
      relation.setPolicyId(policyId);
      relation.setPolicyClass(PolicyClassEnum.FRAGILITY);
      policyResApiIgnoreRelationService.save(relation);
    } catch (Exception e) {
      log.warn("策略与API资源例外关联关系已存在，无须新增关联关系");
    }
  }

  /**
   * 根据脆弱性风险策略ID查询风险策略相关信息
   *
   * @param policyFragilityId	脆弱性风险策略ID
   * @param riskFragilityId 脆弱性风险ID
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyInfoVO>
   * @author zhen.li
   * @date 2023/8/3 10:04
  */
  public ArrayList<RiskFragilityPolicyInfoVO> getRiskFragilityPolicyInfo(String policyFragilityId, String riskFragilityId) {
    return this.baseMapper.findRiskFragilityPolicyInfo(policyFragilityId, riskFragilityId);
  }

  /***
   * 根据风险策略分类
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyTypeAggregationVO>
   * @throws
   * @author dylan.zhang1
   * @date 2025/9/28 13:36
  */
  public ArrayList<RiskFragilityPolicyTypeAggregationVO> getRiskFragilityPolicyTypeAggregation(RiskFragilityQuery query) {
    ArrayList<RiskFragilityPolicyTypeAggregationVO> riskFragilityPolicyTypeAggregation = this.baseMapper.findRiskFragilityPolicyTypeAggregation(query);
    return riskFragilityPolicyTypeAggregation.stream().map(o -> o.setPolicyTypeName(PolicyFragilieyRiskTypeEnum.getEnumByValue(o.getPolicyFragilityRiskType()).getDesc())).collect(Collectors.toCollection(ArrayList::new));
  }

  /**
   * 手动执行脆弱性风险AI解读
   *
   * @param riskFragilityId	脆弱性风险ID
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityVO
   *
   * @author zhen.li
   * @date 2025/12/15 11:20
  */
  public RiskFragilityVO riskFragilityAiInterpretation(String riskFragilityId) {
    RiskFragilityAiInterpretationBO aiInterpretationNeedInfo = this.baseMapper.findRiskFragilityAiInterpretationNeedInfo(
        riskFragilityId);
    if (null == aiInterpretationNeedInfo) {
      log.warn("{} 没有找到对应脆弱性AI解读需要的信息", riskFragilityId);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.HENGNAO_API_CALL_FAILED, "没有找到对应脆弱性AI解读需要的信息");
    }
    String apiId = aiInterpretationNeedInfo.getApiId();
    AlarmLogEvent alarmLogEvent = new AlarmLogEvent();
    BeanUtils.copyProperties(aiInterpretationNeedInfo, alarmLogEvent);
    this.riskFragilityCallHengnaoApiService.executeRiskFragilityCallHengnaoApi(apiId, riskFragilityId, alarmLogEvent);
    return this.baseMapper.findRiskFragilityById(riskFragilityId);
  }

}

