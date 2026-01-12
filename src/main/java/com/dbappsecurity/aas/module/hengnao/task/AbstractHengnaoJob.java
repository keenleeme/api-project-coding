package com.dbappsecurity.aas.module.hengnao.task;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditApiSampleService;
import com.dbappsecurity.aas.module.hengnao.entity.AnalysisResult;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationReqData;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallLog;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiDescEnum;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoCallLogResult;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoExceptionEnum;
import com.dbappsecurity.aas.module.hengnao.entity.ReqRspResultData;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoApiCallLogService;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoService;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.tuple.Pair;

/**
 * 恒脑任务抽象类
 *
 * @author zhen.li
 * @ClassName AbstractHengnaoJob.java
 * @createTime 2024/4/1 15:41:00
 */
@Slf4j
public abstract class AbstractHengnaoJob implements HengnaoJob {

  private final Semaphore semaphore;
  public static final Integer PAGE_SIZE = 500;

  /**
   * 调用接口异常计数器
   */
  protected final AtomicInteger callApiTimeoutCounter = new AtomicInteger(0);
  /**
   * 获取信号量异常计数器
   */
  protected final AtomicInteger acquireSemaphoreTimeoutCounter = new AtomicInteger(0);

  protected final Lock readLock;
  protected final Lock writeLock;

  private final HengnaoApiCallLogService hengnaoApiCallLogService;
  private final HengnaoService hengnaoService;
  private final LogAuditApiSampleService logAuditApiSampleService;
  private final ThreadPoolExecutor threadPoolExecutor;

  protected AbstractHengnaoJob() {
    this.hengnaoApiCallLogService = SpringUtil.getBean(HengnaoApiCallLogService.class);
    this.hengnaoService = SpringUtil.getBean(HengnaoService.class);
    this.logAuditApiSampleService = SpringUtil.getBean(LogAuditApiSampleService.class);
    SemaphoreUtil semaphoreUtil = SpringUtil.getBean(SemaphoreUtil.class);
    semaphore = semaphoreUtil.getSemaphore();
    this.threadPoolExecutor = semaphoreUtil.getThreadPoolExecutor();
    ReentrantReadWriteLock hengnaoLock = new ReentrantReadWriteLock();
    this.readLock = hengnaoLock.readLock();
    this.writeLock = hengnaoLock.writeLock();
  }


  /**
   * 处理熔断逻辑
   */
  private void handleCircuitBreaker(HengnaoExceptionEnum hengnaoExceptionEnum) {
    int callApiTimeoutCount = callApiTimeoutCounter.incrementAndGet();
    int acquireSemaphoreTimeoutCount = acquireSemaphoreTimeoutCounter.incrementAndGet();
    // 调用接口超时或者获取信号量连续10次异常，则触发熔断
    if (callApiTimeoutCount >= 10 || acquireSemaphoreTimeoutCount >= 10) {
      // 恒脑开关禁用
      this.updateHengnaoEnable(EnableStatusEnum.DISABLE);
      // 使用全局熔断时间
      HengnaoCircuitBreakerService.setGlobalCircuitBreakTime(System.currentTimeMillis());
      // 设置成非手动熔断
      this.hengnaoService.setManualCircuitBreak(false);
      log.error("触发熔断机制：{}，当前异常计数：{}", hengnaoExceptionEnum.getDesc(), callApiTimeoutCount);
      callApiTimeoutCounter.set(0);
      acquireSemaphoreTimeoutCounter.set(0);
    }
  }

  /**
   * 恒脑API接口路径
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/4/8 15:00
   */
  @Override
  public String hengnaoApiPath() {
    throw new HengnaoJobResultException(0, "恒脑API调用接口不能为空");
  }

