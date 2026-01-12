package com.dbappsecurity.aas.module.hengnao.task;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiDescEnum;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoCallLogResult;
import com.dbappsecurity.aas.module.hengnao.entity.riskbehavior.HengnaoRiskBehaviorAnalysisResult;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 行为风险研判解读恒脑任务
 *
 * @author zhen.li
 * @ClassName RiskBehaviorAiInterpretationHengnaoJob.java
 * @createTime 2024/10/22 14:10:00
 */
@Slf4j
@Component
public class RiskBehaviorAiInterpretationHengnaoJob extends IntelligenceServiceHengnaoJob {

  private final RiskBehaviorCallHengnaoApiService riskBehaviorCallHengnaoApiService;

  public RiskBehaviorAiInterpretationHengnaoJob(RiskBehaviorCallHengnaoApiService riskBehaviorCallHengnaoApiService) {
    this.riskBehaviorCallHengnaoApiService = riskBehaviorCallHengnaoApiService;
  }

  /**
   * 恒脑API接口描述
   */
  @Override
  public HengnaoApiDescEnum hengnaoApiDesc() {
    return HengnaoApiDescEnum.RISK_BEHAVIOR_JUDGE;
  }

  /**
   * 智能体ID在系统配置内的key
   *
   * @author zhen.li
   * @date 2024/4/8 14:31
   */
  @Override
  protected String intelligenceKey() {
    return "riskBehaviorJudgeId";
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
        log.warn("智能体接口-行为风险研判-响应报文: {} 没有data字段，跳过", response);
        return;
      }
      JSONObject reqJson = JSON.parseObject(request);
      // 行为风险ID
      String riskBehaviorId = reqJson.getString("riskBehaviorId");
      // 行为风险策略名称
      String policyBehaviorName = reqJson.getString("risk_type");
      JSONObject results = data.getJSONObject("results");
      if (results == null || results.isEmpty()) {
        log.warn("智能体接口-行为风险研判-响应报文，返回结果results为空，跳过");
        return;
      }
      // 封装响应结果
      HengnaoRiskBehaviorAnalysisResult analysisResult = this.wrapperAnalysisResult(results, riskBehaviorId);
      // 恒脑分析结果处理
      this.riskBehaviorCallHengnaoApiService.analysisResultHandle(analysisResult);
      // 保存恒脑分析结果
      this.riskBehaviorCallHengnaoApiService.saveHengnaoRiskBehaviorAnalysisRecord(policyBehaviorName, statusCode, apiCallLogId, riskBehaviorId, analysisResult);
    } catch (Exception e) {
      log.error("智能体接口-行为风险研判-处理响应报文异常", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.HENGNAO_API_CALL_FAILED, (Object) "返回响应报文格式异常");
    }
  }

  private HengnaoRiskBehaviorAnalysisResult wrapperAnalysisResult(JSONObject results, String riskBehaviorId) {
    String resultKey = results.getString("result_key");
    HengnaoRiskBehaviorAnalysisResult analysisResult = JSON.parseObject(resultKey, HengnaoRiskBehaviorAnalysisResult.class);
    analysisResult.setRiskBehaviorId(riskBehaviorId);
    return analysisResult;
  }

  public void riskBehaviorJudge(String riskBehaviorId) {
    long startMills = System.currentTimeMillis();
    log.debug("智能体接口-行为风险研判-{},调用恒脑服务分析接口开始", riskBehaviorId);
    String request = this.riskBehaviorCallHengnaoApiService.prepareRequest(riskBehaviorId);
    if (StrUtil.isBlank(request)) {
      log.error("智能体接口-行为风险研判-{},获取恒脑请求参数为空,结束调用恒脑服务分析接口", riskBehaviorId);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.HENGNAO_API_CALL_FAILED, (Object) "获取恒脑请求参数为空,结束调用恒脑服务分析接口");
    }
    // 调用恒脑API接口
    log.debug("智能体接口-行为风险研判-{},调用恒脑服务分析接口", riskBehaviorId);
    HengnaoCallLogResult callLogResult = execAndSaveApiCallLog(request);
    String response = callLogResult.getResponse();
    String apiCallLogId = callLogResult.getApiCallLogId();
    // 处理响应结果
    if (response != null) {
      JSONObject responseData = JSON.parseObject(response);
      log.debug("智能体接口-行为风险研判-{},处理响应结果", riskBehaviorId);
      if (responseData == null || !"0".equals(responseData.getString("code"))) {
        log.warn("智能体接口-行为风险研判-响应结果为空或响应结果异常,{}", response);
        log.debug("智能体接口-行为风险研判-{}, 调用恒脑服务分析接口结束, 耗时: {} ms", riskBehaviorId,
            System.currentTimeMillis() - startMills);
        String expMsg = responseData != null ? responseData.getString("msg") : "行为风险研判接口调用失败";
        throw ServiceExceptionUtil.buildException(ExceptionEnum.HENGNAO_API_CALL_FAILED, (Object) expMsg);
      }
      processResponse(request, response, apiCallLogId);
    }
    log.debug("智能体接口-行为风险研判-{}, 调用恒脑服务分析接口结束, 耗时: {} ms", riskBehaviorId,
        System.currentTimeMillis() - startMills);
  }

}
