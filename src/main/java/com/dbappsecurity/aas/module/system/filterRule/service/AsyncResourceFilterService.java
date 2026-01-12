package com.dbappsecurity.aas.module.system.filterRule.service;

import static com.dbappsecurity.aas.common.jni.PolicyMatchNativeService.blackWhiteResourceFilter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.LogKafkaConsumerStartCommand;
import com.dbappsecurity.aas.event.LogKafkaConsumerStopCommand;
import com.dbappsecurity.aas.event.ResAccountDeleteEvent;
import com.dbappsecurity.aas.event.ResApiDeleteEvent;
import com.dbappsecurity.aas.event.ResAppDeleteEvent;
import com.dbappsecurity.aas.event.ResUrlDeleteEvent;
import com.dbappsecurity.aas.module.asset.group.service.AssetGroupService;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditAggService;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivision;
import com.dbappsecurity.aas.module.policy.apiDivision.mapper.PolicyArtificialDivisionMapper;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyBehaviorApiApiRelationService;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyBehaviorService;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.resources.entity.AccountPick;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog;
import com.dbappsecurity.aas.module.resources.entity.ResAppFileRelate;
import com.dbappsecurity.aas.module.resources.entity.ResAppIpPortRelation;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.handler.AccountPickHandler;
import com.dbappsecurity.aas.module.resources.mapper.AccountPickMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAccountMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResApiDataTagHitLogMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppFileRelateMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppIpPortRelationMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResFileMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResUrlMapper;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker.ExecutionStatusEnum;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorMapper;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorResApiRelationService;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityMapper;
import com.dbappsecurity.aas.module.risk.fragility.service.PolicyFragilityService;
import com.dbappsecurity.aas.module.search.condition.service.SearchConditionService;
import com.dbappsecurity.aas.module.system.filterRule.annotation.ResourceFilterAspect;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterBodyInfoBO;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRule;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleBO;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleForResourceBO;
import com.dbappsecurity.aas.module.system.filterRule.entity.ResourceFilterQuery;
import com.dbappsecurity.aas.module.system.filterRule.entity.enums.FilterRuleClassEnum;
import com.dbappsecurity.aas.module.system.filterRule.mapper.FilterRuleMapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.stereotype.Service;

/**
 * 异步处理资源过滤服务
 *
 * @author zhen.li
 * @className AsyncResourceFilterService.java
 * @createTime 2023/3/23 18:45:00
 */
@Service
public class AsyncResourceFilterService {

  private static final Logger log = LoggerFactory.getLogger(AsyncResourceFilterService.class);

  private static final String DIP_CONFIG = "dipConfig";
  private static final Long PAGE_SIZE = 1000000L;

  private final FilterRuleMapper filterRuleMapper;
  private final ResApiMapper resApiMapper;
  private final RiskFragilityMapper riskFragilityMapper;
  private final PolicyFragilityService policyFragilityService;
  private final PolicyBehaviorService policyBehaviorService;
  private final ResAppMapper resAppMapper;
  private final ResAppIpPortRelationMapper resAppIpPortRelationMapper;
  private final ResAccountMapper resAccountMapper;
  private final ResAppFileRelateMapper resAppFileRelateMapper;
  private final ResFileMapper resFileMapper;
  private final RiskBehaviorMapper riskBehaviorMapper;
  private final PolicyBehaviorApiApiRelationService policyBehaviorApiApiRelationService;
  private final ResApiDataTagHitLogMapper resApiDataTagHitLogMapper;
  private final FilterRuleService filterRuleService;
  private final ResAppMergeExecutionStatusLocker statusLocker;
  private final LogAuditAggService logAuditAggService;
  private final AccountPickMapper accountPickMapper;
  private final PolicyArtificialDivisionMapper policyArtificialDivisionMapper;
  private final KafkaSender kafkaSender;
  private final SearchConditionService searchConditionService;
  private final ResUrlMapper resUrlMapper;
  private final Map<String, Boolean> checkedMap = new ConcurrentHashMap<>();
  private final List<String> ignoreRules = CollUtil.toList("sip", "rspCode", "reqBody", "filterReqHeader", "rspBody", "filterRspHeader");
  private final RiskBehaviorResApiRelationService riskBehaviorResApiRelationService;
  private final AssetGroupService assetGroupService;