  /**
   * 调用恒脑API接口 - 统一处理逻辑
   *
   * @param request 请求报文
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/4/8 15:01
   */
  @Override
  public HengnaoCallLogResult callHengnaoApi(String request) {
    // 获取恒脑系统配置
    HengnaoDbConfig hengnaoDbConfig = getHengnaoDbConfig();
    // 对接恒脑服务地址
    String serverUrl = hengnaoDbConfig.getServerUrl();
    if (CharSequenceUtil.isBlank(serverUrl)) {
      throw new HengnaoJobResultException(0, "恒脑服务地址不能为空");
    }
    // 对接恒脑应用标识
    String appKey = hengnaoDbConfig.getAppKey();
    // 对接恒脑应用密钥
    String appSecret = hengnaoDbConfig.getAppSecret();
    if (CharSequenceUtil.hasBlank(appKey, appSecret)) {
      throw new HengnaoJobResultException(0, "恒脑应用标识和应用密钥不能为空");
    }
    // 基于应用标识和应用密钥，生成签名
    String sign = getSign(appKey, appSecret);
    // 对接恒脑接口路径
    String apiPath = serverUrl + hengnaoApiPath();

    HengnaoCallLogResult callLogResult = new HengnaoCallLogResult();
    callLogResult.setRequest(request);

    // 获取信号量
    try {
      // 尝试获取信号量，如果超过660秒，则不再等待
      boolean acquire = semaphore.tryAcquire(660, TimeUnit.SECONDS);
      if (!acquire) {
        log.warn("获得恒脑接口调用信号量超时，尝试获取");
        this.handleCircuitBreaker(HengnaoExceptionEnum.ACQUIRE_SEMAPHORE_TIMEOUT);
        return callLogResult;
      }
    } catch (InterruptedException e) {
      log.error("获得恒脑接口调用信号量失败", e);
    }

    HttpResponse response = null;
    try {
      callLogResult.setRequestTime(LocalDateTime.now());
      // 发送接口调用请求
      response = HttpUtil.createPost(apiPath)
          .header("Content-Type", "application/json")
          .header("accept", "application/json")
          .header("appKey", appKey)
          .header("sign", sign)
          .body(request)
          .timeout(600_000)
          .execute();
      callLogResult.setResponse(response.body());
    } catch (Exception e) {
      log.error("恒脑接口调用异常", e);
    } finally {
      callLogResult.setResponseTime(LocalDateTime.now());
      if (response != null) {
        // 获取HTTP响应码，如果响应码为504，说明请求超时，则调用智能体停止接口
        int status = response.getStatus();
        if (504 == status) {
          log.warn("恒脑接口响应码为504，请求超时，响应报文：{}", response.body());
          log.warn("恒脑接口请求超时，调用智能体停止接口，终止超时的请求");
          String stopResponse = executeIntelligenceStop(request, serverUrl, appKey, sign);
          log.warn("智能体停止接口响应：{}", stopResponse);
          this.handleCircuitBreaker(HengnaoExceptionEnum.API_CALL_TIMEOUT);
        }
      }
      // 释放信号量
      semaphore.release();
    }
    return callLogResult;
  }

  /**
   * 执行恒脑接口调用并保存接口调用日志
   *
   * @param req 请求报文
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.HengnaoCallLogResult
   *
   * @author zhen.li
   * @date 2024/7/2 10:20
   */
  protected HengnaoCallLogResult execAndSaveApiCallLog(String req) {
    HengnaoCallLogResult callLogResult = callHengnaoApi(req);
    // 请求报文
    String request = callLogResult.getRequest();
    // 请求开始时间
    LocalDateTime requestTime = callLogResult.getRequestTime();
    String response = callLogResult.getResponse();
    // 请求结束时间
    LocalDateTime responseTime = callLogResult.getResponseTime();
    // 保存恒脑API调用日志
    String apiCallLogId = saveApiCallLog(request, response, requestTime, responseTime);
    callLogResult.setApiCallLogId(apiCallLogId);
    return callLogResult;
  }

  /**
   * 保存恒脑API调用日志
   *
   * @param request      请求报文
   * @param response     响应报文
   * @param requestTime  请求开始时间
   * @param responseTime 响应结束时间
   *
   * @author zhen.li
   * @date 2024/4/8 15:02
   */
  @Override
  public String saveApiCallLog(String request, String response, LocalDateTime requestTime, LocalDateTime responseTime) {
    HengnaoApiCallLog hengnaoApiCallLog = new HengnaoApiCallLog();
    hengnaoApiCallLog.setHengnaoApiPath(hengnaoApiPath())
        .setHengnaoApiDesc(hengnaoApiDesc().getDesc())
        .setReqBody(request).setRspBody(response)
        .setReqStartTime(requestTime).setRspEndTime(responseTime);
    // 请求时间和响应时间都不为空
    if (ObjectUtil.isAllNotEmpty(requestTime, responseTime)) {
      hengnaoApiCallLog.setCostTime(requestTime.until(responseTime, ChronoUnit.MILLIS));
    }
    try {
      JSONObject responseData = JSON.parseObject(response);
      if (responseData != null) {
        // 响应码
        String statusCode = responseData.getString("code");
        hengnaoApiCallLog.setRspCode(statusCode);
      } else {
        hengnaoApiCallLog.setRspCode("-500");
      }
    } catch (Exception e) {
      hengnaoApiCallLog.setRspCode("-504");
      log.error("解析恒脑API响应数据异常", e);
    }
    // 保存恒脑API调用日志
    hengnaoApiCallLogService.save(hengnaoApiCallLog);
    return hengnaoApiCallLog.getHengnaoApiCallLogId();
  }

