package com.dbappsecurity.aas.module.hengnao.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoCallLogResult;
import com.dbappsecurity.aas.module.hengnao.mapper.CorrectDeviationApiMapper;
import com.dbappsecurity.aas.module.hengnao.mapper.HengnaoMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiAiInterpretationBO;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;

/**
 * API资源AI研判恒脑任务
 *
 * @author zhen.li
 * @ClassName ResApiAiIdentidyHengnaoJob.java
 * @createTime 2024/5/15 14:47:00
 */
@Slf4j
@Component
public class ResApiAiIdentifyHengnaoJob extends IdentifyApiHengnaoJob {

  private final ResApiService resApiService;

  public ResApiAiIdentifyHengnaoJob(HengnaoMapper hengnaoMapper, CorrectDeviationApiMapper correctDeviationApiMapper,
      ResApiService resApiService, ScanSensitiveApiInfoHengnaoJob scanSensitiveApiInfoHengnaoJob,
      ResApiService resApiService1) {
    super(hengnaoMapper, correctDeviationApiMapper, resApiService, scanSensitiveApiInfoHengnaoJob);
    this.resApiService = resApiService1;
  }

  public ResApi aiInterpretation(ResApiAiInterpretationBO aiInterpretation) {
    String apiId = aiInterpretation.getApiId();
    // 准备请求参数
    log.debug("API资源API研判-apiId: {},准备请求参数", apiId);
    List<String> request = prepareRequest(apiId, aiInterpretation.getAuditLogId());
    int isApiCount = 0;
    String isApiAnalysis = null;
    // API调用日志ID,随机取一条返回ID
    for (String req : request) {
      // 调用恒脑API接口
      log.debug("API资源API研判-{}-{},调用恒脑API接口", hengnaoApiPath(), hengnaoApiDesc().getDesc());
      HengnaoCallLogResult callLogResult = execAndSaveApiCallLog(req);
      String response = callLogResult.getResponse();
      String apiCallLogId = callLogResult.getApiCallLogId();
      if (response != null) {
        JSONObject responseData = JSON.parseObject(response);
        if (responseData == null || !"0".equals(responseData.getString("code"))) {
          log.warn("API资源API研判-响应结果为空或响应结果异常,{}", response);
          continue;
        }
        // 处理响应结果
        Pair<Boolean, String> pair = parseResponse(apiId, response, apiCallLogId);
        if (Boolean.TRUE.equals(pair.getLeft())) {
          isApiCount++;
          isApiAnalysis = pair.getRight();
        }
      }
    }
    // 聚合AI研判结果,并更新API数据
    return aggregateResponse(isApiCount, isApiAnalysis, request.size(), apiId);
  }

  private Pair<Boolean, String> parseResponse(String apiId, String response, String apiCallLogId) {
    JSONObject responseData = JSON.parseObject(response);
    // 状态码
    String statusCode = responseData.getString("code");
    // 智能体执行结果
    JSONObject data = responseData.getJSONObject("data");
    if (data == null) {
      log.warn("识别API-响应报文: {} data字段为空，跳过", response);
      return Pair.of(true, null);
    }
    // 智能体解析信息
    JSONObject results = data.getJSONObject("results");
    if (results == null || results.isEmpty()) {
      log.warn("识别API-响应报文: {} results字段为空，跳过", response);
      return Pair.of(true, null);
    }
    // 是否为API结果
    boolean isApi = results.getBoolean("api");
    // 是否为API分析结果
    String isApiAnalysis = results.getString("reason");
    // 保存到API纠偏表中
    saveCorrectDeviationApi(apiId, apiCallLogId, statusCode, isApi, isApiAnalysis);
    return Pair.of(isApi, isApiAnalysis);
  }

  private ResApi aggregateResponse(int isApiCount, String isApiAnalysis, int requestSize, String apiId) {
    ResApi resApi = this.resApiService.getById(apiId);
    if (resApi != null) {
      int ceil = (int) Math.ceil((double) requestSize / 2);
      resApi.setAiInterpretationIsApi(isApiCount >= ceil ? 1 : 0);
      resApi.setAiInterpretationIsApiAnalysis(isApiAnalysis);
      this.resApiService.updateById(resApi);
    }
    return resApi;
  }

}