  public AsyncResourceFilterService(FilterRuleMapper filterRuleMapper, ResApiMapper resApiMapper,
      RiskFragilityMapper riskFragilityMapper, PolicyFragilityService policyFragilityService,
      PolicyBehaviorService policyBehaviorService, ResAppMapper resAppMapper,
      ResAppIpPortRelationMapper resAppIpPortRelationMapper, ResAccountMapper resAccountMapper,
      ResAppFileRelateMapper resAppFileRelateMapper, ResFileMapper resFileMapper,
      RiskBehaviorMapper riskBehaviorMapper, PolicyBehaviorApiApiRelationService policyBehaviorApiApiRelationService,
      ResApiDataTagHitLogMapper resApiDataTagHitLogMapper,
      FilterRuleService filterRuleService, ResAppMergeExecutionStatusLocker statusLocker,
      LogAuditAggService logAuditAggService, KafkaSender kafkaSender, AccountPickMapper accountPickMapper,
      PolicyArtificialDivisionMapper policyArtificialDivisionMapper, SearchConditionService searchConditionService,
      ResUrlMapper resUrlMapper, RiskBehaviorResApiRelationService riskBehaviorResApiRelationService, AssetGroupService assetGroupService) {
    this.filterRuleMapper = filterRuleMapper;
    this.resApiMapper = resApiMapper;
    this.riskFragilityMapper = riskFragilityMapper;
    this.policyFragilityService = policyFragilityService;
    this.policyBehaviorService = policyBehaviorService;
    this.resAppMapper = resAppMapper;
    this.resAppIpPortRelationMapper = resAppIpPortRelationMapper;
    this.resAccountMapper = resAccountMapper;
    this.resAppFileRelateMapper = resAppFileRelateMapper;
    this.resFileMapper = resFileMapper;
    this.riskBehaviorMapper = riskBehaviorMapper;
    this.policyBehaviorApiApiRelationService = policyBehaviorApiApiRelationService;
    this.resApiDataTagHitLogMapper = resApiDataTagHitLogMapper;
    this.filterRuleService = filterRuleService;
    this.statusLocker = statusLocker;
    this.logAuditAggService = logAuditAggService;
    this.accountPickMapper = accountPickMapper;
    this.policyArtificialDivisionMapper = policyArtificialDivisionMapper;
    this.kafkaSender = kafkaSender;
    this.searchConditionService = searchConditionService;
    this.resUrlMapper = resUrlMapper;
    this.riskBehaviorResApiRelationService = riskBehaviorResApiRelationService;
    this.assetGroupService = assetGroupService;
    initCheckMap();
  }

  private void initCheckMap() {
    checkedMap.clear();
    checkedMap.put(DIP_CONFIG, false);
  }

  /**
   * 线程池 核心线程数：10 最大线程数：10
   */
  private final ThreadPoolExecutor executor = new ThreadPoolExecutor(10, 10, 0, TimeUnit.SECONDS,
      new LinkedBlockingQueue<>(), new CustomizableThreadFactory("resource-filter-task-thread-pool-"));

  private static final ScheduledThreadPoolExecutor scheduledExecutor = new ScheduledThreadPoolExecutor(3,
      new CustomizableThreadFactory("resource-filter-scheduled-thread-pool-"));
  private Integer singleHandleMaxSize = 5000;


  /**
   * 使用自定义线程池执行资产过滤任务 实现线程复用，减少频繁创建、销毁线程的资源消耗
   *
   * @param filterRuleId 过滤规则ID
   *
   * @author zhen.li
   * @date 2023/3/24 13:50
   */
  public void asyncHandleResourceFilter(Object filterRuleId) {
    // 通过延时线程池执行
    scheduledExecutor.schedule(() -> {
      statusLocker.setLock(ExecutionStatusEnum.RESOURCE_FILTER);
      try {
        if (ObjectUtil.isNotNull(filterRuleId)) {
          // 当过滤规则ID不为空时，可能为多个值
          List<String> filterRuleIds = CollUtil.toList(StrUtil.toString(filterRuleId).split(","));
          // 当同时启用多个资产过滤规则时，将资产过滤任务改成统一执行
          List<FilterRuleBO> filterRuleBOS = new ArrayList<>();
          for (String ruleId : filterRuleIds) {
            // 资产过滤执行之后，释放过滤规则ID本地缓存
            ResourceFilterAspect.filterRuleIds.remove(ruleId);
            FilterRule filterRule1 = filterRuleMapper.selectById(ruleId);
            if (filterRule1 != null) {
              FilterRuleBO filterRuleBO = new FilterRuleBO();
              BeanUtil.copyProperties(filterRule1, filterRuleBO);
              filterRuleBOS.add(filterRuleBO);
            }
          }
          if (CollUtil.isNotEmpty(filterRuleBOS)) {
            handleResourceFilter(filterRuleBOS);
          }
        }
      } finally {
        statusLocker.releaseLock(ExecutionStatusEnum.RESOURCE_FILTER);
      }
    }, 60L, TimeUnit.SECONDS);
  }

