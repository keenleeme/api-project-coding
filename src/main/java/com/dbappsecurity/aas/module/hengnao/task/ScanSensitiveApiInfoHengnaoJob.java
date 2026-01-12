package com.dbappsecurity.aas.module.hengnao.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.hengnao.entity.AiIntelligenceDataTagAnalysis;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationReqData;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationSensitiveApi;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiDescEnum;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoHandleStatusEnum;
import com.dbappsecurity.aas.module.hengnao.mapper.CorrectDeviationSensitiveApiMapper;
import com.dbappsecurity.aas.module.hengnao.mapper.HengnaoMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.google.common.collect.Queues;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 扫描API敏感信息恒脑任务处理类
 *
 * @author zhen.li
 * @ClassName ScanSensitiveApiInfoHengnaoJob.java
 * @createTime 2024/4/1 16:22:00
 */
@Slf4j
@Component
public class ScanSensitiveApiInfoHengnaoJob extends IntelligenceServiceHengnaoJob {

  private final HengnaoMapper hengnaoMapper;
  private final CorrectDeviationSensitiveApiMapper correctDeviationSensitiveApiMapper;
  private final ResApiService resApiService;
  
  // 请求报文接收队列
  private final LinkedBlockingQueue<String> requestQueue = new LinkedBlockingQueue<>();
  
  // 单线程任务执行器
  private ExecutorService singleThreadExecutor;
  
  // API打标任务运行状态标识
  private final AtomicBoolean scanJobTaskRunning = new AtomicBoolean(false);

  // API识别任务运行状态标识
  private final AtomicBoolean identifyApiTaskRunning = new AtomicBoolean(false);

  // 从队列中没拉取到数据的次数
  private final AtomicInteger pullNoDataCount = new AtomicInteger(0);

  public ScanSensitiveApiInfoHengnaoJob(HengnaoMapper hengnaoMapper,
      CorrectDeviationSensitiveApiMapper correctDeviationSensitiveApiMapper, ResApiService resApiService) {
    this.hengnaoMapper = hengnaoMapper;
    this.correctDeviationSensitiveApiMapper = correctDeviationSensitiveApiMapper;
    this.resApiService = resApiService;
  }

  /**
   * 接收来自IdentifyApiHengnaoJob的请求报文
   * 
   * @param request 请求报文数据
   * @author zhen.li
   * @date 2025/9/4 16:55
   */
  public void receiveApiRequestMessage(String request, String apiId) {
    try {
      boolean offered = requestQueue.offer(request);
      if (!offered) {
        log.warn("API打标任务队列已满，丢弃请求报文，API ID: {}", apiId);
      } else {
        log.info("成功接收API请求报文，API ID: {}, 当前队列大小: {}", apiId, requestQueue.size());
      }
    } catch (Exception e) {
      log.error("接收API请求报文异常，API ID: {}", apiId, e);
    }
  }
  
