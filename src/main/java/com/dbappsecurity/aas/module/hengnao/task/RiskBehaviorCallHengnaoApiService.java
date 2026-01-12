package com.dbappsecurity.aas.module.hengnao.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.BehaviorQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditVO;
import com.dbappsecurity.aas.module.audit.log.entity.json.RiskBehaviorId2BehaviorQueryConverter;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditMapper;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.entity.riskbehavior.AccountBruteForceBO;
import com.dbappsecurity.aas.module.hengnao.entity.riskbehavior.AccountReceiveDataOver10000InSingleDayBO;
import com.dbappsecurity.aas.module.hengnao.entity.riskbehavior.HengnaoRiskBehaviorAnalysis;
import com.dbappsecurity.aas.module.hengnao.entity.riskbehavior.HengnaoRiskBehaviorAnalysisResult;
import com.dbappsecurity.aas.module.hengnao.entity.riskbehavior.HengnaoRiskTypeEnum;
import com.dbappsecurity.aas.module.hengnao.entity.riskbehavior.ReqPacketInfoVO;
import com.dbappsecurity.aas.module.hengnao.entity.riskbehavior.UserAgentInfoVO;
import com.dbappsecurity.aas.module.hengnao.mapper.HengnaoRiskBehaviorAnalysisMapper;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoService;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAnalyzeQuery;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleLog;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorUADistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorHandleLogMapper;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorService;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityAiInterpretationMaliciousEnum;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

/**
 * 行为风险调用恒脑API服务类
 *
 * @author zhen.li
 * @ClassName RiskBehaviorCallHengnaoApiService.java
 * @createTime 2024/10/22 15:26:00
 */
@Slf4j
@Service
public class RiskBehaviorCallHengnaoApiService {

  private final HengnaoService hengnaoService;
  private final LogAuditMapper logAuditMapper;
  private final RiskBehaviorService riskBehaviorService;
  private final HengnaoRiskBehaviorAnalysisMapper hengnaoRiskBehaviorAnalysisMapper;
  private final RiskBehaviorHandleLogMapper riskBehaviorHandleLogMapper;

  public RiskBehaviorCallHengnaoApiService(HengnaoService hengnaoService, LogAuditMapper logAuditMapper,
      @Lazy RiskBehaviorService riskBehaviorService, HengnaoRiskBehaviorAnalysisMapper hengnaoRiskBehaviorAnalysisMapper,
      RiskBehaviorHandleLogMapper riskBehaviorHandleLogMapper) {
    this.hengnaoService = hengnaoService;
    this.logAuditMapper = logAuditMapper;
    this.riskBehaviorService = riskBehaviorService;
    this.hengnaoRiskBehaviorAnalysisMapper = hengnaoRiskBehaviorAnalysisMapper;
    this.riskBehaviorHandleLogMapper = riskBehaviorHandleLogMapper;
  }

  /**
   * 获取恒脑系统配置
   */
  public HengnaoDbConfig getHengnaoDbConfig() {
    return this.hengnaoService.getHengnaoDbConfig();
  }

  /**
   * 获得行为风险相关的请求报文
   *
   * @param riskBehaviorId 行为风险ID
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/10/22 17:22
   */
  public String prepareRequest(String riskBehaviorId) {
    RiskBehavior riskBehavior = this.riskBehaviorService.getById(riskBehaviorId);
    // 行为风险策略类型
    String policyBehaviorId = riskBehavior.getPolicyBehaviorId();
    String policyBehaviorName = riskBehavior.getPolicyBehaviorName();
    if (HengnaoRiskTypeEnum.ACCOUNT_BRUTE_FORCE.getValue().equals(policyBehaviorId)) {
      return this.getAccountBruteForceRequest(riskBehaviorId, policyBehaviorName);
    }
    if (HengnaoRiskTypeEnum.ACCOUNT_RECEIVE_DATA_OVER_10000_IN_SINGLE_DAY.getValue().equals(policyBehaviorId)) {
      return this.getAccountReceiveDataOver10000InSingleDayRequest(riskBehaviorId, policyBehaviorName);
    }
    return null;
  }