  private void handleResourceFilter(List<FilterRuleBO> filterRuleBOS) {
    FilterRuleBO filterRuleBO = filterRuleBOS.getFirst();
    Integer filterRuleStatus = filterRuleBO.getFilterRuleStatus();
    // 当配置的流量过滤规则为启用时，才去执行资产过滤逻辑
    if (!filterRuleStatus.equals(1)) {
      log.warn("当前资产过滤规则：{} 为禁用状态，不执行资产过滤任务", filterRuleBO.getFilterRuleName());
      return;
    }
    List<FilterRuleBO> tempFilterRuleList = new ArrayList<>(filterRuleBOS);
    for (FilterRuleBO ruleBO : tempFilterRuleList) {
      // 当配置的流量过滤规则，包含忽略的规则类型，不执行资产过滤任务
      if (checkFilterRuleContainsIgnoreRule(ruleBO)) {
        log.warn("{}-当配置的流量过滤规则忽略的类型时，不执行资产过滤任务", ruleBO.getFilterRuleName());
        filterRuleBOS.remove(ruleBO);
      }
    }
    // 立即生效资产过滤任务执行
    resourceFilter(filterRuleBOS);
  }

  /**
   * 判断过滤规则是否包含忽略执行的配置
   *
   * @param filterRuleBO 过滤规则业务类
   * @return boolean
   *
   * @author zhen.li
   * @date 2023/7/6 19:44
  */
  private boolean checkFilterRuleContainsIgnoreRule(FilterRuleBO filterRuleBO) {
    String filterRuleConfig = filterRuleBO.getFilterRuleConfig();
    JSONArray filterRuleConfigArray = JSONObject.parseArray(filterRuleConfig);
    // 判断是否包含请求头和响应头配置
    for (Object config : filterRuleConfigArray) {
      JSONObject configJson = JSONObject.parseObject(JSONObject.toJSONString(config));
      // 获取规则配置类型，判断忽略规则中是否包含该类型
      String filterType = configJson.getString("filterType");
      if (StrUtil.isNotBlank(filterType) && ignoreRules.contains(filterType)) {
        return true;
      }
    }
    return false;
  }

  /**
   * 立即生效资产过滤任务执行 资源过滤可以分成3个部分 1、API删除； 2、脆弱性风险删除； 3、行为风险删除
   *
   * @author zhen.li
   * @date 2023/3/29 15:49
   */
  public void resourceFilter(List<FilterRuleBO> filterRuleBOS) {
    FilterRuleBO filterRuleBO = filterRuleBOS.getFirst();
    // 流量过滤类型 black | white
    FilterRuleClassEnum filterRuleClass = filterRuleBO.getFilterRuleClass();
    // 如果流量过滤类型为 black 黑名单类型 则 只需要考虑当前黑名单类型即可
    // 默认为黑名单配置
    List<FilterRuleForResourceBO> frList = new ArrayList<>();
    // 如果流量过滤类型为 white 白名单类型 则 需要考虑所有的白名单类型
    if (FilterRuleClassEnum.WHITE.equals(filterRuleClass)) {
      // 整合当前所有白名单配置信息
      frList = getWhiteFilterRuleList();
    } else {
      for (FilterRuleBO ruleBO : filterRuleBOS) {
        FilterRuleForResourceBO filterRuleForResourceBO = new FilterRuleForResourceBO();
        BeanUtils.copyProperties(ruleBO, filterRuleForResourceBO);
        filterRuleForResourceBO.setFilterRuleClass(ruleBO.getFilterRuleClass().getValue());
        frList.add(filterRuleForResourceBO);
      }
    }

    // 当过滤规则选择目的IP过滤时，过滤规则配置中包含了‘安全域’配置，重构过滤规则配置
    String filterRuleList = this.recomposeFilterRuleWhenSipAndDipRuleContainsSecurityDomainConfig(frList);

    // 查看过滤规则配置中是否包含 目的IP、目的端口 配置
    this.checkConfigFilterType(filterRuleList);

    log.info("-------过滤规则配置信息：{}", filterRuleList);

    // 执行资产过滤任务
    this.doResourceFilter(filterRuleList);
  }

  private void doResourceFilter(String filterRuleList) {
    log.info("资产过滤任务开始执行");
    long startMillis = System.currentTimeMillis();
    // 执行资产删除任务
    try {
      //kafka消费暂停，避免消费中的日志干扰
      //TODO 等告警入库文件入库优化改造完了就不再停止kafka消费
      EventPublisher.publishEvent(new LogKafkaConsumerStopCommand(filterRuleList));
      // 删除API资源
      execApiResourceDel(filterRuleList);
      // 删除API和URL资源之后，删除无API和URL的应用资源
      execAppResourceDel();
    } catch (Exception e) {
      log.warn("执行资产删除任务失败：{}", e.getMessage());
    } finally {
      try {
        kafkaSender.sendMessage(PolicyConfHandler.POLICY_CONF_TOPIC, filterRuleList);
        kafkaSender.sendMessage(AccountPickHandler.ACCOUNT_PICK_TOPIC, filterRuleList);
        EventPublisher.publishEvent(new LogKafkaConsumerStartCommand(filterRuleList));
        initCheckMap();
      } catch (Exception e) {
        log.error("下发Kafka通知给C端异常", e);
      }
    }
    log.info("资产过滤任务结束执行，耗时：{}", System.currentTimeMillis() - startMillis);
  }

