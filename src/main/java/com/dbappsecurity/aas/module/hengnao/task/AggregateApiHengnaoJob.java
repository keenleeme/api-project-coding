package com.dbappsecurity.aas.module.hengnao.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiDescEnum;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoResApiMergeLog;
import com.dbappsecurity.aas.module.hengnao.entity.ResApiAggregateBO;
import com.dbappsecurity.aas.module.hengnao.mapper.HengnaoMapper;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoResApiMergeLogService;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * 聚合相同类型的API任务
 *
 * @author zhen.li
 * @ClassName AggregateApiHengnaoJob.java
 * @createTime 2024/4/9 16:45:00
 */
@Slf4j
@Component
public class AggregateApiHengnaoJob extends IntelligenceServiceHengnaoJob {

  private final HengnaoMapper hengnaoMapper;
  private final ResApiService resApiService;
  private final HengnaoResApiMergeLogService hengnaoResApiMergeLogService;

  public AggregateApiHengnaoJob(HengnaoMapper hengnaoMapper, ResApiService resApiService,
      HengnaoResApiMergeLogService hengnaoResApiMergeLogService) {
    this.hengnaoMapper = hengnaoMapper;
    this.resApiService = resApiService;
    this.hengnaoResApiMergeLogService = hengnaoResApiMergeLogService;
  }

  /**
   * 恒脑API接口描述
   */
  @Override
  public HengnaoApiDescEnum hengnaoApiDesc() {
    return HengnaoApiDescEnum.API_AGGREGATE;
  }

  /**
   * 智能体ID在系统配置内的key
   *
   * @author zhen.li
   * @date 2024/4/8 14:31
   */
  @Override
  protected String intelligenceKey() {
    return "apiAggregateId";
  }