  /**
   * 获取账号暴力破解请求报文
   *
   * @param riskBehaviorId     行为风险ID
   * @param policyBehaviorName 行为风险策略名称
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/10/22 16:38
   */
  private String getAccountBruteForceRequest(String riskBehaviorId, String policyBehaviorName) {
    // 获得恒脑系统配置
    HengnaoDbConfig hengnaoDbConfig = this.getHengnaoDbConfig();
    // 账号暴力破解每批次报文条数
    Integer accountBruteForcePacketCount = hengnaoDbConfig.getAccountBruteForcePacketCount();
    // 获取风险详情信息
    LogAuditQuery logAuditQuery = new LogAuditQuery();
    BehaviorQueryCondition behaviorQueryCondition = new RiskBehaviorId2BehaviorQueryConverter().convert(riskBehaviorId);
    logAuditQuery.setBehaviorQueryCondition(behaviorQueryCondition);
    List<String> targetFields = CollUtil.toList("info", "httpInfo");
    logAuditQuery.setTargetFields(targetFields);
    Page page = new Page<>().setSize(accountBruteForcePacketCount).setCurrent(1);
    Page<LogAuditVO> pages = this.logAuditMapper.findLogAuditPage(page, logAuditQuery);
    if (CollUtil.isEmpty(pages.getRecords())) {
      return null;
    }
    AccountBruteForceBO accountBruteForce = new AccountBruteForceBO();
    // 设置行为风险ID
    accountBruteForce.setRiskBehaviorId(riskBehaviorId);
    // 设置风险类型
    accountBruteForce.setRiskType(policyBehaviorName);
    List<ReqPacketInfoVO> reqPacketList = new ArrayList<>();
    for (LogAuditVO logAudit : pages.getRecords()) {
      ReqPacketInfoVO reqPacketInfoVO = new ReqPacketInfoVO()
          .setAuditId(logAudit.getAuditId())
          .setReqLine(logAudit.getReqLine())
          .setReqHeaderAll(logAudit.getReqHeaderAll())
          .setReqBody(logAudit.getReqBody());
      reqPacketList.add(reqPacketInfoVO);
    }
    // 设置请求信息
    accountBruteForce.setRequest(reqPacketList);
    return JSON.toJSONString(accountBruteForce);
  }

  /**
   * 获得账号获取数据单日超过10000请求报文
   *
   * @param riskBehaviorId     行为风险ID
   * @param policyBehaviorName 行为风险策略名称
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/10/22 17:21
   */
  private String getAccountReceiveDataOver10000InSingleDayRequest(String riskBehaviorId, String policyBehaviorName) {
    // 获取风险关联的UA信息
    RiskBehaviorAnalyzeQuery query = new RiskBehaviorAnalyzeQuery().setRiskBehaviorId(riskBehaviorId);
    // 默认查询最近7天的数据
    LocalDateTime endTime = LocalDateTime.now();
    LocalDateTime startTime = endTime.minusDays(7);
    query.setStartTime(LocalDateTimeUtil.toEpochMilli(startTime));
    query.setEndTime(LocalDateTimeUtil.toEpochMilli(endTime));
    ArrayList<RiskBehaviorUADistributionVO> uaDistributionList = riskBehaviorService.riskBehaviorAnalyzeUserAgentDistributionForHengnao(
        query);
    if (CollUtil.isEmpty(uaDistributionList)) {
      return null;
    }
    AccountReceiveDataOver10000InSingleDayBO accountReceiveDataOver10000InSingleDay = new AccountReceiveDataOver10000InSingleDayBO();
    // 设置行为风险ID
    accountReceiveDataOver10000InSingleDay.setRiskBehaviorId(riskBehaviorId);
    // 设置风险类型
    accountReceiveDataOver10000InSingleDay.setRiskType(policyBehaviorName);
    // 审计日志总数
    Long totalNum = 0L;
    // 设置UA信息
    List<UserAgentInfoVO> userAgent = new ArrayList<>();
    for (RiskBehaviorUADistributionVO vo : uaDistributionList) {
      UserAgentInfoVO userAgentInfoVO = new UserAgentInfoVO();
      userAgentInfoVO.setUserAgentName(vo.getRiskBehaviorUAName());
      userAgentInfoVO.setUserAgentNum(vo.getRiskBehaviorUANum());
      userAgent.add(userAgentInfoVO);
      totalNum += vo.getRiskBehaviorUANum();
    }
    accountReceiveDataOver10000InSingleDay.setUserAgent(userAgent);
    accountReceiveDataOver10000InSingleDay.setTotalNum(totalNum);
    return JSON.toJSONString(accountReceiveDataOver10000InSingleDay);
  }

  public void analysisResultHandle(HengnaoRiskBehaviorAnalysisResult analysisResult) {
    // 是否启用AI自动纠偏
    HengnaoDbConfig hengnaoDbConfig = getHengnaoDbConfig();
    boolean aiAutoCorrectEnable = StatusEnum.ENABLE.getValue().equals(hengnaoDbConfig.getAiAutoCorrectEnable());
    this.updateRiskBehaviorRecord(aiAutoCorrectEnable, analysisResult);
  }