  private void checkConfigFilterType(String filterRuleList) {
    List<FilterRuleForResourceBO> forResourceBOList = JSON.parseArray(filterRuleList,
        FilterRuleForResourceBO.class);
    for (FilterRuleForResourceBO resourceBO : forResourceBOList) {
      String filterRuleConfig = resourceBO.getFilterRuleConfig();
      JSONArray configArray = JSON.parseArray(filterRuleConfig);
      for (Object config : configArray) {
        JSONObject configJson = JSON.parseObject(JSON.toJSONString(config));
        String filterType = configJson.getString("filterType");
        if ("dip".equals(filterType) || "dport".equals(filterType)) {
          checkedMap.put(DIP_CONFIG, true);
          log.debug("当前资产过滤策略配置包含目的IP或目的端口规则");
        }
      }
    }
  }

  /**
   * 获取当前所有白名单配置信息
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2023/3/24 15:36
   */
  private List<FilterRuleForResourceBO> getWhiteFilterRuleList() {
    return filterRuleMapper.findWhiteFilterRuleList();
  }

  /**
   * 当过滤规则选择源IP或目的IP过滤时，过滤规则配置中包含了‘安全域’配置，重构过滤规则配置
   *
   * @param filterRuleList 过滤规则集合
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2023/6/6 11:19
  */
  private String recomposeFilterRuleWhenSipAndDipRuleContainsSecurityDomainConfig(List<FilterRuleForResourceBO> filterRuleList) {
    filterRuleService.handleFilterRuleConfig(filterRuleList);
    return JSONUtil.toJsonStr(filterRuleList);
  }

  public static String execJniSoLibrary(String filterBodyInfo, String filterRuleList) {
    long startMills = System.currentTimeMillis();
    String filterResult = null;
    try {
      filterResult = blackWhiteResourceFilter(filterRuleList, filterBodyInfo);
      int size = 0;
      if (filterResult != null) {
        size = filterResult.length() / 22;
      }
      log.debug("资产过滤匹配结果估算数量：{}", size);
      log.debug("资产过滤匹配结果：{}", filterResult);
    } catch (Exception e) {
      log.warn("执行JNI动态库失败：", e);
    }
    log.debug("调用JNI动态库方法响应时间：{} ms", System.currentTimeMillis() - startMills);
    return filterResult;
  }