  /**
   * 执行API调用恒脑接口任务
   * <p>1.准备请求参数</p>
   * <p>2.调用恒脑API接口</p>
   * <p>3.保存恒脑API调用日志</p>
   * <p>4.处理响应结果</p>
   */
  @Override
  public void run() {
    // 准备请求参数
    log.debug("API对接恒脑-{}-{},准备请求参数", hengnaoApiPath(), hengnaoApiDesc().getDesc());
    Pair<LocalDateTime, LocalDateTime> dateTimePair = getStartTimeAndEndTime();
    LocalDateTime startTime = dateTimePair.getLeft();
    LocalDateTime endTime = dateTimePair.getRight();
    log.info("{} - 请求开始时间: {}, 请求结束时间: {}", hengnaoApiDesc().getDesc(),
        startTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
        endTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    List<String> apiIdList;
    long maxId = Long.MIN_VALUE;
    while (!(apiIdList = prepareRequest(startTime, endTime, maxId)).isEmpty()) {
      try {
        maxId = Long.parseLong(apiIdList.stream().max(Comparator.comparingLong(Long::parseLong)).get());
        handleIntelligenceRequest(apiIdList);
      } catch (Exception e) {
        log.error("恒脑API参数处理和结果处理异常", e);
      }
    }
    log.info("API对接恒脑-{}-{}任务执行完毕", hengnaoApiPath(), hengnaoApiDesc().getDesc());
  }

  /**
   * 处理API智能体接口请求参数
   *
   * @param apiIds API资源ID集合
   *
   * @author zhen.li
   * @date 2024/5/16 16:17
   */
  protected void handleIntelligenceRequest(List<String> apiIds) {
    ThreadPoolExecutor executor = getThreadPoolExecutor();
    List<CompletableFuture<Void>> futures = new ArrayList<>();
    for (String apiId : apiIds) {
      ResApi resApi = this.hengnaoService.getResApi(apiId);
      if (resApi != null) {
        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> wrapperAndHandleRequest(resApi), executor);
        futures.add(future);
      }
    }
    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
  }

  private void wrapperAndHandleRequest(ResApi resApi) {
    String apiId = resApi.getApiId();
    // 2、对每条记录从ck查询最新的记录
    // 获取审计日志数据
    ReqRspResultData reqRspResultData = this.logAuditApiSampleService.getReqRspResultData(apiId);
    if (reqRspResultData != null) {
      // 3、仿照前端RAW拼接成请求报文
      reqRspResultData.setApiId(apiId);
      CorrectDeviationReqData reqData = wrapperReqData(reqRspResultData);
      if (reqData == null) {
        log.warn("{}-ResApi {} 封装的请求数据为空，跳过", hengnaoApiDesc().getDesc(), apiId);
        return;
      }
      List<String> requestList = new ArrayList<>(1);
      requestList.add(JSON.toJSONString(reqData));
      handleRequest(requestList);
    } else {
      log.warn("{}-ResApi {} 没有找到对应的ck记录，跳过", hengnaoApiDesc().getDesc(), apiId);
    }
  }

