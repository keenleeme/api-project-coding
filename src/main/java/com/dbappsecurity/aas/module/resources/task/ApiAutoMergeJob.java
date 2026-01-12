package com.dbappsecurity.aas.module.resources.task;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.resources.entity.ApiAutoMergeConfig;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApiMergeTemplate;
import com.dbappsecurity.aas.module.resources.entity.ResApiMergeTemplateBO;
import com.dbappsecurity.aas.module.resources.entity.enums.AccountPickStatusEnum;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker.ExecutionStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ApiAutoMergeService;
import com.dbappsecurity.aas.module.resources.service.ResApiMergePolicyService;
import com.dbappsecurity.aas.module.schedule.core.IScheduledJob;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.stereotype.Component;

/**
 * API自动合并定时任务
 *
 * @author zhen.li
 * @ClassName ApiAutoMergeJob.java
 * @createTime 2023/6/29 19:30:00
 */
@Slf4j
@Component
public class ApiAutoMergeJob implements IScheduledJob {

  private static final AtomicBoolean API_AUTO_MERGE_JOB_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);

  private final ResAppMergeExecutionStatusLocker statusLocker;
  private Long apiAutoMergeThreshold = 0L;
  /**
   * 记录API合并模板Map
   **/
  private static final Map<String, ResApiMergeTemplateBO> apiMergeTemplateMap = new ConcurrentHashMap<>();
  /**
   * 记录超过阈值的API合并模板集合
   **/
  private static final Set<ResApiMergeTemplateBO> overThresholdApiMergeTemplates = Collections.synchronizedSet(
      new HashSet<>());

  /**
   * 线程池 核心线程数：10 最大线程数：10
   */
  private ThreadPoolExecutor poolExecutor;

  private final ApiAutoMergeService apiAutoMergeService;
  private final ResApiMergePolicyService resApiMergePolicyService;

  public ApiAutoMergeJob(ResAppMergeExecutionStatusLocker statusLocker, ApiAutoMergeService apiAutoMergeService, ResApiMergePolicyService resApiMergePolicyService) {
    this.statusLocker = statusLocker;
    this.apiAutoMergeService = apiAutoMergeService;
    this.resApiMergePolicyService = resApiMergePolicyService;
  }

  /**
   * 定时任务执行函数
   *
   * @author stream.shen
   * @date 2023/3/6 13:30
   */
  @Override
  public void exec() throws InterruptedException {
    long startMills = System.currentTimeMillis();
    poolExecutor = new ThreadPoolExecutor(10, 10, 0, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>());
    statusLocker.setLock(ExecutionStatusEnum.API_MERGE);
    try {
      log.info("apiMerge-API自动合并任务执行开始");
      // 1、获取API自动合并配置，判断是否启用API自动合并，若禁用，合并任务直接结束
      ApiAutoMergeConfig apiAutoMergeConfig = apiAutoMergeService.getApiAutoMergeConfig();
      if (AccountPickStatusEnum.DISABLE.getValue().equals(apiAutoMergeConfig.getApiAutoMergeEnable())) {
        log.warn("apiMerge-API自动合并禁用，API自动合并任务结束");
        return;
      }

      // 2、获取到定时任务bean对象名称
      String key = this.getClassBeanName();
      log.info("apiMerge-获取到定时任务bean对象名称：{}", key);

      // 3、获取API自动合并阈值
      apiAutoMergeThreshold = Long.parseLong(apiAutoMergeConfig.getApiAutoMergeThreshold());
      log.info("apiMerge-API自动合并阈值：{}", apiAutoMergeThreshold);

      // 4、按照应用分组和API数量阈值限制，查询达到API数量阈值的应用ID集合
      List<String> appIdList = apiAutoMergeService.getAppIdListByThreshold(apiAutoMergeThreshold);
      if (CollUtil.isEmpty(appIdList)) {
        log.info("apiMerge-没有达到API数量阈值的应用，暂时不需要API合并");
        return;
      }

      // 5、先查询所有的已经配置过合并规则的API，初始化到模板map中
      // log.info("apiMerge-已配置过Api合并规则的API，初始化到模板中");
      // this.initTemplateMap();

      // 6、遍历应用集合
      log.info("apiMerge-遍历应用集合，应用数量：{}，通过策略校验应用下的API路径", appIdList.size());
      // 设置线程名称
      poolExecutor.setThreadFactory(new CustomizableThreadFactory("apiMerge-ruleMatch-thread-pool-"));
      CountDownLatch ruleMatchCountDownLatch = new CountDownLatch(appIdList.size());

      long ruleMatchStartMills = System.currentTimeMillis();
      appIdList.forEach(appId -> {
        // 查询应用下的API数据，根据规则判断某个API是否满足校验规则
        log.info("apiMerge-应用ID：{}，校验当前应用下的API路径", appId);
        poolExecutor.execute(() -> {
          try {
            doMatchApiMergePolicyFromApp(appId);
          } catch (Exception e) {
            log.error("apiMerge-应用ID：{}，API路径策略匹配异常：", appId, e);
          } finally {
            ruleMatchCountDownLatch.countDown();
          }
        });
      });

      try {
        // 等待多线程处理应用下的API路径规则匹配完成
        ruleMatchCountDownLatch.await();
        log.info("apiMerge-应用下的API路径规则匹配完成，耗时：{}ms", System.currentTimeMillis() - ruleMatchStartMills);
      } catch (Exception e) {
        log.error("apiMerge-处理应用下的API路径规则匹配异常，API合并任务结束，多线程等待超时：", e);
        return;
      }

      // 判断超过阈值的API合并模板集合是否为空，为空直接结束
      if (CollUtil.isEmpty(overThresholdApiMergeTemplates)) {
        log.info("apiMerge-超过阈值的API合并模板集合为空，API自动合并任务执行结束，耗时：{} ms", System.currentTimeMillis() - startMills);
        return;
      }

      // 7、遍历所有超过阈值的API合并模板集合，执行API合并业务
      log.info("apiMerge-遍历所有超过阈值的API合并模板集合，执行API合并业务");
      this.doApiMerge();

      // 8、API合并之后，清空变量值
      log.info("apiMerge-API合并之后，清空静态变量值");
      this.clear();

      log.info("apiMerge-API自动合并任务执行结束，耗时：{}ms", System.currentTimeMillis() - startMills);
    } finally {
      // 线程池关闭
      poolExecutor.shutdown();
      statusLocker.releaseLock(ExecutionStatusEnum.API_MERGE);
    }
  }

  /**
   * 对应用下的API进行合并策略匹配
   *
   * @param appId 应用ID
   *
   * @author zhen.li
   * @date 2023/7/5 14:29
   */
  private void doMatchApiMergePolicyFromApp(String appId) {
    // 1. 使用游标分页获取数据，避免一次性加载过多数据导致OOM，且解决深度分页性能问题
    long maxApiId = Long.MIN_VALUE;
    int pageSize = 1000;
    while (true) {
      List<ResApiMergeTemplate> resApiMergeTemplatesByAppId = apiAutoMergeService.getResApiMergeTemplatesByCursor(false, appId, maxApiId, pageSize);
      if (CollUtil.isEmpty(resApiMergeTemplatesByAppId)) {
        break;
      }
      for (ResApiMergeTemplate el : resApiMergeTemplatesByAppId) {
        processSingleApiMergeTemplate(el);
      }
      // 更新 maxApiId 为当前批次的最后一条记录的API ID
      maxApiId = Long.parseLong(resApiMergeTemplatesByAppId.getLast().getApiId());
      // 如果查询数量少于pageSize，说明是最后一页
      if (resApiMergeTemplatesByAppId.size() < pageSize) {
        break;
      }
    }
  }

  /**
   * 处理单个API合并模板匹配逻辑
   */
  private void processSingleApiMergeTemplate(ResApiMergeTemplate el) {
    String apiPathSegments = el.getApiPathSegments();
    if (StrUtil.isBlank(apiPathSegments)) {
      return;
    }

    JSONObject apiPathSegmentsJson = JSONObject.parseObject(apiPathSegments);
    if (CollUtil.isEmpty(apiPathSegmentsJson)) {
      return;
    }

    AtomicInteger mergeParamIndex = new AtomicInteger(1);
    // API分段合并配置信息，每个分段进行规则匹配
    List<ApiParamConfig> apiParamConfigs = new ArrayList<>();
    
    // 使用entrySet遍历，避免多次查找
    for (Map.Entry<String, Object> entry : apiPathSegmentsJson.entrySet()) {
      String apiParamIndex = entry.getKey();
      String apiParamExample = StrUtil.toString(entry.getValue());
      
      // 利用API合并策略依次对分段进行规则匹配，分段值可能为空字符串 例如：/api/user/
      if (StrUtil.isBlank(apiParamExample)) {
        continue;
      }
      
      // 规则匹配结果，匹配成功，则需要把API数据存入模板
      boolean matchResult = resApiMergePolicyService.getApiPathSegmentMatchResult(apiParamExample);
      
      if (matchResult) {
        String apiParamName = "param" + mergeParamIndex.getAndIncrement();
        ApiParamConfig apiParamConfig = new ApiParamConfig()
            .setApiParamIndex(Integer.valueOf(apiParamIndex))
            .setApiParamName(apiParamName)
            .setApiParamExample(apiParamExample);
        apiParamConfigs.add(apiParamConfig);
      }
    }

    // 判断分段规则匹配结果集是否为空，为空直接返回，表明该API无需合并
    if (CollUtil.isEmpty(apiParamConfigs)) {
      return;
    }
    
    el.setApiParamConfig(JSONObject.toJSONString(apiParamConfigs));
    // 根据API分段配置信息化简apiPath字段
    String apiPath = this.combineApiPath(apiParamConfigs, apiPathSegmentsJson);
    el.setApiPath(apiPath);
    // 处理判断是否可为API合并模板
    this.computeTemplateMap(el);
  }

  /**
   * 执行API合并逻辑
   *
   * @author zhen.li
   * @date 2023/7/5 11:31
   */
  private void doApiMerge() {
    // 对超过阈值的API合并模板处理
    int templateSize = overThresholdApiMergeTemplates.size();

    // 设置线程名称
    poolExecutor.setThreadFactory(new CustomizableThreadFactory("apiMerge-taskExec-thread-pool-"));
    CountDownLatch countDownLatch = new CountDownLatch(templateSize);

    long apiMergeStartMills = System.currentTimeMillis();
    overThresholdApiMergeTemplates.forEach(el -> poolExecutor.execute(() -> {
      long singleApiMergeStartMills = System.currentTimeMillis();
      String mergeTemplate = el.getAppId() + "-" + el.getApiMethod() + "-" + el.getApiPath();
      log.info("apiMerge-API合并模板：{}", mergeTemplate);
      Integer apiMergeCount = 0;
      try {
        // 执行API合并集体逻辑
        apiMergeCount = apiAutoMergeService.handleApiMergeByTemplate(el);
      } catch (Exception e) {
        log.error("apiMerge-API合并模板：{}, API合并异常：", mergeTemplate, e);
      } finally {
        countDownLatch.countDown();
        log.info("apiMerge-API合并模板：{}，API合并数量：{}，合并执行耗时：{}ms",
            mergeTemplate, apiMergeCount, System.currentTimeMillis() - singleApiMergeStartMills);
      }
    }));
    try {
      // 等待所有线程执行完毕
      countDownLatch.await();
      log.info("apiMerge-API合并任务执行完成，耗时：{}ms", System.currentTimeMillis() - apiMergeStartMills);
    } catch (Exception e) {
      log.error("apiMerge-API合并模板处理API合并多线程等待超时：", e);
    }
  }

  /**
   * 组合API模板的apiPath
   *
   * @param apiParamConfigs     API合并参数配置
   * @param apiPathSegmentsJson API分段参数
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2023/7/5 11:32
   */
  private String combineApiPath(List<ApiParamConfig> apiParamConfigs, JSONObject apiPathSegmentsJson) {
    apiParamConfigs.forEach(el -> apiPathSegmentsJson.put(el.getApiParamIndex().toString(),
        StrPool.DELIM_START + el.getApiParamName() + StrPool.DELIM_END));
    
    // 使用Stream按照Index排序拼接，确保路径顺序正确
    return StringPool.SLASH + apiPathSegmentsJson.entrySet().stream()
        .sorted(java.util.Comparator.comparingInt(e -> Integer.parseInt(e.getKey())))
        .map(e -> e.getValue().toString())
        .collect(java.util.stream.Collectors.joining(StringPool.SLASH));
  }

  /**
   * 对满足合并策略的API处理计算，放入模板集合中
   *
   * @param resApi            API资源数据
   *
   * @author zhen.li
   * @date 2023/7/5 11:25
   */
  private void computeTemplateMap(ResApiMergeTemplate resApi) {
    String key = resApi.getAppId() + "_" + resApi.getApiMethod() + "_" + resApi.getApiPath();
    apiMergeTemplateMap.compute(key,(s, v) -> {
      // 如果模板中不存在key，新建保存
      if(v == null){
        ResApiMergeTemplateBO bo = new ResApiMergeTemplateBO();
        this.fillResApiMergeTemplateBO(bo, resApi);
        return bo;
      }else {
        // 如果模板中已经存在key，且数量不超过阈值，数量加1
        if(v.getApiMergeCount().get() < apiAutoMergeThreshold){
          // API合并模板对应的数量加1
          long apiMergeCount = v.incrementApiMergeCount();
          // 如果达到阈值，直接存入特定集合
          if (apiMergeCount >= apiAutoMergeThreshold) {
            overThresholdApiMergeTemplates.add(v);
          }
        }
        return v;
      }
    });
  }

  /**
   * 填充API合并模板数据，
   *
   * @param template API合并模板
   * @param resApi   API资源数据
   *
   * @author zhen.li
   * @date 2023/7/5 11:28
   */
  private void fillResApiMergeTemplateBO(ResApiMergeTemplateBO template, ResApiMergeTemplate resApi) {
    BeanUtil.copyProperties(resApi, template);
    String apiPathSegments = resApi.getApiPathSegments();
    JSONObject apiPathSegmentsJson = JSONObject.parseObject(apiPathSegments);
    template.setApiPathSegmentsLength(apiPathSegmentsJson.size());
    List<ApiParamConfig> apiParamConfigs = JSONObject.parseArray(resApi.getApiParamConfig(),
        ApiParamConfig.class);
    apiParamConfigs.forEach(apc -> apiPathSegmentsJson.remove(apc.getApiParamIndex().toString()));
    template.setApiPathSegmentsTemplate(apiPathSegmentsJson.toJSONString());
  }

  /**
   * 获取定时任务单例执行锁
   *
   * @return java.util.concurrent.atomic.AtomicBoolean
   *
   * @author stream.shen
   * @date 2023/4/24 10:57
   */
  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return API_AUTO_MERGE_JOB_SINGLETON_EXECUTION_LOCK;
  }

  /**
   * 对替换数据源做预处理
   *
   * @param data 替换数据源
   *
   * @author stream.shen
   * @date 2023/6/15 10:30
   */
  @Override
  public void dataDeal(Map<String, Object> data) {

  }

  @Override
  public void run() {
    IScheduledJob.super.run();
  }

  /**
   * 清空类变量
   *
   * @author zhen.li
   * @date 2023/7/4 9:18
   */
  private void clear() {
    apiAutoMergeThreshold = 0L;
    apiMergeTemplateMap.clear();
    overThresholdApiMergeTemplates.clear();
  }
}
