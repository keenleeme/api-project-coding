package com.dbappsecurity.aas.module.hengnao.task;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApi;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationReqData;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiDescEnum;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoHandleStatusEnum;
import com.dbappsecurity.aas.module.hengnao.mapper.CorrectDeviationApiMapper;
import com.dbappsecurity.aas.module.hengnao.mapper.HengnaoMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiBO;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 识别API恒脑任务处理类
 *
 * @author zhen.li
 * @ClassName IdentifyApiHengnaoJob.java
 * @createTime 2024/4/1 16:22:00
 */
@Slf4j
@Component
public class IdentifyApiHengnaoJob extends IntelligenceServiceHengnaoJob {

  private final HengnaoMapper hengnaoMapper;
  private final CorrectDeviationApiMapper correctDeviationApiMapper;
  private final ResApiService resApiService;
  private final ScanSensitiveApiInfoHengnaoJob scanSensitiveApiInfoHengnaoJob;

  public IdentifyApiHengnaoJob(HengnaoMapper hengnaoMapper, CorrectDeviationApiMapper correctDeviationApiMapper,
      ResApiService resApiService, ScanSensitiveApiInfoHengnaoJob scanSensitiveApiInfoHengnaoJob) {
    this.hengnaoMapper = hengnaoMapper;
    this.correctDeviationApiMapper = correctDeviationApiMapper;
    this.resApiService = resApiService;
    this.scanSensitiveApiInfoHengnaoJob = scanSensitiveApiInfoHengnaoJob;
  }

  /**
   * 恒脑API接口描述
   */
  @Override
  public HengnaoApiDescEnum hengnaoApiDesc() {
    return HengnaoApiDescEnum.API_JUDGE;
  }

  /**
   * 智能体ID在系统配置内的key
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/4/8 15:38
   */
  @Override
  protected String intelligenceKey() {
    return "apiJudgeId";
  }

  /**
   * 准备请求参数
   * <div>
   *  <p>1.取创建时间为昨天的API记录（首次执行时，需要处理历史所有的数据）</p>
   *  <p>2.对每条记录从ck查询最新的记录 </p>
   *  <p>3.仿照前端RAW拼接成请求报文 </p>
   * </div>
   */
  @Override
  public List<String> prepareRequest(LocalDateTime startTime, LocalDateTime endTime, Long maxResId) {
    // 首次执行时，需要处理历史所有的数据
    List<String> apiIds = this.hengnaoMapper.findResApiIdByCreateTime(startTime, endTime, false, maxResId, PAGE_SIZE);
    log.info("识别API-请求报文准备完成，共 {} 条", apiIds.size());
    return apiIds;
  }

  /**
   * 处理响应报文
   *
   * @param request      请求报文
   * @param response     响应报文
   * @param apiCallLogId API调用日志ID
   *
   * @author zhen.li
   * @date 2024/4/9 16:23
   */
  @Override
  public void processResponse(String request, String response, String apiCallLogId) {
    try {
      JSONObject responseData = JSON.parseObject(response);
      // 状态码
      String statusCode = responseData.getString("code");
      // 智能体执行结果
      JSONObject data = responseData.getJSONObject("data");
      if (data == null) {
        log.warn("识别API-响应报文: {} 没有data字段，跳过", response);
        return;
      }
      CorrectDeviationReqData reqData = JSON.parseObject(request, CorrectDeviationReqData.class);
      String apiId = reqData.getApiId();
      // 智能体解析信息
      JSONObject results = data.getJSONObject("results");
      // 如果解析结果为空，则跳过
      if (results == null || results.isEmpty()) {
        log.warn("识别API-响应报文: {} results字段为空，跳过", response);
        return;
      }
      // 是否为API结果
      String isApiStr = results.getString("api");
      // 是否为API分析结果
      String isApiAnalysis = results.getString("reason");
      // 是否启用AI自动纠偏
      boolean aiAutoCorrectEnable = getAiAutoCorrectEnable();
      // 更新API资源的AI识别结果
      ResApi resApi = this.resApiService.getById(apiId);
      if (resApi == null) {
        log.warn("识别API-API资源不存在，跳过");
        return;
      }
      // 恒脑侧返回数据中包含空字符，直接转成bool类型会报错，增加空字符判断
      if (StrUtil.isBlank(isApiStr)) {
        log.warn("识别API-响应报文: {} isApi字段为空，跳过", response);
        return;
      }
      boolean isApi = Boolean.parseBoolean(isApiStr);
      resApi.setAiInterpretationIsApi(isApi ? 1 : 0);
      resApi.setAiInterpretationIsApiAnalysis(isApiAnalysis);
      this.resApiService.updateById(resApi);
      // 如果恒脑识别该条数据不是API且已启用AI自动纠偏,则自动将API移动到URL
      if (!isApi && aiAutoCorrectEnable) {
        this.apiAiAutoCorrect(apiId);
      }
      // 如果恒脑识别为API，则推送到API打标任务的队列中
      if (isApi) {
        this.scanSensitiveApiInfoHengnaoJob.receiveApiRequestMessage(request, apiId);
      }
      // 保存到API纠偏表中
      saveCorrectDeviationApi(apiId, apiCallLogId, statusCode, isApi, isApiAnalysis);
    } catch (Exception e) {
      log.error("识别API-处理响应报文异常", e);
    }
  }

  /**
   * AI自动纠偏,将API移动到URL
   *
   * @param apiId API资源ID
   *
   * @author zhen.li
   * @date 2024/4/23 14:29
   */
  private void apiAiAutoCorrect(String apiId) {
    try {
      ResApiBO resApiBO = new ResApiBO().setApiId(apiId);
      log.debug("识别API-恒脑识别该条数据不是API，且已启用AI自动纠偏，将API移动到URL，API资源ID: {}", apiId);
      // 将API移动到URL
      this.resApiService.updateResApiResourceType(resApiBO);
    } catch (Exception e) {
      log.error("识别API-移动API到URL失败", e);
    }
  }

  /**
   * 保存API纠偏结果
   *
   * @param apiId        API资源ID
   * @param apiCallLogId API调用日志ID
   * @param statusCode   状态码
   * @param isApi        是否为API结果
   *
   * @author zhen.li
   * @date 2024/4/9 16:22
   */
  protected void saveCorrectDeviationApi(String apiId, String apiCallLogId, String statusCode, boolean isApi, String isApiAnalysis) {
    CorrectDeviationApi correctDeviationApi = new CorrectDeviationApi().setApiId(apiId)
        .setHengnaoApiCallLogId(Long.valueOf(apiCallLogId))
        .setStatusCode(statusCode)
        .setIsApi(isApi ? 1 : 0)
        .setIsApiAnalysis(isApiAnalysis)
        .setHandleStatus(HengnaoHandleStatusEnum.UNHANDLED);
    // 保存API纠偏结果
    this.correctDeviationApiMapper.insert(correctDeviationApi);
  }

  /**
   * Runs this operation.
   */
  @Override
  public void run() {
    // API识别任务执行开始
    this.scanSensitiveApiInfoHengnaoJob.setIdentifyApiTaskRunning(true);
    // 开启恒脑API打标处理任务
    this.scanSensitiveApiInfoHengnaoJob.startProcessingTask();
    try {
      super.run();
    } finally {
      // API识别任务执行结束
      this.scanSensitiveApiInfoHengnaoJob.setIdentifyApiTaskRunning(false);
    }
  }
}
