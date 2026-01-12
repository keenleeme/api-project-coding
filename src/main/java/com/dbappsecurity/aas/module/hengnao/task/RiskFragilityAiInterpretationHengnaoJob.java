package com.dbappsecurity.aas.module.hengnao.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.hengnao.entity.AnalysisResult;
import com.dbappsecurity.aas.module.hengnao.entity.AnalysisResult.AttackJudge;
import com.dbappsecurity.aas.module.hengnao.entity.AnalysisResult.IntentJudge;
import com.dbappsecurity.aas.module.hengnao.entity.AnalysisResult.PayloadAnalyze;
import com.dbappsecurity.aas.module.hengnao.entity.AnalysisResult.SuccessJudge;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationReqData;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiDescEnum;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoCallLogResult;
import com.dbappsecurity.aas.module.hengnao.entity.ReqRspResultData;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityAiInterpretationMaliciousEnum;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 脆弱性风险研判解读恒脑任务
 *
 * @author zhen.li
 * @ClassName RiskFragilityAiInterpretationHengnaoJon.java
 * @createTime 2024/6/26 14:10:00
 */
@Slf4j
@Component
public class RiskFragilityAiInterpretationHengnaoJob extends IntelligenceServiceHengnaoJob {

  private final RiskFragilityMapper riskFragilityMapper;
  private final CheckVulnerabilityHengnaoJob checkVulnerabilityHengnaoJob;

  public RiskFragilityAiInterpretationHengnaoJob(
      RiskFragilityMapper riskFragilityMapper, CheckVulnerabilityHengnaoJob checkVulnerabilityHengnaoJob) {
    this.riskFragilityMapper = riskFragilityMapper;
    this.checkVulnerabilityHengnaoJob = checkVulnerabilityHengnaoJob;
  }

  /**
   * 恒脑API接口描述
   */
  @Override
  public HengnaoApiDescEnum hengnaoApiDesc() {
    return HengnaoApiDescEnum.RISK_FRAGILITY_JUDGE;
  }

  /**
   * 智能体ID在系统配置内的key
   *
   * @author zhen.li
   * @date 2024/4/8 14:31
   */
  @Override
  protected String intelligenceKey() {
    return "riskFragilityJudgeId";
  }

  /**
   * 准备请求参数
   */
  @Override
  public List<String> prepareRequest(LocalDateTime startTime, LocalDateTime endTime, Long maxResId) {
    return new ArrayList<>();
  }

  /**
   * 处理响应结果
   *
   * @param request      请求参数
   * @param response     恒脑API响应结果
   * @param apiCallLogId API调用记录ID
   */
  @Override
  public void processResponse(String request, String response, String apiCallLogId) {
    try {
      JSONObject responseData = JSON.parseObject(response);
      // 解析响应结果
      // 状态码
      String statusCode = responseData.getString("code");
      JSONObject data = responseData.getJSONObject("data");
      if (data == null) {
        log.warn("智能体接口-脆弱性风险研判-响应报文: {} 没有data字段，跳过", response);
        return;
      }
      CorrectDeviationReqData reqData = JSON.parseObject(request, CorrectDeviationReqData.class);
      String riskFragilityId = reqData.getRiskFragilityId();
      JSONObject results = data.getJSONObject("results");
      if (results == null || results.isEmpty()) {
        log.warn("智能体接口-脆弱性风险研判-响应报文，返回结果results为空，跳过");
        return;
      }
      // 封装响应结果
      AnalysisResult analysisResult = this.wrapperAnalysisResult(results, riskFragilityId);
      // 处理非法空字符
      this.handleNullStr(analysisResult);
      // 恒脑分析结果处理
      this.checkVulnerabilityHengnaoJob.analysisResultHandle(reqData, analysisResult);
      this.checkVulnerabilityHengnaoJob.saveRiskFragilityCorrection(reqData, statusCode, apiCallLogId, analysisResult);
    } catch (Exception e) {
      log.error("智能体接口-脆弱性风险研判-处理响应报文异常", e);
    }
  }