  /**
   * 执行资产删除任务
   * 1、获取所有API列表（包含字段：app_ip + app_domain + api_path + api_method）对应本地方法字段 - filterBodyInfo;
   * 获取过滤规则集合（包含字段：filterRuleClass + filterRuleConfig + filterRuleConfigExpression）对应本地方法字段 - filterRuleList;
   * 2、调用本地方法对API列表进行规则组匹配，匹配结果为匹配成功的API集合；
   * 3、解析API集合，说明集合内的API都要被删除，根据API关联脆弱性风险，删除响应的脆弱性风险；注意：脆弱性风险和行为的规则配置关联该apiId的都要同步修改；
   * 4、根据需要删除API集合查询关联的应用ID集合，再遍历应用ID集合，判断当前应用下是否所有API都被删除，说明当前应用需要被删除；
   * 5、当某应用被删除的时候，该应用关联的所有账号和URL资源都需要被删除；如果该应用关联的文件只与该应用有关联关系，则该应用关联的文件也需要被删除；
   *
   * @author zhen.li
   * @date 2023/3/24 10:25
   */
  private void execApiResourceDel(String filterRuleList) {
    long startMillis = System.currentTimeMillis();
    log.info("资产删除API资源任务开始执行");
    // 1、获取所有API列表（只包含API数据），该数据量可能会很大，此处要做分页拉取
    log.debug("对所有API资源做分页拉取");
    Long apiCount = resApiMapper.findResApiFilterBodyInfoCount();
    log.info("当前API资源的总数：{}", apiCount);
    List<CompletableFuture<Void>> futures = new ArrayList<>();
    List<String> needDeleteApiIdList = Collections.synchronizedList(new LinkedList<>());
    // 查询所有的API数据，响应时间会很慢
    long millis = System.currentTimeMillis();
    List<FilterBodyInfoBO> filterBodyInfoBOList = getResApiFilterBodyInfoListByPage(apiCount);
    // 当该环境内的API数量超过100万，则默认单次处理最大值由5000变成10000
    if (filterBodyInfoBOList.size() > 1000000) {
      singleHandleMaxSize = 10000;
    }
    List<List<FilterBodyInfoBO>> filterBodyInfoGroupList = CollUtil.split(filterBodyInfoBOList, singleHandleMaxSize);
    log.info("查询所有的API数据，耗时：{} ms", System.currentTimeMillis() - millis);
    for (List<FilterBodyInfoBO> filterBodyInfoList : filterBodyInfoGroupList) {
      CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
        long timeMillis = System.currentTimeMillis();
        // 调用C段SO动态库，执行API资源信息过滤
        this.execFilterApiTask(filterBodyInfoList, filterRuleList, needDeleteApiIdList);
        log.info("本次资产删除API资源任务执行耗时：{} ms", System.currentTimeMillis() - timeMillis);
      }, executor);
      futures.add(future);
    }
    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

    // 最后删除API资源
    if (CollUtil.isNotEmpty(needDeleteApiIdList)) {
      this.deleteApiResource(needDeleteApiIdList);
    }

    // 二次处理清理行为风险
    this.deleteRiskBehaviorSecondHandle();

    log.info("资产删除API资源任务结束执行，耗时：{} ms", System.currentTimeMillis() - startMillis);
  }

  private void execFilterApiTask(List<FilterBodyInfoBO> filterBodyInfoBOS, String filterRuleList, List<String> needDeleteApiIdList) {
    log.info(">>> 本次查询的API数据量为：{} <<<", filterBodyInfoBOS.size());
    if (CollUtil.isEmpty(filterBodyInfoBOS)) {
      log.debug("本次资产过滤的数据为空，说明配置了源IP或响应码配置且API资源表内所有数据的源IP和响应码都没有刷新入库，终止本次过滤任务");
      return;
    }
    String filterBodyInfo = JSONUtil.toJsonStr(filterBodyInfoBOS);
    // 2、调用本地方法对API列表进行规则组匹配
    String filterResult = execJniSoLibrary(filterBodyInfo, filterRuleList);
    // 如果结果为空，直接返回
    if (CharSequenceUtil.isBlank(filterResult)) {
      log.debug("获取JNI动态库校验结果为空");
      return;
    }
    // 3、解析API集合，删除API和关联的脆弱性风险，以及更新风险策略配置的例外规则（脆弱性风险、行为风险）
    List<String> resApiIdList;
    try {
      resApiIdList = CollUtil.distinct(JSON.parseArray(filterResult, String.class));
    } catch (Exception e) {
      log.warn("解析API集合异常，资产删除任务终止：", e);
      return;
    }

    if (CollUtil.isEmpty(resApiIdList)) {
      log.debug("没有需要删除的API资源");
      return;
    }

    // 获取需要处理的API资源ID数量，若数量过大，则将拆分成小数组，再分别进行处理
    handleExecResourceDel(resApiIdList);

    // 删除API资源, 组合到一起，最后批量删除
    needDeleteApiIdList.addAll(resApiIdList);
  }

  /**
   * 分页获取过滤主体信息列表
   * <p>
   *   如果API资源数量超过 1000000，则需要通过分页方式获取，数据量过大的话，单次获取数据库扛不住。
   *   每页数量按 1000000 进行分页
   * </p>
   *
   * @param totalCount API资源总数
   * @return java.util.List<com.dbappsecurity.aas.module.system.filterRule.entity.FilterBodyInfoBO>
   * @author zhen.li
   * @date 2024/5/29 9:50
  */
  private List<FilterBodyInfoBO> getResApiFilterBodyInfoListByPage(Long totalCount) {
    ResourceFilterQuery query = new ResourceFilterQuery();
    query.setHasDipConfig(checkedMap.get(DIP_CONFIG));
    long maxApiId = Long.MIN_VALUE;
    if (totalCount < PAGE_SIZE) {
      query.setMaxAssetId(maxApiId);
      return resApiMapper.findResApiFilterBodyInfo(query);
    }
    List<FilterBodyInfoBO> filterBodyInfoList = new ArrayList<>();
    List<FilterBodyInfoBO> pageList;
    long startMills = System.currentTimeMillis();
    int i = 0;
    while (!(pageList = resApiMapper.findResApiFilterBodyInfo(query)).isEmpty()) {
      log.info("API资源分页查询处理第 {} 页，耗时：{} ms", ++i, System.currentTimeMillis() - startMills);
      filterBodyInfoList.addAll(pageList);
      maxApiId = Long.parseLong(pageList.getLast().getElementId());
      query.setMaxAssetId(maxApiId);
      startMills = System.currentTimeMillis();
    }
    return filterBodyInfoList;
  }

  private void deleteApiResource(List<String> resApiIdList) {
    List<List<String>> resApiIdGroupList = CollUtil.split(resApiIdList, singleHandleMaxSize);
    for (List<String> list : resApiIdGroupList) {
      //查询出这些API ID对应的应用ID列表，为下一步发布删除事件做准备
      List<Long> appIdList = this.resApiMapper.findAppIdByApiId(list);

      int deleteNum = resApiMapper.deleteByIds(list);
      log.info("删除API资源数量：{}", deleteNum);

      //通知API入库部分不要再入这条API了。这里在API删除之后才发通知，避免API匹配服务在处理流量时删除缓存之后瞬间又从数据库拉取API树
      EventPublisher.publishEvent(new ResApiDeleteEvent(list, appIdList));

      // 删除API资源数据标签命中记录
      LambdaQueryWrapper<ResApiDataTagHitLog> wrapper1 = new LambdaQueryWrapper<>();
      wrapper1.in(ResApiDataTagHitLog::getApiId, list);
      resApiDataTagHitLogMapper.delete(wrapper1);
      // 删除API资源关联人工划分策略记录
      LambdaQueryWrapper<PolicyArtificialDivision> wrapper3 = new LambdaQueryWrapper<>();
      wrapper3.in(PolicyArtificialDivision::getResourceId, list);
      policyArtificialDivisionMapper.delete(wrapper3);
      // 处理与API资源有关的查询视图配置
      searchConditionService.handleSearchConditionAfterApiDeleted(list);
    }
    // 根据API资源清理行为风险关联的资产
    deleteRiskBehaviorRelatedResource(resApiIdList, resApiIdGroupList);
  }

  /**
   * 分组处理资产删除任务
   *
   * @param resApiIdList 分组后的API资源ID集合
   *
   * @author zhen.li
   * @date 2023/4/24 11:33
   */
  private void handleExecResourceDel(List<String> resApiIdList) {
    // 删除API资源相关资产
    try {
      deleteResApiRelatedResource(resApiIdList);
    } catch (Exception e) {
      log.error("删除API资源相关资产异常：", e);
    }
  }

  /**
   * 删除API资源相关资产
   *
   * @param resApiIdList API资源ID集合
   *
   * @author zhen.li
   * @date 2023/3/27 15:25
   */
  public void deleteResApiRelatedResource(List<String> resApiIdList) {
    // 删除API关联的脆弱性风险
    riskFragilityMapper.deleteByBatchApiIds(resApiIdList);
    log.info("删除脆弱性风险");
    // 更新脆弱性风险例外规则与API关联关系
    log.info("更新脆弱性风险例外规则与API关联关系");
    policyFragilityService.handlePolicyFragilityResApiIgnoreRelation(resApiIdList);
    // 更新行为风险例外规则与API关联关系
    log.debug("更新行为风险例外规则与API关联关系");
    policyBehaviorService.handlePolicyBehaviorResApiIgnoreRelation(resApiIdList);
    // 更新行为风险指定API配置与API关联关系
    log.debug("更新行为风险指定API配置与API关联关系");
    policyBehaviorApiApiRelationService.handlePolicyBehaviorApiApiRelation(resApiIdList);
    // 删除API审计日志数据聚合表数据
    log.info("删除API审计日志数据聚合表数据");
    logAuditAggService.deleteBatchAuditAggLogs(resApiIdList);
    // 删除API资源关联账号提取配置记录
    LambdaQueryWrapper<AccountPick> wrapper2 = new LambdaQueryWrapper<>();
    wrapper2.in(AccountPick::getApiId, resApiIdList);
    accountPickMapper.delete(wrapper2);
  }

  /**
   * 根据API资源清理行为风险关联的资产
   *
   * @param resApiIdList API资源ID集合
   *
   * @author zhen.li
   * @date 2024/10/12 15:40
  */
  private void deleteRiskBehaviorRelatedResource(List<String> resApiIdList, List<List<String>> resApiIdGroupList ) {
    log.info("根据API资源清理行为风险关联的资产,被清理的API资源ID数量: {}", resApiIdList.size());
    // 根据API资源清理行为风险关联的资产,主要逻辑: 如果某个行为风险关联的所有API都被清理了,则该行为风险也需要被清理
    // 先查询需要处理的行为风险集合
    Set<String> riskBehaviorIdSet = new HashSet<>();
    for (List<String> apiIdList : resApiIdGroupList) {
      Set<String> tempSet = riskBehaviorResApiRelationService.getRiskBehaviorIdListByApiIdList(apiIdList);
      riskBehaviorIdSet.addAll(tempSet);
    }
    log.info("与被清理API有关联的行为风险ID集合数量: {}", riskBehaviorIdSet.size());
    // 需要被清理的行为风险ID集合
    Set<String> needDeleteRiskBehaviorIdSet = new HashSet<>();
    for (String riskBehaviorId : riskBehaviorIdSet) {
      // 查询行为风险关联的API资源ID集合
      List<String> resApiIdListByRiskBehaviorId = riskBehaviorResApiRelationService.getApiIdListByRiskBehaviorId(riskBehaviorId);
      // 如果行为风险关联的API资源ID集合为空,则该行为风险需要被清理
      if (this.checkRiskBehaviorDeletedFlag(resApiIdList, resApiIdListByRiskBehaviorId)) {
        needDeleteRiskBehaviorIdSet.add(riskBehaviorId);
      }
    }
    // 删除行为风险
    log.info("删除行为风险");
    log.info("需要被清理的行为风险ID集合: {}", needDeleteRiskBehaviorIdSet);
    this.deleteRiskBehaviorRelated(needDeleteRiskBehaviorIdSet);
  }

  /**
   * 二次处理清理行为风险
   *
   * @author zhen.li
   * @date 2024/11/14 14:53
  */
  private void deleteRiskBehaviorSecondHandle() {
    // 对行为风险清理作二次处理，防止漏删，对与API资源没有关联关系的行为风险直接删除
    List<String> riskBehaviorIdListWithoutApi = this.riskBehaviorResApiRelationService.getBaseMapper()
        .findRiskBehaviorIdWithoutResApiRelation();
    log.info("二次处理，需要被清理的行为风险ID集合: {}", riskBehaviorIdListWithoutApi);
    this.deleteRiskBehaviorRelated(riskBehaviorIdListWithoutApi);
  }

  private boolean checkRiskBehaviorDeletedFlag(List<String> apiIdList, List<String> checkedRiskBehaviorIdList) {
    Set<String> apiIdSet = CollUtil.newHashSet(apiIdList);
    for (String apiId : checkedRiskBehaviorIdList) {
      if (!apiIdSet.contains(apiId)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 删除APP资源相关资产
   *
   * @param resAppIdList APP资源ID集合
   *
   * @author zhen.li
   * @date 2023/3/27 15:32
   */
  private void deleteResAppRelatedResource(List<String> resAppIdList) {
    // 5、当某应用被删除的时候，该应用关联的所有账号都需要被删除；如果该应用关联的文件只与该应用有关联关系，则该应用关联的文件也需要被删除
    for (String appId : resAppIdList) {
      // 应用关联的所有账号都需要被删除
      deleteResAppRelatedResAccount(appId);

      // 如果该应用关联的文件只与该应用有关联关系，则该应用关联的文件也需要被删除
      deleteResAppRelatedResFile(appId);
    }

    // 分批次处理应用资源关联数据
    for (List<String> appIdList : CollUtil.split(resAppIdList, singleHandleMaxSize)) {
      // 应用下的所有URL资产都需要被删除
      deleteResAppRelatedResUrl(appIdList);

      // 更新脆弱性风险例外规则与APP关联关系
      policyFragilityService.handlePolicyFragilityResAppIgnoreRelation(appIdList);
      // 更新行为风险例外规则与APP关联关系
      policyBehaviorService.handlePolicyBehaviorResAppIgnoreRelation(appIdList);
      // 更新行为风险指定API配置与APP关联关系
      log.debug("更新行为风险指定API配置与APP关联关系");
      policyBehaviorApiApiRelationService.handlePolicyBehaviorApiAppRelation(appIdList);
      // 更新应用与资产分组的关联关系
      assetGroupService.deleteAssetGroupResAppRelationByAppId(appIdList);
      // 删除APP资源数据
      resAppMapper.deleteByIds(appIdList);
      new LambdaUpdateChainWrapper<>(resAppIpPortRelationMapper)
          .in(ResAppIpPortRelation::getAppId,appIdList)
          .remove();
      // 处理与应用资源有关的查询视图配置
      searchConditionService.handleSearchConditionAfterAppDeleted(appIdList);
    }

    // 通知应用匹配逻辑清理匹配缓存，后续如果有应用再次入库则入库新的
    EventPublisher.publishEvent(new ResAppDeleteEvent(resAppIdList));
  }

  /**
   * 复核是否需要删除的应用
   *
   * @author zhen.li
   * @date 2023/5/30 11:05
  */
  private void execAppResourceDel() {
    long startMillis = System.currentTimeMillis();
    log.info("资产删除应用资源任务开始执行");
    List<String> resAppIdList = resAppMapper.findResAppIdList();
    // 需要被删除的应用ID
    List<String> deletedResAppIdList = new LinkedList<>();
    for (String appId : resAppIdList) {
      // 判断当前应用下的API及URL是否删除干净，若已删除干净，则将应用删除
      Long apiRelatedAppCount = new LambdaQueryChainWrapper<>(resApiMapper).eq(ResApi::getAppId, appId).count();
      if (apiRelatedAppCount == 0L) {
        deletedResAppIdList.add(appId);
      }
    }
    if (CollUtil.isEmpty(deletedResAppIdList)) {
      log.info("没有需要清理的应用资源");
    } else {
      this.deleteResAppRelatedResource(deletedResAppIdList);
    }
    log.info("资产删除应用资源任务结束执行，耗时：{} ms", System.currentTimeMillis() - startMillis);
  }

  /**
   * 删除应用资源关联的URL资产
   *
   * @param resAppIdList	应用资源ID
   *
   * @author zhen.li
   * @date 2024/9/9 16:37
  */
  private void deleteResAppRelatedResUrl(List<String> resAppIdList) {
    List<String> urlIdList = new LambdaQueryChainWrapper<>(resUrlMapper).in(ResUrl::getAppId, resAppIdList)
        .select(ResUrl::getUrlId).list().stream().map(ResUrl::getUrlId).toList();
    log.info("所有的应用下，删除URL数量：{}", urlIdList.size());
    new LambdaUpdateChainWrapper<>(resUrlMapper)
        .in(ResUrl::getAppId, resAppIdList)
        .remove();

    // 通知URL匹配逻辑清理匹配缓存，后续如果有URL再次入库则入库新的
    EventPublisher.publishEvent(new ResUrlDeleteEvent(urlIdList));
  }

  /**
   * 删除应用资源关联的账号
   *
   * @param appId 应用资源ID
   *
   * @author zhen.li
   * @date 2023/3/27 15:42
   */
  private void deleteResAppRelatedResAccount(String appId) {
    LambdaQueryChainWrapper<ResAccount> wrapper = new LambdaQueryChainWrapper<>(resAccountMapper).eq(
        ResAccount::getAppId, appId);
    List<String> deletedResAccountIds = wrapper.list().stream().map(ResAccount::getAccountId)
        .collect(Collectors.toList());
    log.debug("当前删除应用资源：{}，关联账号：{}", appId, JSONUtil.toJsonStr(deletedResAccountIds));
    if (CollUtil.isNotEmpty(deletedResAccountIds)) {
      // 删除行为风险策略配置例外规则中关联的账号
      policyBehaviorService.handlePolicyBehaviorResAccountIgnoreRelation(deletedResAccountIds);

      LambdaQueryWrapper<ResAccount> queryWrapper = new LambdaQueryWrapper<>();
      queryWrapper.eq(ResAccount::getAppId, appId);
      // 删除应用资源关联的账号
      resAccountMapper.delete(queryWrapper);

      EventPublisher.publishEvent(new ResAccountDeleteEvent(deletedResAccountIds));
    }
  }

  /**
   * 删除应用资源关联的文件 如果该应用关联的文件只与该应用有关联关系，则该应用关联的文件也需要被删除
   *
   * @param appId 应用资源ID
   *
   * @author zhen.li
   * @date 2023/3/27 15:43
   */
  private void deleteResAppRelatedResFile(String appId) {
    List<String> deletedResFileIds = new ArrayList<>();
    // 获取当前应用关联的所有的文件资源
    List<ResAppFileRelate> resAppFileRelates = new LambdaQueryChainWrapper<>(resAppFileRelateMapper).eq(
        ResAppFileRelate::getAppId, appId).list();
    log.debug("当前删除应用资源：{}，关联文件数量：{}", appId, resAppFileRelates.size());
    log.debug("当前删除应用资源：{}，关联文件：{}", appId, JSONUtil.toJsonStr(resAppFileRelates));
    for (ResAppFileRelate relate : resAppFileRelates) {
      // 获取当前文件与应用关联的数量
      Long count = new LambdaQueryChainWrapper<>(resAppFileRelateMapper).eq(
          ResAppFileRelate::getFileResId, relate.getFileResId()).count();
      // 如果当前文件与应用的关联数据为1，说明只与当前应用有关联关系，需要被删除
      if (count == 1) {
        deletedResFileIds.add(relate.getFileResId());
      }
    }
    log.debug("需要删除的文件数量：{}", deletedResFileIds.size());
    log.debug("需要删除的文件：{}", JSONUtil.toJsonStr(deletedResFileIds));
    // 删除应用资源关联的文件，以及删除应用和文件的关联关系
    if (CollUtil.isNotEmpty(deletedResFileIds)) {
      // 删除应用资源关联的文件
      resFileMapper.deleteByIds(deletedResFileIds);

      // 删除应用和文件的关联关系
      deletedResFileIds.forEach(resFileId -> {
        LambdaQueryWrapper<ResAppFileRelate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(
            ResAppFileRelate::getAppId, appId).eq(ResAppFileRelate::getFileResId, resFileId);
        resAppFileRelateMapper.delete(wrapper);
      });
    }
  }

  /**
   * 清理行为风险以及关联数据
   *
   * @param riskBehaviorIdList 行为风险ID集合
   *
   * @author zhen.li
   * @date 2024/9/29 17:23
   */
  private void deleteRiskBehaviorRelated(Collection<String> riskBehaviorIdList) {
    if (CollUtil.isNotEmpty(riskBehaviorIdList)) {
      riskBehaviorMapper.deleteByIds(riskBehaviorIdList);
      riskBehaviorResApiRelationService.handleRiskBehaviorResApiRelationByRiskBehavior(riskBehaviorIdList);
    }
  }

}