  /**
   * 准备请求参数
   */
  @Override
  public List<String> prepareRequest(LocalDateTime startTime, LocalDateTime endTime, Long maxResId) {
    // 获取请求报文数据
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
      // 智能体执行结果
      JSONObject data = responseData.getJSONObject("data");
      // 智能体解析信息
      JSONObject results = data.getJSONObject("results");
      // 敏感数据标签
      JSONArray aggregations = results.getJSONArray("aggregations");
      // 处理聚合API结果
      if (aggregations != null && !aggregations.isEmpty()) {
        handleAggregationsApiResults(request, aggregations, apiCallLogId);
      }
    } catch (Exception e) {
      log.error("聚合API-处理响应报文异常", e);
    }
  }

  /**
   * 处理聚合API结果
   *
   * @param request      请求报文
   * @param aggregations 聚合API结果
   * @param apiCallLogId API调用记录ID
   *
   * @author zhen.li
   * @date 2024/4/11 19:14
   */
  private void handleAggregationsApiResults(String request, JSONArray aggregations, String apiCallLogId) {
    JSONObject jsonObject = JSON.parseObject(request);
    // 聚合API资源所属的应用资源ID
    String appId = jsonObject.getString("appId");
    // 聚合API中包含的带大括号‘{}’的API路径列表
    List<String> containsBraceApiPathList =  new ArrayList<>();
    JSONArray apiPathArray = jsonObject.getJSONArray("containsBraceApiPathList");
    if (CollUtil.isNotEmpty(apiPathArray)) {
      containsBraceApiPathList = apiPathArray.toJavaList(String.class);
    }
    //  聚合API中包含的API资源ID列表
    String apiIdList = jsonObject.getString("apiIdList");
    for (Object aggregation : aggregations) {
      JSONObject resJson = JSON.parseObject(JSON.toJSONString(aggregation));
      String apiMethod = resJson.getString("method");
      // URL聚合结果
      String apiPath = resJson.getString("url");
      log.debug("聚合API-应用ID：{}, 聚合API方法: {}, 聚合API路径: {}", appId, apiMethod, apiPath);
      // 处理聚合结果,按照斜杠 / 拆分, 只要斜杠中包含{和},则说明可以执行API合并
      List<String> splitList = CollUtil.toList(apiPath.substring(1).split("/"));
      // 是否可以合并
      boolean canMerge = splitList.stream()
          .anyMatch(item -> CharSequenceUtil.isNotEmpty(item) && item.contains("{") && item.contains("}"));
      if (!canMerge) {
        log.debug("聚合API-应用ID：{}, 聚合API方法: {}, 聚合API路径: {} 不可以执行API合并", appId, apiMethod, apiPath);
        continue;
      }
      // 判断该聚合结果是否在带大括号‘{}’的API路径列表中
      boolean inBraceApiPathList = CollUtil.isNotEmpty(containsBraceApiPathList) &&
                                   containsBraceApiPathList.stream().anyMatch(item -> item.equals(apiPath));
      if (inBraceApiPathList) {
         log.debug("聚合API-应用ID：{}, 聚合API方法: {}, 聚合API路径: {} 在带大括号的API路径列表中 不可以执行API合并",
             appId, apiMethod, apiPath);
      }
      // 1. 获取所有可以合并的API
      Map<String, String> apiPathSegments = this.getApiPathSegments(splitList);
      int apiPathLength = splitList.size();
      log.info("聚合API-应用ID：{}, 聚合API方法: {}, 聚合API路径: {}, 分段路径: {} 可以执行API合并", appId, apiMethod, apiPath, JSON.toJSONString(apiPathSegments));
      List<ResApi> resApiList = this.resApiService.getBaseMapper().findAllResApiByPathSegmentsAppIdApiId(
          JSON.toJSONString(apiPathSegments), apiPathLength,
          apiMethod, appId, apiIdList);
      if (CollUtil.isNotEmpty(resApiList)) {
        // 2. 合并之前,先保存恒脑API聚合记录
        // 获取第一个API作为,合并到的API
        ResApi mergeToApi = resApiList.removeFirst();
        if (CollUtil.isNotEmpty(resApiList)) {
          // 获取合并后的apiPath以及api_param_config字段
          fillMergedResApiPathAndConfig(mergeToApi, apiPathLength, apiPathSegments);
          log.info("聚合API-应用ID：{}, 聚合API方法: {}, 聚合API路径: {} 开始执行API合并", appId, apiMethod, apiPath);
          log.info("聚合API-应用ID：{}, 合并到的API资源ID: {} 保存API聚合记录", appId, mergeToApi.getApiId());
          this.saveResApiMergeLog(apiCallLogId, mergeToApi.getApiId(), resApiList, apiPath);

          // 3. 合并API
          log.info("聚合API-应用ID：{}, 开始合并API,合并到API:{}", appId, mergeToApi.getApiId());
          Integer mergedCount = this.resApiService.mergeApiResFromDataBase(mergeToApi, resApiList);
          log.info("聚合API-应用ID：{}, 合并API成功,合并了{}个API", appId, mergedCount);
        } else {
          log.info("聚合API-应用ID：{}, 聚合API方法: {}, 聚合API路径: {} 没有API可以合并", appId, apiMethod, apiPath);
        }
      }
    }
  }

  private void fillMergedResApiPathAndConfig(ResApi mergeToApi, int apiPathLength, Map<String, String> apiPathSegments) {
    // 获取合并后的apiPath以及api_param_config字段
    Map<String, String> oldApiPathSegments = mergeToApi.getApiPathSegments();
    StringBuilder apiPathBuilder = new StringBuilder();
    int paramIndex = 1;
    List<ApiParamConfig> apiParamConfigs = new ArrayList<>();
    for (int i = 0; i < apiPathLength; i++) {
      String key = i + "";
      if (!apiPathSegments.containsKey(key)) {
        apiPathBuilder.append("/").append("{param")
            .append(paramIndex).append("}");
        String apiParamExample = oldApiPathSegments.get(key);
        ApiParamConfig apiParamConfig = new ApiParamConfig().setApiParamName("param" + paramIndex)
            .setApiParamIndex(i).setApiParamExample(apiParamExample);
        apiParamConfigs.add(apiParamConfig);
        paramIndex++;
      } else {
        apiPathBuilder.append("/").append(apiPathSegments.get(key));
      }
    }
    String newApiPath = apiPathBuilder.toString();
    mergeToApi.setApiPath(newApiPath)
        .setApiParamConfig(apiParamConfigs);
    log.info("聚合后的API路径：{}，配置信息：{}", newApiPath, JSON.toJSONString(apiParamConfigs));
  }

  /**
   * 批量保存恒脑API聚合记录
   *
   * @param apiCallLogId  API调用日志ID
   * @param mergedToApiId 合并到的API资源ID
   * @param resApiList    需要被合并的API资源集合
   *
   * @author zhen.li
   * @date 2024/4/12 16:06
   */
  private void saveResApiMergeLog(String apiCallLogId, String mergedToApiId, List<ResApi> resApiList, String aggregateApiPath) {
    List<HengnaoResApiMergeLog> hengnaoResApiMergeLogList = new ArrayList<>();
    List<String> apiIdList = resApiList.stream().map(ResApi::getApiId).toList();
    List<ResApi> apiList = new LambdaQueryChainWrapper<>(this.resApiService.getBaseMapper()).in(ResApi::getApiId,
        apiIdList).list();
    for (ResApi resApi : apiList) {
      HengnaoResApiMergeLog hengnaoResApiMergeLog = new HengnaoResApiMergeLog();
      BeanUtils.copyProperties(resApi, hengnaoResApiMergeLog);
      hengnaoResApiMergeLog.setHengnaoApiCallLogId(apiCallLogId)
          .setMergedToApiId(mergedToApiId)
          .setAggregateApiPath(aggregateApiPath)
          .setApiPathSegments(JSON.toJSONString(resApi.getApiPathSegments()))
          .setApiParamConfig(JSON.toJSONString(resApi.getApiParamConfig()))
          .setCreateTime(LocalDateTime.now())
          .setUpdateTime(LocalDateTime.now());
      hengnaoResApiMergeLogList.add(hengnaoResApiMergeLog);
    }
    // 批量保存恒脑API聚合记录
    this.hengnaoResApiMergeLogService.saveBatch(hengnaoResApiMergeLogList);
  }

  /**
   * 从API路径中获取API分段(不带参数化的路径)
   * <p>根据聚合结果,封装出api_path_segments,不带参数化部分的. 例如:</p>
   * <i>/api/user/{param2} 的路径分组为 {"0":"api", "1":"user"}
   * <i>/api/user/{param2}/info 的路径分组为 {"0":"api", "1":"user", "3":"info"}</i>
   *
   * @param segmentsList API路径分段集合
   *
   * @return java.util.Map<java.lang.String, java.lang.String>
   *
   * @author zhen.li
   * @date 2024/4/12 16:02
   */
  private Map<String, String> getApiPathSegments(List<String> segmentsList) {
    Map<String, String> apiPathSegments = new HashMap<>();
    for (int i = 0; i < segmentsList.size(); i++) {
      String segment = segmentsList.get(i);
      // 把不包含{和}的路径部分放入apiPathSegments中
      if (!(segment.contains("{") && segment.contains("}"))) {
        apiPathSegments.put(String.valueOf(i), segment);
      }
    }
    return apiPathSegments;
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
    log.debug("API聚合-准备请求参数");
    try {
      getRequestPacketAndSendRequest();
    } catch (Exception e) {
      log.error("恒脑API参数处理和结果处理异常", e);
    }
  }

  /**
   * 获取请求参数并发送请求
   * <p>1、实际聚合过程中，发送给恒脑的API路径中已包含‘{}’，且经恒脑分析后，没有给出聚合结果（但是恒脑把所有的API再返回），对结果解析时，会认为发送过去的包含‘{}’的API是恒脑处理的结果，造成误合并问题</p>
   *
   * @author zhen.li
   * @date 2024/9/4 17:00
   */
  public void getRequestPacketAndSendRequest() {
    // 获取API聚合批量处理大小
    HengnaoDbConfig hengnaoDbConfig = getHengnaoDbConfig();
    Integer batchSize = hengnaoDbConfig.getBatchSize();
    // 查询全量的应用ID集合
    List<String> appIdList = this.hengnaoMapper.findResAppListByCreateTime(null, null);
    // 遍历应用ID集合
    for (String appId : appIdList) {
      // 获取当前应用下的API资源中的路径数量
      List<ResApiAggregateBO> apiPathLengthList = this.hengnaoMapper.findResApiPathLengthByAppId(appId);
      for (ResApiAggregateBO lengthBO : apiPathLengthList) {
        Integer apiPathLength = lengthBO.getApiPathLength();
        // 路径长度为 apiPathLength 的 API资源数量
        Long apiNumByLength = lengthBO.getApiNum();
        log.info("应用ID：{}，API路径长度：{}，API资源数量：{}", appId, apiPathLength,
            apiNumByLength);
        // 根据appId+路径长度，再按照apiMethod分组查询API资源
        List<ResApiAggregateBO> apiMethodList = this.hengnaoMapper.findResApiMethodByAppIdAndApiPathLength(
            appId, apiPathLength);
        // 处理聚合结果
        this.handleSendAggregateRequest(apiMethodList, appId, apiPathLength, batchSize);
      }
    }
  }

  private void handleSendAggregateRequest(List<ResApiAggregateBO> apiMethodList, String appId, Integer apiPathLength, Integer batchSize) {
    // 遍历API请求方式返回集合
    for (ResApiAggregateBO apiMethodBO : apiMethodList) {
      // 获取当前应用下，当前路径长度下，当前请求方式下的API资源数量
      String apiMethod = apiMethodBO.getApiMethod();
      Long apiNumByMethod = apiMethodBO.getApiNum();
      log.info("应用ID：{}，API路径长度：{}，API请求方式：{}，API资源数量：{}", appId, apiPathLength,
          apiMethod, apiNumByMethod);
      // 查询当前应用下，当前路径长度下，当前请求方式下的API资源数据
      List<ResApi> apiList;
      long maxId = Long.MIN_VALUE;
      while (!(apiList = this.hengnaoMapper.findResApiList(maxId, appId, batchSize, apiPathLength, apiMethod)).isEmpty()) {
        StringBuilder sb = new StringBuilder();
        // 记录发起聚合的API资源的接口路径包含‘{}’的API接口路径
        List<String> containsBraceApiPathList = new ArrayList<>();
        List<String> aggregateApiIdList = new ArrayList<>();
        for (ResApi resApi : apiList) {
          maxId = Math.max(maxId, Long.parseLong(resApi.getApiId()));
          // 拼接API方法、API路径 格式:GET /api/user/123\n\tGET /api/user/info\n\tGET /api/user/save
          sb.append(resApi.getApiMethod()).append(" ").append(resApi.getApiPath()).append("\n\t");
          // 判断API路径是否包含 '{}'
          if (resApi.getApiPath().contains("{") && resApi.getApiPath().contains("}")) {
            containsBraceApiPathList.add(resApi.getApiPath());
          }
          aggregateApiIdList.add(resApi.getApiId());
        }
        List<String> requestPacketList = new ArrayList<>();
        JSONObject reqJson = new JSONObject();
        reqJson.put("api_info", sb.toString());
        reqJson.put("appId", appId);
        reqJson.put("containsBraceApiPath", containsBraceApiPathList);
        reqJson.put("apiIdList", CollUtil.join(aggregateApiIdList, ","));
        requestPacketList.add(reqJson.toJSONString());
        log.info("应用ID：{}, API路径长度：{}，API请求方式：{}, 发起API聚合请求，API数量为：{}", appId, apiPathLength, apiMethod, apiList.size());
        handleRequest(requestPacketList);
      }
    }
  }

}