  private AnalysisResult wrapperAnalysisResult(JSONObject results, String riskFragilityId) {
    // 是否为合规策略
    String isRightStrategy = results.getString("is_right_strategy");
    int isMalicious = RiskFragilityAiInterpretationMaliciousEnum.getValue(isRightStrategy);
    // 风险研判理由描述
    String result = results.getString("reason");
    // 风险研判处置建议
    String advisor = results.getString("advisor");
    AnalysisResult analysisResult = new AnalysisResult();
    analysisResult.setAttackJudge(new AttackJudge().setIsMalicious(isMalicious));
    analysisResult.setResult(result);
    analysisResult.setAdvisor(advisor);
    // 查询脆弱性风险详情
    RiskFragility riskFragility = this.riskFragilityMapper.selectById(riskFragilityId);
    // 0：成功 1：失败 2：未知 默认为成功
    int successJudge = 0;
    if (riskFragility != null) {
      // 1:成功，0:失败, 2:尝试
      Integer riskFragilityRspSuccess = riskFragility.getRiskFragilityRspSuccess();
      successJudge = riskFragilityRspSuccess == 2 ? 2 : riskFragilityRspSuccess == 1 ? 0 : 1;
    }
    analysisResult.setSuccessJudge(new SuccessJudge().setIsSuccess(successJudge));
    analysisResult.setPayloadAnalyze(new PayloadAnalyze().setAnalyze(result));
    analysisResult.setIntentJudge(new IntentJudge().setAttackIntent(isMalicious == 2 ? "真实攻击" : "正常业务"));
    return analysisResult;
  }

  private String prepareRequest(String apiId, String riskFragilityId, AlarmLogEvent alarmLogEvent) {
    ReqRspResultData reqRspResultData = new ReqRspResultData().setRiskFragilityId(riskFragilityId)
        .setApiId(apiId)
        .setPolicyId(alarmLogEvent.getPolicyId())
        .setAlarmId(String.valueOf(alarmLogEvent.getAlarmId()))
        .setReqBody(alarmLogEvent.getReqBody())
        .setReqLine(alarmLogEvent.getReqLine())
        .setReqHeaderAll(JSON.toJSONString(alarmLogEvent.getReqHeaderAll()))
        .setRspBody(alarmLogEvent.getRspBody())
        .setRspLine(alarmLogEvent.getRspLine())
        .setRspHeaderAll(JSON.toJSONString(alarmLogEvent.getRspHeaderAll()));
    CorrectDeviationReqData reqData = wrapperReqData(reqRspResultData);
    reqData.setStrategy(alarmLogEvent.getAlarmName());
    return JSON.toJSONString(reqData);
  }

  public void riskFragilityJudge(String apiId, String riskFragilityId, AlarmLogEvent alarmLogEvent) {
    long startMills = System.currentTimeMillis();
    log.debug("智能体接口-脆弱性风险研判-{},调用恒脑服务分析接口开始", riskFragilityId);
    String request = prepareRequest(apiId, riskFragilityId, alarmLogEvent);
    // 调用恒脑API接口
    log.debug("智能体接口-脆弱性风险研判-{},调用恒脑服务分析接口", riskFragilityId);
    HengnaoCallLogResult callLogResult = execAndSaveApiCallLog(request);
    String response = callLogResult.getResponse();
    String apiCallLogId = callLogResult.getApiCallLogId();
    // 处理响应结果
    if (response != null) {
      JSONObject responseData = JSON.parseObject(response);
      log.debug("智能体接口-脆弱性风险研判-{},处理响应结果", riskFragilityId);
      if (responseData == null || !"0".equals(responseData.getString("code"))) {
        log.warn("智能体接口-脆弱性风险研判-响应结果为空或响应结果异常,{}", response);
        log.debug("智能体接口-脆弱性风险研判-{}, 调用恒脑服务分析接口结束, 耗时: {} ms", riskFragilityId,
            System.currentTimeMillis() - startMills);
        return;
      }
      processResponse(request, response, apiCallLogId);
      // 向告警事件中添加恒脑分析结果，脆弱性风险是否AI判断已排除
      this.fillAlarmLogEvent(alarmLogEvent, responseData);
    }
    log.debug("智能体接口-脆弱性风险研判-{}, 调用恒脑服务分析接口结束, 耗时: {} ms", riskFragilityId,
        System.currentTimeMillis() - startMills);
  }

  private void fillAlarmLogEvent(AlarmLogEvent alarmLogEvent, JSONObject responseData) {
    JSONObject data = responseData.getJSONObject("data");
    if (data != null) {
      // 是否启用AI自动纠偏
      boolean aiAutoCorrectEnable = getAiAutoCorrectEnable();
      JSONObject results = data.getJSONObject("results");
      if (results != null && !results.isEmpty()) {
        // 是否为合规风险，取反则为已排除风险
        Boolean isRightStrategy = results.getBoolean("is_right_strategy");
        alarmLogEvent.setAiInterpretationExcluded(aiAutoCorrectEnable && !isRightStrategy);
      }
    }
  }


}