  public void handleRequest(List<String> request) {
    for (String req : request) {
      try {
        // 调用恒脑API接口
        log.debug("API对接恒脑-{}-{},调用恒脑API接口", hengnaoApiPath(), hengnaoApiDesc().getDesc());
        HengnaoCallLogResult callLogResult = execAndSaveApiCallLog(req);
        String response = callLogResult.getResponse();
        String apiCallLogId = callLogResult.getApiCallLogId();
        // 处理响应结果
        if (response != null) {
          // 处理响应结果
          try {
            JSONObject responseData = JSON.parseObject(response);
            log.debug("API对接恒脑-{}-{},处理响应结果", hengnaoApiPath(), hengnaoApiDesc().getDesc());
            if (responseData == null || !"0".equals(responseData.getString("code"))) {
              log.warn("API对接恒脑-响应结果为空或响应结果异常,{}", response);
              continue;
            }
            processResponse(req, response, apiCallLogId);
          } catch (Exception e) {
            log.error("API对接恒脑-{} 处理响应结果异常", hengnaoApiDesc().getDesc(), e);
          }
        }
      } catch (Exception e) {
        log.error("API对接恒脑-{},调用恒脑API接口异常", hengnaoApiDesc().getDesc(), e);
      }
    }
  }

  /**
   * 仿照前端RAW拼接成请求报文
   *
   * @param reqRspResultData 请求返回数据
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationReqData
   *
   * @author zhen.li
   * @date 2024/4/1 20:17
   */
  protected CorrectDeviationReqData wrapperReqData(ReqRspResultData reqRspResultData) {
    if (reqRspResultData != null) {
      if (CharSequenceUtil.isBlank(reqRspResultData.getReqLine())) {
        return null;
      }
      // 获取对接恒脑最大报文长度
      HengnaoDbConfig hengnaoDbConfig = getHengnaoDbConfig();
      Integer maxPacketLength = hengnaoDbConfig.getMaxPacketLength();
      // 如果是API打标，则使用API打标最大报文长度
      if (HengnaoApiDescEnum.API_MARK.equals(hengnaoApiDesc())) {
        maxPacketLength = hengnaoDbConfig.getApiMarkMaxPacketLength();
      }

      // 封装请求参数
      CorrectDeviationReqData reqData = new CorrectDeviationReqData();
      StringBuilder requestBuilder = new StringBuilder();
      requestBuilder.append(reqRspResultData.getReqLine()).append(StrPool.LF);
      Map<String, String> reqMap = JSON.parseObject(reqRspResultData.getReqHeaderAll(), Map.class);
      if (MapUtil.isNotEmpty(reqMap)) {
        for (Entry<String, String> entry : reqMap.entrySet()) {
          requestBuilder.append(entry.getKey()).append(": ").append(entry.getValue());
          requestBuilder.append(StrPool.LF);
        }
        // 请求头后，再加一个空行，表示请求头部结束
        requestBuilder.append(StrPool.LF);
      }
      requestBuilder.append(reqRspResultData.getReqBody());
      String requestPacket = requestBuilder.toString();
      int reqLength = requestPacket.toCharArray().length;

      StringBuilder responseBuilder = new StringBuilder();
      responseBuilder.append(reqRspResultData.getRspLine()).append(StrPool.LF);
      Map<String, String> rspMap = JSON.parseObject(reqRspResultData.getRspHeaderAll(), Map.class);
      if (MapUtil.isNotEmpty(rspMap)) {
        for (Entry<String, String> entry : rspMap.entrySet()) {
          responseBuilder.append(entry.getKey()).append(": ").append(entry.getValue());
          responseBuilder.append(StrPool.LF);
        }
        // 响应头后，再加一个空行，表示请求头部结束
        responseBuilder.append(StrPool.LF);
      }
      responseBuilder.append(reqRspResultData.getRspBody());
      String responsePacket = responseBuilder.toString();
      int rspLength = responsePacket.toCharArray().length;

      // 目前对API研判和风险研判超长报文做截取，不对API打标做处理 !hengnaoApiDesc().equals(HengnaoApiDescEnum.API_MARK) &&
      // 判断请求+响应是否超过最大报文长度，如果超过长度，则对报文进行截取
      // 截取规则：4:6
      if (reqLength + rspLength > maxPacketLength) {
        int reqMaxPacketLength = maxPacketLength * 2 / 5;
        int rspMaxPacketLength = maxPacketLength - reqMaxPacketLength;
        // 超长分3种情况：
        // 1：请求超过限制，响应不超过限制，请求截取长度为最大报文长度-响应长度
        if (reqLength > reqMaxPacketLength && rspLength < rspMaxPacketLength) {
          requestPacket = requestPacket.substring(0, maxPacketLength - rspLength);
        }
        // 2：响应超过限制，请求不超过限制，响应截取长度为最大报文长度-请求长度
        if (rspLength > rspMaxPacketLength && reqLength < reqMaxPacketLength) {
          responsePacket = responsePacket.substring(0, maxPacketLength - reqLength);
        }
        // 3：请求和响应都超过限制，请求截取长度为请求最大长度，响应截取长度为响应最大长度
        if (reqLength > reqMaxPacketLength && rspLength > rspMaxPacketLength) {
          requestPacket = requestPacket.substring(0, reqMaxPacketLength);
          responsePacket = responsePacket.substring(0, rspMaxPacketLength);
        }
      }

      reqData.setRequest(requestPacket);
      reqData.setResponse(responsePacket);
      reqData.setApiId(reqRspResultData.getApiId());
      reqData.setRiskFragilityId(reqRspResultData.getRiskFragilityId());
      reqData.setPolicyId(reqRspResultData.getPolicyId());
      reqData.setAlarmId(reqRspResultData.getAlarmId());
      reqData.setAuditId(reqRspResultData.getAuditId());
      return reqData;
    }
    return null;
  }

