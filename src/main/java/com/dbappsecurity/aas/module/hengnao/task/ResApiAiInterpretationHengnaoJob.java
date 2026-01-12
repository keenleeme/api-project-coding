package com.dbappsecurity.aas.module.hengnao.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationReqData;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoCallLogResult;
import com.dbappsecurity.aas.module.hengnao.mapper.CorrectDeviationSensitiveApiMapper;
import com.dbappsecurity.aas.module.hengnao.mapper.HengnaoMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiAiInterpretationBO;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * API资源AI解读恒脑任务
 *
 * @author zhen.li
 * @ClassName ResApiAiInterpretationHengnaoJob.java
 * @createTime 2024/4/23 16:12:00
 */
@Slf4j
@Component
public class ResApiAiInterpretationHengnaoJob extends ScanSensitiveApiInfoHengnaoJob {

  public ResApiAiInterpretationHengnaoJob(HengnaoMapper hengnaoMapper,
      CorrectDeviationSensitiveApiMapper correctDeviationSensitiveApiMapper,
      ResApiService resApiService) {
    super(hengnaoMapper, correctDeviationSensitiveApiMapper, resApiService);
  }

  /**
   * API资源AI解读
   *
   * @param aiInterpretation API资源AI解读实例
   *
   * @author zhen.li
   * @date 2024/4/24 14:46
   */
  public ResApi aiInterpretation(ResApiAiInterpretationBO aiInterpretation) {
    // 准备请求参数
    log.debug("API资源API打标-apiId: {},准备请求参数", aiInterpretation.getApiId());
    // 审计日志ID
    String auditId = aiInterpretation.getAuditLogId();
    List<String> request = prepareRequest(aiInterpretation.getApiId(), auditId);
    if (CollUtil.isEmpty(request)) {
      log.warn("{}-没有找到满足条件的审计日志", aiInterpretation.getApiId());
     return null;
    }
    List<String> responseList = new ArrayList<>();
    // API调用日志ID,随机取一条返回ID
    List<JSONObject> rspJsonList = new ArrayList<>();
    for (String req : request) {
      // 调用恒脑API接口
      log.debug("API资源API打标-{}-{},调用恒脑API接口", hengnaoApiPath(), hengnaoApiDesc().getDesc());
      HengnaoCallLogResult callLogResult = execAndSaveApiCallLog(req);
      String response = callLogResult.getResponse();
      String apiCallLogId = callLogResult.getApiCallLogId();
      if (response != null) {
        JSONObject responseData = JSON.parseObject(response);
        rspJsonList.add(responseData);
        if (responseData == null || !"0".equals(responseData.getString("code"))) {
          log.warn("API资源API打标-响应结果为空或响应结果异常,{}", response);
          continue;
        }
        // 处理响应结果
        handleData(req, response, apiCallLogId, false);
        responseList.add(response);
        // 获取该条请求的审计日志ID
        if (CharSequenceUtil.isBlank(auditId)) {
          CorrectDeviationReqData reqData = JSON.parseObject(req, CorrectDeviationReqData.class);
          auditId = reqData.getAuditId();
        }
      }
    }
    if (CollUtil.isEmpty(responseList)) {
      StringBuilder exceptionMsg = new StringBuilder("恒脑API打标调用失败 ");
      for (JSONObject jsonObject : rspJsonList) {
        if (jsonObject != null) {
          exceptionMsg.append(jsonObject.getString("msg"));
          break;
        }
      }
      throw ServiceExceptionUtil.buildException(ExceptionEnum.HENGNAO_API_CALL_FAILED, exceptionMsg);
    }
    // 聚合AI解读结果,并更新API数据
    return aggregateResponse(responseList, aiInterpretation.getApiId(), auditId);
  }


}