  private void updateRiskBehaviorRecord(boolean aiAutoCorrectEnable, HengnaoRiskBehaviorAnalysisResult analysisResult) {
    // 研判结果
    RiskFragilityAiInterpretationMaliciousEnum analysisConclusion = RiskFragilityAiInterpretationMaliciousEnum.getByDesc(
        analysisResult.getAnalysis_conclusion());
    // 研判理由
    String analysisReason = analysisResult.getAnalysis_reason();
    // 如果开启了AI自动纠偏且恒脑判断为风险行为，则进行AI自动纠偏,将该条风险改为已排除,并备注: 经大模型分析为误报
    boolean excludedFlag = RiskFragilityAiInterpretationMaliciousEnum.MALICIOUS.equals(analysisConclusion);
    // 获得当前行为风险
    RiskBehavior riskBehavior = this.riskBehaviorService.getById(analysisResult.getRiskBehaviorId());
    if (aiAutoCorrectEnable && !excludedFlag) {
      // 更新缓存数据
      riskBehavior.setRiskBehaviorCurrHandleTime(LocalDateTime.now())
          .setRiskBehaviorCurrHandleUserId("admin")
          .setRiskBehaviorCurrHandleStatus(RiskBehaviorHandleStatusEnum.EXCLUDED)
          .setRiskBehaviorCurrHandleComment("经大模型分析为误报");
    }
    // 更新行为风险数据
    String aiInterpretationAnalysisReason = CharSequenceUtil.isNotEmpty(analysisReason) ?
        analysisReason.replace("0x00", "").replace("0x", "") : null;
    riskBehavior.setAiInterpretationAnalysisConclusion(analysisConclusion)
        .setAiInterpretationAnalysisReason(aiInterpretationAnalysisReason)
        .setAiInterpretationOtherRisk(analysisResult.getOther_risk())
        .setAiInterpretationOtherRiskReason(analysisResult.getOther_risk_reason());
    List<String> otherRiskReqId = analysisResult.getOther_risk_req_id();
    if (CollUtil.isNotEmpty(otherRiskReqId)) {
      riskBehavior.setAiInterpretationAuditId(StrUtil.join(",", otherRiskReqId));
    }

    this.riskBehaviorService.updateById(riskBehavior);
    // 将风险改为已排除后,需要保存一条风险处理记录
    if (aiAutoCorrectEnable && !excludedFlag
        && RiskBehaviorHandleStatusEnum.EXCLUDED.equals(riskBehavior.getRiskBehaviorCurrHandleStatus())) {
      RiskBehaviorHandleLog riskBehaviorHandleLog = new RiskBehaviorHandleLog()
          .setRiskBehaviorId(riskBehavior.getRiskBehaviorId())
          .setRiskBehaviorHandleUserId("admin")
          .setRiskBehaviorHandleTime(LocalDateTime.now())
          .setRiskBehaviorHandleStatus(RiskBehaviorHandleStatusEnum.EXCLUDED)
          .setRiskBehaviorHandleComment("经大模型分析为误报");
      this.riskBehaviorHandleLogMapper.insert(riskBehaviorHandleLog);
      // 更新策略的例外规则
      this.riskBehaviorService.updateBatchPolicyBehaviorIgnoreRule(CollUtil.toList(riskBehavior));
    }
  }

  /**
   * 保存恒脑风险行为分析记录
   *
   * @param policyBehaviorName 行为风险策略名称
   * @param statusCode         状态码
   * @param apiCallLogId       恒脑接口调用日志ID
   * @param analysisResult     分析结果
   *
   * @author zhen.li
   * @date 2024/10/23 13:45
   */
  public void saveHengnaoRiskBehaviorAnalysisRecord(String policyBehaviorName, String statusCode, String apiCallLogId, String riskBehaviorId,
      HengnaoRiskBehaviorAnalysisResult analysisResult) {
    try {
      HengnaoRiskBehaviorAnalysis hengnaoRiskBehaviorAnalysis = new HengnaoRiskBehaviorAnalysis();
      List<String> otherRiskReqId = analysisResult.getOther_risk_req_id();
      hengnaoRiskBehaviorAnalysis.setHengnaoApiCallLogId(apiCallLogId)
          .setRiskBehaviorId(riskBehaviorId)
          .setAuditId(StrUtil.join(",", otherRiskReqId))
          .setPolicyBehaviorName(policyBehaviorName)
          .setAnalysisConclusion(analysisResult.getAnalysis_conclusion())
          .setAnalysisReason(analysisResult.getAnalysis_reason())
          .setOtherRisk(analysisResult.getOther_risk())
          .setOtherRiskReason(analysisResult.getOther_risk_reason())
          .setStatusCode(statusCode);
      // 将行为风险经恒脑研判结果保存到数据库
      this.hengnaoRiskBehaviorAnalysisMapper.insert(hengnaoRiskBehaviorAnalysis);
    } catch (Exception e) {
      log.error("保存恒脑风险行为分析记录失败", e);
    }
  }

}