  /**
   * 获取恒脑系统配置
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig
   *
   * @author zhen.li
   * @date 2024/4/8 14:58
   */
  public HengnaoDbConfig getHengnaoDbConfig() {
    return hengnaoService.getHengnaoDbConfig();
  }

  public boolean getHengnaoEnable() {
    readLock.lock();
    try {
      return EnableStatusEnum.ENABLE.getValue().equals(getHengnaoDbConfig().getHengnaoEnable());
    } finally {
      readLock.unlock();
    }
  }

  public void updateHengnaoEnable(EnableStatusEnum enableStatus) {
    writeLock.lock();
    try {
      HengnaoDbConfig config = getHengnaoDbConfig();
      // 判断恒脑是否已配置 appKey，配置了才允许更新恒脑开关
      if (StrUtil.isNotBlank(config.getAppKey())) {
        config.setHengnaoEnable(enableStatus.getValue());
        hengnaoService.updateHengnaoDbConfig(config, false);
      }
    } finally {
      writeLock.unlock();
    }
  }

  /**
   * 判断是否开启AI自动纠偏
   *
   * @return java.lang.Boolean
   *
   * @author zhen.li
   * @date 2024/4/23 14:16
   */
  protected boolean getAiAutoCorrectEnable() {
    String aiAutoCorrectEnable = getHengnaoDbConfig().getAiAutoCorrectEnable();
    return StatusEnum.ENABLE.getValue().equals(aiAutoCorrectEnable);
  }

  /**
   * 获取上次执行时间
   * <p>1、对接恒脑接口的过程中，总会有部分请求失败，且定时任务每次都是处理前一天的数据，随着时间的推移，会堆积很多未能经恒脑接口处理的资产</p>
   * <p>2、隔一段时间（暂定一周执行一次），就执行一次所有的未经过API研判的API资源</p>
   *
   * @return java.time.LocalDateTime
   *
   * @author zhen.li
   * @date 2024/4/19 17:34
   */
  protected LocalDateTime getLastExecuteTime() {
    // 判断今天是否为周六，直接获取API资源的最早的创建时间，将所有的未经恒脑研判的API资源都执行一遍
    if (LocalDate.now().getDayOfWeek().equals(DayOfWeek.SATURDAY)) {
      LocalDateTime earliestResApiCreateTime = this.hengnaoApiCallLogService.getEarliestResApiCreateTime();
      if (earliestResApiCreateTime != null) {
        return earliestResApiCreateTime;
      }
    }
    String lastExecuteTime = getHengnaoDbConfig().getLastExecuteTime();
    if (CharSequenceUtil.isNotBlank(lastExecuteTime)) {
      return LocalDateTimeUtil.of(Long.parseLong(lastExecuteTime));
    }
    return null;
  }