  /**
   * 启动单线程任务处理器
   * 当IdentifyApiHengnaoJob任务执行时调用
   *
   * @author zhen.li
   * @date 2025/9/4 16:55
   */
  public void startProcessingTask() {
    if (scanJobTaskRunning.compareAndSet(false, true)) {
      singleThreadExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "scan-sensitive-api-processor");
        thread.setDaemon(true);
        return thread;
      });
      
      singleThreadExecutor.submit(this::processRequestMessages);
      log.info("API敏感信息扫描任务处理器已启动");
    } else {
      log.debug("API敏感信息扫描任务处理器已在运行中");
    }
  }
  
  /**
   * 停止单线程任务处理器
   * 当ScanSensitiveApiInfoHengnaoJob执行结束后调用
   *
   * @author zhen.li
   * @date 2025/9/4 16:55
   */
  public void stopProcessingTask() {
    if (scanJobTaskRunning.compareAndSet(true, false)
        && (singleThreadExecutor != null && !singleThreadExecutor.isShutdown())) {
        singleThreadExecutor.shutdown();
        log.info("API敏感信息扫描任务处理器已停止");
    }
  }
  
  /**
   * 处理请求报文的核心方法
   * 循环从队列中拉取数据，分批处理
   *
   * @author zhen.li
   * @date 2025/9/4 16:55
   */
  private void processRequestMessages() {
    log.info("开始处理API请求报文队列, 当前队列大小: {}", this.getQueueSize());

    ThreadPoolExecutor executor = this.getThreadPoolExecutor();

    // 如果任务正在运行，则持续处理队列中的请求报文
    while (this.getScanJobTaskRunning()) {
      try {
        List<String> processList = new ArrayList<>();
        // 从队列中拉取数据，最多1000条
        Queues.drain(this.requestQueue, processList, 1000, Duration.ofSeconds(5));
        if (!processList.isEmpty()) {
          log.info("从队列中拉取到 {} 条请求报文，开始处理", processList.size());
          // 拉取到数据，重置无数据拉取次数
          this.pullNoDataCount.set(0);
          // 多线程处理
          List<CompletableFuture<Void>> futureList = new ArrayList<>();
          for (String request : processList) {
            List<String> requestList = CollUtil.toList(request);
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> this.handleRequest(requestList), executor);
            futureList.add(future);
          }
          CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();
          log.info("完成处理 {} 条请求报文", processList.size());
        } else {
          int count = this.pullNoDataCount.incrementAndGet();
          // 如果API识别任务已经执行结束并且连续10次没有拉取到数据，则退出循环并停止API打标任务
          if (!this.getIdentifyApiTaskRunning() && count > 10) {
            this.stopProcessingTask();
            break;
          }
          // 队列为空，短暂休眠后继续检查
          Thread.sleep(1000);
        }
      } catch (InterruptedException e) {
        log.info("API请求报文处理任务被中断");
        Thread.currentThread().interrupt();
        break;
      } catch (Exception e) {
        log.error("处理API请求报文时发生异常", e);
        // 发生异常时短暂休眠，避免快速重试
        try {
          Thread.sleep(5000);
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          break;
        }
      }
    }
    
    log.info("API请求报文处理任务已结束");
  }
  
  /**
   * 获取当前队列大小
   * 
   * @return 队列大小
   */
  public int getQueueSize() {
    return requestQueue.size();
  }
  
  /**
   * 检查任务是否正在运行
   * 
   * @return 任务运行状态
   */
  public boolean getScanJobTaskRunning() {
    return scanJobTaskRunning.get();
  }

  /**
   * 设置API识别任务运行状态
   *
   * @param identifyApiTaskRunning 运行状态
   *
   * @author zhen.li
   * @date 2025/9/4 19:49
  */
  public void setIdentifyApiTaskRunning(boolean identifyApiTaskRunning) {
    this.identifyApiTaskRunning.set(identifyApiTaskRunning);
  }

  /**
   * 获取API识别任务运行状态
   *
   * @author zhen.li
   * @date 2025/9/4 19:50
  */
  public boolean getIdentifyApiTaskRunning() {
    return this.identifyApiTaskRunning.get();
  }

  /**
   * 恒脑API接口描述
   */
  @Override
  public HengnaoApiDescEnum hengnaoApiDesc() {
    return HengnaoApiDescEnum.API_MARK;
  }

  /**
   * 智能体ID在系统配置内的key
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/4/8 15:36
   */
  @Override
  protected String intelligenceKey() {
    return "apiMarkId";
  }

  /**
   * 准备请求参数
   * <div>
   *  <p>1.取创建时间为昨天的【不包含请求和返回数据标签】API记录（首次执行时，需要处理历史所有的数据）</p>
   *  <p>2.对每条记录从ck查询最新的记录 </p>
   *  <p>3.仿照前端RAW拼接成请求报文 </p>
   * </div>
   */
  @Override
  public List<String> prepareRequest(LocalDateTime startTime, LocalDateTime endTime, Long maxResId) {
    // 1、取创建时间为昨天的API记录【不包含请求和返回数据标签】
    List<String> apiIds = this.hengnaoMapper.findResApiIdByCreateTime(startTime, endTime, true, maxResId, PAGE_SIZE);
    log.info("扫描API敏感信息-API记录数量: {}", apiIds.size());
    return apiIds;
  }

  @Override
  public void processResponse(String request, String response, String apiCallLogId) {
    handleData(request, response, apiCallLogId, true);
  }

  /**
   * 处理API对接恒脑响应结果
   *
   * @param request      请求报文
   * @param response     响应报文
   * @param apiCallLogId API调用日志ID
   * @param updateApi    是否更新API资源
   *
   * @author zhen.li
   * @date 2024/4/24 15:10
   */
  protected void handleData(String request, String response, String apiCallLogId, boolean updateApi) {
    try {
      JSONObject responseData = JSON.parseObject(response);
      // 状态码
      String statusCode = responseData.getString("code");
      // 智能体执行结果
      JSONObject data = responseData.getJSONObject("data");
      if (data == null) {
        log.warn("扫描API敏感信息-响应报文: {} 没有data字段，跳过", response);
        return;
      }
      // 智能体解析信息
      JSONObject results = data.getJSONObject("results");
      if (results == null || results.isEmpty()) {
        log.warn("扫描API敏感信息-响应报文: {} results字段为空，跳过", response);
        return;
      }
      // 保存敏感API纠偏记录
      saveCorrectDeviationSensitiveApi(request, statusCode, apiCallLogId, results);
      // 将响应报文更新到API资源表
      if (updateApi) {
        List<String> responseList = new ArrayList<>();
        responseList.add(response);
        CorrectDeviationReqData reqData = JSON.parseObject(request, CorrectDeviationReqData.class);
        String apiId = reqData.getApiId();
        String auditId = reqData.getAuditId();
        // 聚合AI解读结果,并更新API数据
        aggregateResponse(responseList, apiId, auditId);
      }
    } catch (Exception e) {
      log.error("扫描API敏感信息-处理响应报文异常", e);
    }
  }

  /**
   * 保存敏感API纠偏记录
   *
   * @param request      请求报文
   * @param statusCode   状态码
   * @param apiCallLogId API调用日志ID
   * @param results      智能体解析信息
   *
   * @author zhen.li
   * @date 2024/4/11 17:10
   */
  private void saveCorrectDeviationSensitiveApi(String request, String statusCode, String apiCallLogId,
      JSONObject results) {
    if (results == null || results.isEmpty()) {
      log.warn("扫描API敏感信息-响应报文，返回结果results为空，跳过");
      return;
    }
    // API描述信息
    String apiDesc = results.getString("api_function_description");
    String apiDescAnalysis = results.getString("api_function_analysis");
    // API接口类型
    String apiType = results.getString("api_type");
    // 标签分析结果
    String result = results.getString("result");
    CorrectDeviationReqData reqData = JSON.parseObject(request, CorrectDeviationReqData.class);
    String apiId = reqData.getApiId();
    CorrectDeviationSensitiveApi correctDeviationSensitiveApi = new CorrectDeviationSensitiveApi()
        .setHengnaoApiCallLogId(apiCallLogId)
        .setAuditId(reqData.getAuditId())
        .setApiId(apiId).setStatusCode(statusCode)
        .setApiDesc(apiDesc).setApiDescAnalysis(apiDescAnalysis)
        .setApiType(apiType)
        .setResult(result)
        .setHandleStatus(HengnaoHandleStatusEnum.UNHANDLED);
    // 敏感数据标签处理
    if (results.containsKey("result_tag")) {
      // 敏感数据标签 可能会包含很多 '其他',该标签不算作可用数据标签
      JSONArray resultTag = results.getJSONArray("result_tag");
      String sensitiveApiTags = CollUtil.join(resultTag, StrPool.COMMA);
      if (StrUtil.isNotBlank(sensitiveApiTags)) {
        Set<String> resultTagSet = CollUtil.newHashSet(sensitiveApiTags.split(StrPool.COMMA));
        // 如果敏感数据标签中包含"其他"，则移除该标签
        resultTagSet.remove("其他");
        correctDeviationSensitiveApi.setSensitiveInfoTags(CollUtil.join(resultTagSet, StrPool.COMMA));
      }
    }

    // 保存敏感API纠偏记录
    this.correctDeviationSensitiveApiMapper.insert(correctDeviationSensitiveApi);
  }

  /**
   * 聚合AI解读结果,并更新API数据
   *
   * @param responseList 接口响应结果集合
   * @param apiId        API资源ID
   * @param auditId      审计日志ID
   *
   * @author zhen.li
   * @date 2024/4/24 14:46
   */
  protected ResApi aggregateResponse(List<String> responseList, String apiId, String auditId) {
    // 聚合AI解读结果,并更新API数据
    // 用于保存 API描述信息 出现次数集合 如: "查询审计日志": 5
    Map<String, Integer> apiDescMap = new HashMap<>();
    Map<String, String> apiDescAnalysisMap = new HashMap<>();
    // 用于保存 数据标签聚合结果
    Set<Object> dataTagSet = new HashSet<>();
    // 用来保存 数据标签分析描述
    Set<AiIntelligenceDataTagAnalysis> tagAnalysisSet = new HashSet<>();
    for (String response : responseList) {
      try {
        JSONObject responseData = JSON.parseObject(response);
        // 智能体执行结果
        JSONObject data = responseData.getJSONObject("data");
        // 智能体解析信息
        JSONObject results = data.getJSONObject("results");
        // API描述信息
        String apiDesc = results.getString("api_function_description");
        apiDescMap.compute(apiDesc, (k, v) -> v == null ? 1 : v + 1);
        // API描述信息分析描述
        String apiDescAnalysis = results.getString("api_function_analysis");
        apiDescAnalysisMap.put(apiDesc, apiDescAnalysis);
        // 判断是否包含数据标签字段
        if (results.containsKey("result_tag") && !results.getJSONArray("result_tag").isEmpty()) {
          // 数据标签
          Set<Object> resultTagSet = CollUtil.newHashSet(results.getJSONArray("result_tag"));
          dataTagSet.addAll(resultTagSet);
          try {
            String result = results.getString("result");
            List<AiIntelligenceDataTagAnalysis> tagAnalysisList = JSON.parseArray(result,
                AiIntelligenceDataTagAnalysis.class);
            tagAnalysisSet.addAll(tagAnalysisList);
          } catch (Exception e) {
            log.error("扫描API敏感信息-返回结构体result字段格式异常", e);
          }
        }
      } catch (Exception e) {
        log.error("扫描API敏感信息-处理响应报文异常", e);
      }
    }
    // 提取出现次数最多的API描述信息
    Integer maxNum = apiDescMap.values().stream().max(Integer::compareTo).get();
    String businessType = null;
    for (Entry<String, Integer> entry : apiDescMap.entrySet()) {
      if (Objects.equals(entry.getValue(), maxNum)) {
        businessType = entry.getKey();
        break;
      }
    }
    // 更新API数据
    ResApi resApi = this.resApiService.getById(apiId);
    // 如果没有找到对应的API，则不进行更新，可能的情况是AI自动研判开启后，API研判接口认为不是API，直接移动成URL
    if (resApi != null) {
      resApi.setAiInterpretationBusinessType(businessType);
      String businessTypeAnalysis = apiDescAnalysisMap.get(businessType);
      resApi.setAiInterpretationBusinessTypeAnalysis(businessTypeAnalysis);
      if (CollUtil.isNotEmpty(dataTagSet)) {
        String businessData = resApi.getAiInterpretationBusinessData();
        if (CharSequenceUtil.isNotBlank(businessData)) {
          Set<String> businessDataSet = CollUtil.newHashSet(businessData.split(StrPool.COMMA));
          dataTagSet.addAll(businessDataSet);
        }
        dataTagSet.remove("其他");
        resApi.setAiInterpretationBusinessData(CollUtil.join(dataTagSet, StrPool.COMMA));
        List<AiIntelligenceDataTagAnalysis> collect = tagAnalysisSet.stream().filter(v -> !"其他".equals(v.getTag())).toList();
        if (CollUtil.isNotEmpty(collect)) {
          List<ResApi> targetResApiList = CollUtil.toList(resApi);
          collect.forEach(v -> v.setAuditId(auditId));
          String businessDataAnalysis = JSON.toJSONString(collect);
          // 合并业务敏感数据，以最新打标的结果为基准，把API资源已存在的数据合并到最新的结果中
          String mergedBusinessDataAnalysis = this.resApiService.mergeAiInterpretationBusinessDataAnalysis(targetResApiList,
              businessDataAnalysis);
          resApi.setAiInterpretationBusinessDataAnalysis(mergedBusinessDataAnalysis);
        }
      }
      this.resApiService.updateById(resApi);
    }
    return resApi;
  }

  /**
   * Runs this operation.
   */
  @Override
  public void run() {
    super.run();
  }

}