  /**
   * 获取开始时间和结束时间
   * <p>
   * 如果是自动执行 开始时间 = 上次执行时间 == null ? 昨天零点 : 上次执行时间 结束时间 = 昨天23:59:59
   * </p>
   * <p>
   * 如果是手动执行 开始时间 = 上次执行时间 == null ? 今天零点 : 上次执行时间 结束时间 = 当前时间
   * </p>
   *
   * @return org.apache.commons.lang3.tuple.Pair<java.time.LocalDateTime, java.time.LocalDateTime>
   *
   * @author zhen.li
   * @date 2024/4/22 16:52
   */
  protected Pair<LocalDateTime, LocalDateTime> getStartTimeAndEndTime() {
    LocalDateTime currentDateTime = LocalDateTime.now();
    // 获取上次执行时间
    LocalDateTime lastExecuteTime = getLastExecuteTime();
    // 是否是第一次执行
    boolean isFirstExecute = (lastExecuteTime == null);
    // 如果是手动执行,结束时间就是当前时间
    // 开始时间,如果上从执行时间为空,则从今天的零点开始
    LocalDateTime startTime = isFirstExecute ? LocalDateTimeUtil.beginOfDay(currentDateTime) : lastExecuteTime;
    return Pair.of(startTime, currentDateTime);
  }

  /**
   * 生成签名
   *
   * @param appKey    应用标识
   * @param appSecret 应用密钥
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/4/8 14:59
   */
  private String getSign(String appKey, String appSecret) {
    long timeStamp = System.currentTimeMillis();
    try {
      String data = String.format("%d%n%s%n%s", timeStamp, appSecret, appKey);
      Mac hmacSHA256 = Mac.getInstance("HmacSHA256");
      SecretKeySpec secretKeySpec = new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
      hmacSHA256.init(secretKeySpec);
      byte[] sign = hmacSHA256.doFinal(data.getBytes(StandardCharsets.UTF_8));
      return String.format("%d%s", timeStamp, new String(new Base64().encode(sign), StandardCharsets.UTF_8));
    } catch (NoSuchAlgorithmException | InvalidKeyException e) {
      throw new HengnaoJobResultException(0, "获取签名算法异常" + e.getMessage());
    }
  }

  public ThreadPoolExecutor getThreadPoolExecutor() {
    return threadPoolExecutor;
  }

  private String executeIntelligenceStop(String request, String serverUrl, String appKey, String sign) {
    try {
      JSONObject requestJson = JSON.parseObject(request);
      String sid = requestJson.getString("sid");
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("sid", sid);
      String stopApiPath = serverUrl + "/open/api/v2/agent/execute/stop";
      HttpResponse response = HttpUtil.createPost(stopApiPath)
          .header("Content-Type", "application/json")
          .header("accept", "application/json")
          .header("appKey", appKey)
          .header("sign", sign)
          .body(jsonObject.toJSONString())
          .execute();
      return response.body();
    } catch (Exception e) {
      log.warn("调用智能体停止接口异常", e);
      return null;
    }
  }

  /**
   * 处理恒脑分析结果中的非法空字符
   *
   * @param analysisResult 恒脑分析结果
   *
   * @author zhen.li
   * @date 2025/8/28 14:28
   */
  public void handleNullStr(AnalysisResult analysisResult) {
    String result = analysisResult.getResult();
    String advisor = analysisResult.getAdvisor();
    String analyze = analysisResult.getPayloadAnalyze().getAnalyze();
    String payload = analysisResult.getPayloadAnalyze().getPayload();
    if (StrUtil.isNotBlank(result)) {
      String aiInterpretationResult = CharSequenceUtil.isNotBlank(result) ?
          result.replace("\0", "").replace("0x00", "").replace("0x", "") : null;
      analysisResult.setResult(aiInterpretationResult);
    }
    if (StrUtil.isNotBlank(advisor)) {
      String aiInterpretationAdvisor = CharSequenceUtil.isNotBlank(advisor) ?
          advisor.replace("\0", "").replace("0x00", "").replace("0x", "") : null;
      analysisResult.setAdvisor(aiInterpretationAdvisor);
    }
    if (StrUtil.isNotBlank(analyze)) {
      String aiInterpretationAnalyze = CharSequenceUtil.isNotBlank(analyze) ?
          analyze.replace("\0", "").replace("0x00", "").replace("0x", "") : null;
      analysisResult.getPayloadAnalyze().setAnalyze(aiInterpretationAnalyze);
    }
    if (StrUtil.isNotBlank(payload)) {
      String aiInterpretationPayload = CharSequenceUtil.isNotBlank(payload) ?
          payload.replace("\0", "").replace("0x00", "").replace("0x", "") : null;
      analysisResult.getPayloadAnalyze().setPayload(aiInterpretationPayload);
    }
  }

}
