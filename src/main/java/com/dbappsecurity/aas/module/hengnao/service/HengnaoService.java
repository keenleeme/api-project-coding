package com.dbappsecurity.aas.module.hengnao.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditMapper;
import com.dbappsecurity.aas.module.distributed.node.UserDistributedNodeService;
import com.dbappsecurity.aas.module.hengnao.entity.CockpitStatisticsInfoVO;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApi;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApiQuery;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationRiskFragility;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationRiskFragilityQuery;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationSensitiveApi;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationSensitiveApiQuery;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfigVO;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoHandleStatusEnum;
import com.dbappsecurity.aas.module.hengnao.entity.ReqRspResultData;
import com.dbappsecurity.aas.module.hengnao.mapper.CorrectDeviationApiMapper;
import com.dbappsecurity.aas.module.hengnao.mapper.CorrectDeviationRiskFragilityMapper;
import com.dbappsecurity.aas.module.hengnao.mapper.CorrectDeviationSensitiveApiMapper;
import com.dbappsecurity.aas.module.hengnao.mapper.HengnaoMapper;
import com.dbappsecurity.aas.module.hengnao.task.HengnaoJob;
import com.dbappsecurity.aas.module.license.License;
import com.dbappsecurity.aas.module.license.service.ILicenseGetService;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiBO;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleBO;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.mapper.PolicyFragilityMapper;
import com.dbappsecurity.aas.module.risk.fragility.service.RiskFragilityService;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * API对接恒脑服务层
 *
 * @author zhen.li
 * @ClassName HengnaoService.java
 * @createTime 2024/4/1 11:14:00
 */
@Slf4j
@Service
public class HengnaoService {

  private final SystemConfigService systemConfigService;

  private final ResApiService resApiService;

  private final RiskFragilityService riskFragilityService;

  private final LogAuditMapper logAuditMapper;

  private final CorrectDeviationApiMapper correctDeviationApiMapper;

  private final CorrectDeviationRiskFragilityMapper correctDeviationRiskFragilityMapper;

  private final CorrectDeviationSensitiveApiMapper correctDeviationSensitiveApiMapper;

  private final HengnaoMapper hengnaoMapper;

  private final PolicyFragilityMapper policyFragilityMapper;

  private final ILicenseGetService licenseGetService;

  private final UserDistributedNodeService userDistributedNodeService;

  private final List<HengnaoJob> hengnaoJobs = Collections.synchronizedList(new ArrayList<>());

  private static final String HENGNAO_CONFIG_CACHE = "hengnaoConfig";

  /**
   * 信号量,用于限制立即执行只能有一个线程同时执行,其他线程抛出异常提示
   */
  private final Semaphore semaphore = new Semaphore(1);

  /**
   * 手动熔断开关 true: 是 false: 否
   */
  private final AtomicBoolean manualCircuitBreak;

  public HengnaoService(SystemConfigService systemConfigService, @Lazy ResApiService resApiService,
      RiskFragilityService riskFragilityService, LogAuditMapper logAuditMapper,
      CorrectDeviationApiMapper correctDeviationApiMapper,
      CorrectDeviationRiskFragilityMapper correctDeviationRiskFragilityMapper,
      CorrectDeviationSensitiveApiMapper correctDeviationSensitiveApiMapper, HengnaoMapper hengnaoMapper,
      PolicyFragilityMapper policyFragilityMapper, ILicenseGetService licenseGetService,
      UserDistributedNodeService userDistributedNodeService) {
    this.systemConfigService = systemConfigService;
    this.resApiService = resApiService;
    this.riskFragilityService = riskFragilityService;
    this.logAuditMapper = logAuditMapper;
    this.correctDeviationApiMapper = correctDeviationApiMapper;
    this.correctDeviationRiskFragilityMapper = correctDeviationRiskFragilityMapper;
    this.correctDeviationSensitiveApiMapper = correctDeviationSensitiveApiMapper;
    this.hengnaoMapper = hengnaoMapper;
    this.policyFragilityMapper = policyFragilityMapper;
    this.licenseGetService = licenseGetService;
    this.userDistributedNodeService = userDistributedNodeService;
    this.manualCircuitBreak = new AtomicBoolean(false);
  }

  /**
   * 初始化API对接恒脑任务
   *
   * @author zhen.li
   * @date 2024/4/16 11:37
   */
  private void initHengnaoJobs() {
    if (hengnaoJobs.isEmpty()) {
      hengnaoJobs.add(SpringUtil.getBean("identifyApiHengnaoJob"));
      hengnaoJobs.add(SpringUtil.getBean("aggregateApiHengnaoJob"));
    }
  }

  /**
   * 获取恒脑系统配置信息
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig
   *
   * @author zhen.li
   * @date 2024/4/1 11:19
   */
  @Cacheable(cacheNames = HENGNAO_CONFIG_CACHE, key = "#root.method.returnType")
  public HengnaoDbConfig getHengnaoDbConfig() {
    return systemConfigService.getConfigBean(HengnaoDbConfig.class);
  }

  public HengnaoDbConfigVO getHengnaoDbConfigVO() {
    HengnaoDbConfig hengnaoDbConfig = this.getHengnaoDbConfig();
    // 如果当前恒脑开关为关，则判断恒脑是否可以开启恒脑对接以及找到不能开启的原因
    HengnaoDbConfigVO hengnaoDbConfigVO = this.getHengnaoEnableStatusByLicense();
    BeanUtils.copyProperties(hengnaoDbConfig, hengnaoDbConfigVO);
    return hengnaoDbConfigVO;
  }

  /**
   * 修改恒脑对接参数配置信息
   * <p>
   *   恒脑修改配置时，需要校验：
   *   1、如果开关设为开，则校验许可中的恒脑智能体授权数量，如果小于等于0，则报错：无AI对接许可或AI许可失效；
   *   2、如果智能体授权数量大于0，则校验分布式节点表中的总数（包括中心机和节点），如果超过智能体授权数量，则报错：许可中的AI授权限制数量小于分布式中的设备总数，无法开启对接
   * </p>
   *
   * @param config 恒脑对接参数配置实体类
   * @param manualFlag 是否手动操作
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig>
   *
   * @author stream.shen
   * @date 2024/4/11 15:45
   */
  @CacheEvict(cacheNames = HENGNAO_CONFIG_CACHE, allEntries = true)
  public HengnaoDbConfig updateHengnaoDbConfig(HengnaoDbConfig config, Boolean manualFlag) {
    // 仅判断人为操作
    if (manualFlag) {
      // 如果恒脑对接开关设置为开，则需要校验许可是否满足开启条件
      if (EnableStatusEnum.ENABLE.getValue().equals(config.getHengnaoEnable())) {
        // 检查恒脑许可是否可用
        this.checkHengnaoLicenseAvailable();
      } else {
        // 如果恒脑对接开关设置为禁用状态，则设置成手动熔断
        this.setManualCircuitBreak(true);
      }
    }
    return this.systemConfigService.updateByConfigBean(config);
  }

  /**
   * 检查恒脑许可是否可用
   *  <p>
   *    1、校验许可中的恒脑智能体授权数量，如果小于等于0，则报错：无AI对接许可或AI许可失效；
   *    2、如果智能体授权数量大于0，则校验分布式节点表中的总数（包括中心机和节点），如果超过智能体授权数量，则报错：许可中的AI授权限制数量小于分布式中的设备总数，无法开启对接
   *  </p>
   *
   * @author stream.shen
   * @date 2024/4/30 10:34
   */
  private void checkHengnaoLicenseAvailable() {
    // 1、校验许可中的恒脑智能体授权数量，如果小于等于0，则报错：无AI对接许可或AI许可失效；
    long licenseDasAiCount = this.getLicenseDasAiCount();
    if (licenseDasAiCount <= 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "无AI对接许可或AI许可失效");
    }
    // 2、如果智能体授权数量大于0，则校验分布式节点表中的总数（包括中心机和节点），如果超过智能体授权数量，则报错：许可中的AI授权限制数量小于分布式中的设备总数，无法开启对接
    long distributeNodeCount = this.getDistributeNodeCount();
    if (distributeNodeCount > licenseDasAiCount) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "许可中的AI授权限制数量小于分布式中的设备总数，无法开启对接");
    }
  }

  /**
   * 获取智能体授权数量
   *
   * @author zhen.li
   * @date 2025/8/18 19:38
  */
  public long getLicenseDasAiCount() {
    License license = licenseGetService.getIncludeDistributed();
    return license.getLicenseDasAiCount();
  }

  /**
   * 获取分布式节点总数
   */
  public long getDistributeNodeCount() {
    return this.userDistributedNodeService.count();
  }

  /**
   * 根据恒脑许可判断恒脑对接的开关状态
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfigVO
   * @author zhen.li
   * @date 2025/8/18 16:09
  */
  public HengnaoDbConfigVO getHengnaoEnableStatusByLicense() {
    HengnaoDbConfigVO hengnaoDbConfigVO = new HengnaoDbConfigVO();
    // 智能体授权数量
    long licenseDasAiCount = this.getLicenseDasAiCount();
    // 分布式节点总数
    long distributeNodeCount = this.getDistributeNodeCount();
    // 根据许可判断恒脑对接的开关状态, 是否可以开启恒脑对接状态, 智能体授权数量大于0，且分布式节点表中的总数（包括中心机和节点）小于等于智能体授权数量
    boolean hengnaoCanEnableStatus = licenseDasAiCount > 0 && distributeNodeCount <= licenseDasAiCount;
    hengnaoDbConfigVO.setHengnaoCanEnableStatus(hengnaoCanEnableStatus);
    // 如果不可以开启恒脑对接，则确定不能开启原因
    if (!hengnaoCanEnableStatus) {
      if (licenseDasAiCount <= 0) {
        hengnaoDbConfigVO.setHengnaoCannotEnableReason("无AI对接许可或AI许可失效");
      } else {
        hengnaoDbConfigVO.setHengnaoCannotEnableReason("许可中的AI授权限制数量小于分布式中的设备总数，无法开启对接");
      }
    }
    return hengnaoDbConfigVO;
  }

  /**
   * 定时任务每天凌晨0点及Java服务启动时，检查恒脑许可状态，判断是否需要重置恒脑对接开关状态
   *
   * @author zhen.li
   * @date 2025/8/18 16:42
  */
  @EventListener(value = ApplicationStartedEvent.class)
  @Scheduled(cron = "0 0 0 * * ?")
  public void resetHengnaoEnableStatusByLicense() {
    HengnaoDbConfigVO hengnaoDbConfigVO = this.getHengnaoDbConfigVO();
    // 判断是否可以开启恒脑对接状态，如果为否，则自动关闭恒脑开关
    if (!hengnaoDbConfigVO.getHengnaoCanEnableStatus()) {
      hengnaoDbConfigVO.setHengnaoEnable(EnableStatusEnum.DISABLE.getValue());
      this.updateHengnaoDbConfig(hengnaoDbConfigVO, false);
    }
  }

  public AtomicBoolean getManualCircuitBreak() {
    return manualCircuitBreak;
  }

  public void setManualCircuitBreak(Boolean manualFlag) {
    manualCircuitBreak.set(manualFlag);
  }

  /**
   * 删除恒脑对接参数配置信息
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig
   *
   * @author stream.shen
   * @date 2024/4/30 10:34
   */
  public HengnaoDbConfig deleteHengnaoDbConfig() {
    HengnaoDbConfig config = new HengnaoDbConfig();
    config.setHengnaoEnable(EnableStatusEnum.DISABLE.getValue());
    config.setAppKey(StringPool.EMPTY);
    config.setAppSecret(StringPool.EMPTY);
    config.setServerUrl(StringPool.EMPTY);
    config.setApiJudgeId(StringPool.EMPTY);
    config.setApiAggregateId(StringPool.EMPTY);
    config.setApiMarkId(StringPool.EMPTY);
    config.setRiskFragilityJudgeId(StringPool.EMPTY);
    config.setRiskBehaviorJudgeId(StringPool.EMPTY);
    config.setAiAutoCorrectEnable(EnableStatusEnum.DISABLE.getValue());
    config.setAnHengRobotEnable(EnableStatusEnum.DISABLE.getValue());
    this.systemConfigService.updateByConfigBean(config);
    return this.systemConfigService.getConfigBean(HengnaoDbConfig.class);
  }

  /**
   * 获取驾驶舱统计信息
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.CockpitStatisticsInfoVO
   *
   * @author zhen.li
   * @date 2024/4/1 14:33
   */
  public CockpitStatisticsInfoVO getCockpitStatisticsInfo() {
    // 获取当前时间戳
    CockpitStatisticsInfoVO cockpitStatisticsInfo = new CockpitStatisticsInfoVO();

    // 1、统计API数量、敏感API数量、脆弱性风险数量
    BeanUtil.copyProperties(hengnaoMapper.generateCockpitStatisticsInfo(), cockpitStatisticsInfo);

    // 2、获取已守护时间
    long currentTimeMillis = System.currentTimeMillis();
    HengnaoDbConfig hengnaoDbConfig = getHengnaoDbConfig();
    // 设备上线的时间戳
    Long installTimeMills = hengnaoDbConfig.getInstallTime();
    // 已守护时间 =  当前时间 - 设备上线时间
    long guardedTimeLong = currentTimeMillis - installTimeMills;
    // 转换为时间字符串
    cockpitStatisticsInfo.setGuardedTime(Long.toString(guardedTimeLong));

    // 3、统计审计日志数量
    Long auditLogNum = new LambdaQueryChainWrapper<>(this.logAuditMapper).count();
    cockpitStatisticsInfo.setAuditLogNum(auditLogNum);

    return cockpitStatisticsInfo;
  }

  /**
   * 修改API纠偏表
   *
   * @param correctDeviationApi 修改API纠偏表实体对象
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApi
   *
   * @author stream.shen
   * @date 2024/04/08 20:04:00
   */
  @Transactional(rollbackFor = Exception.class)
  public CorrectDeviationApi updateCorrectDeviationApi(CorrectDeviationApi correctDeviationApi) {
    CorrectDeviationApi api = this.correctDeviationApiMapper.selectById(correctDeviationApi.getCorrectDeviationApiId());
    if (ObjectUtil.isNull(api)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前API纠偏数据不存在");
    }
    if (HengnaoHandleStatusEnum.HANDLED.equals(correctDeviationApi.getHandleStatus())) {
      ResApiBO resApiBO = new ResApiBO();
      resApiBO.setApiId(api.getApiId());
      this.resApiService.updateResApiResourceType(resApiBO);
    }
    boolean updateFlag = new LambdaUpdateChainWrapper<>(this.correctDeviationApiMapper)
        .set(CorrectDeviationApi::getHandleStatus, correctDeviationApi.getHandleStatus())
        .eq(CorrectDeviationApi::getCorrectDeviationApiId, correctDeviationApi.getCorrectDeviationApiId())
        .update();
    if (updateFlag) {
      api.setHandleStatus(correctDeviationApi.getHandleStatus());
    }
    return api;
  }

  /**
   * 查询API纠偏表列表
   *
   * @param correctDeviationApi API纠偏表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApiVO>
   *
   * @author stream.shen
   * @date 2024/04/08 20:04:00
   */
  public Pages<CorrectDeviationApi> getCorrectDeviationApiPages(CorrectDeviationApiQuery correctDeviationApi) {
    return Pages.fromMpPage(
        this.correctDeviationApiMapper.findCorrectDeviationApiPages(correctDeviationApi.getPages().toMpPage(),
            correctDeviationApi));
  }

  /**
   * 修改风险行为纠偏表
   *
   * @param correct 修改风险行为纠偏表实体对象
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationRiskFragility
   *
   * @author stream.shen
   * @date 2024/04/09 10:01:00
   */
  @Transactional(rollbackFor = Exception.class)
  public CorrectDeviationRiskFragility updateCorrectDeviationRiskFragility(
      CorrectDeviationRiskFragility correct) {
    CorrectDeviationRiskFragility deviationRiskFragility = this.correctDeviationRiskFragilityMapper
        .selectById(correct.getCorrectDeviationRiskFragilityId());
    if (ObjectUtil.isNull(deviationRiskFragility)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前风险行为纠偏数据不存在");
    }
    RiskFragility riskFragility = this.riskFragilityService.getById(deviationRiskFragility.getRiskFragilityId());
    if (ObjectUtil.isNotNull(riskFragility)) {
      String handleComment;
      RiskFragilityHandleStatusEnum handleStatus;
      if (HengnaoHandleStatusEnum.HANDLED.equals(correct.getHandleStatus())) {
        //用户将当前纠偏风险判定为非风险
        handleStatus = RiskFragilityHandleStatusEnum.EXCLUDED;
        handleComment = "恒脑判断该风险为误报，已自动处理，原因：" + deviationRiskFragility.getResult();
      } else {
        //用户将当前纠偏风险判定为风险
        handleStatus = RiskFragilityHandleStatusEnum.CONFIRMED;
        handleComment = "恒脑判断该风险存在，原因：" + deviationRiskFragility.getResult();
      }
      RiskFragilityHandleBO handleBO = new RiskFragilityHandleBO()
          .setIsNoMoreAlarm(YesNoEnum.NO.getValue())
          .setRiskFragilityId(riskFragility.getRiskFragilityId())
          .setHandleUserId(correct.getHandleUserId())
          .setRiskFragilityCurrHandleStatus(handleStatus)
          .setRiskFragilityCurrHandleComment(handleComment);
      this.riskFragilityService.batchHandleRiskFragility(handleBO);
    }
    boolean updateFlag = new LambdaUpdateChainWrapper<>(this.correctDeviationRiskFragilityMapper)
        .set(CorrectDeviationRiskFragility::getHandleStatus, correct.getHandleStatus())
        .eq(CorrectDeviationRiskFragility::getCorrectDeviationRiskFragilityId,
            correct.getCorrectDeviationRiskFragilityId())
        .update();
    if (updateFlag) {
      deviationRiskFragility.setHandleStatus(correct.getHandleStatus());
    }
    return deviationRiskFragility;
  }

  /**
   * 查询风险行为纠偏表列表
   *
   * @param correctDeviationRiskFragility 风险行为纠偏表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationRiskFragility>
   *
   * @author stream.shen
   * @date 2024/04/09 10:01:00
   */
  public Pages<CorrectDeviationRiskFragility> getCorrectDeviationRiskFragilityPages(
      CorrectDeviationRiskFragilityQuery correctDeviationRiskFragility) {
    return Pages.fromMpPage(this.correctDeviationRiskFragilityMapper.findCorrectDeviationRiskFragilityPage(
        correctDeviationRiskFragility.getPages()
            .toMpPage(), correctDeviationRiskFragility));
  }

  /**
   * 修改敏感API纠偏表
   *
   * @param correct 修改敏感API纠偏表实体对象
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationSensitiveApi
   *
   * @author stream.shen
   * @date 2024/04/09 16:01:00
   */
  @Transactional(rollbackFor = Exception.class)
  public CorrectDeviationSensitiveApi updateCorrectDeviationSensitiveApi(CorrectDeviationSensitiveApi correct) {
    CorrectDeviationSensitiveApi sensitiveApi = this.correctDeviationSensitiveApiMapper.selectById(
        correct.getCorrectDeviationSensitiveApiId());
    if (ObjectUtil.isNull(sensitiveApi)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前敏感API纠偏数据不存在");
    }
    ResApi resApi = this.resApiService.getById(sensitiveApi.getApiId());
    if (ObjectUtil.isNotNull(resApi) && HengnaoHandleStatusEnum.HANDLED.equals(correct.getHandleStatus())) {
      Set<String> rspDataTagNameSet = CollectionUtil.newHashSet(
          CharSequenceUtil.split(resApi.getRspDataTagName(), StringPool.COMMA, 0, true, true));
      rspDataTagNameSet.addAll(
          CharSequenceUtil.split(sensitiveApi.getSensitiveInfoTags(), StringPool.COMMA, 0, true, true));
      resApi.setRspDataTagName(CollectionUtil.join(rspDataTagNameSet, StringPool.COMMA));
      this.resApiService.updateById(resApi);
    }
    boolean updateFlag = new LambdaUpdateChainWrapper<>(this.correctDeviationSensitiveApiMapper)
        .set(CorrectDeviationSensitiveApi::getHandleStatus, correct.getHandleStatus())
        .eq(CorrectDeviationSensitiveApi::getCorrectDeviationSensitiveApiId,
            correct.getCorrectDeviationSensitiveApiId())
        .update();
    if (updateFlag) {
      sensitiveApi.setHandleStatus(correct.getHandleStatus());
    }
    return sensitiveApi;
  }

  /**
   * 查询敏感API纠偏表列表
   *
   * @param correctDeviationSensitiveApi 敏感API纠偏表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationSensitiveApiVO>
   *
   * @author stream.shen
   * @date 2024/04/09 16:01:00
   */
  public Pages<CorrectDeviationSensitiveApi> getCorrectDeviationSensitiveApiPages(
      CorrectDeviationSensitiveApiQuery correctDeviationSensitiveApi) {
    return Pages.fromMpPage(this.correctDeviationSensitiveApiMapper
        .findCorrectDeviationSensitiveApiPage(correctDeviationSensitiveApi.getPages().toMpPage()));
  }

  /**
   * 执行API对接恒脑任务
   *
   * @author zhen.li
   * @date 2024/4/11 19:43
   */
  public void execHengnaoJobs() {
    // 获取当前时间戳,用于更新上次执行时间
    long currentTimeMillis = System.currentTimeMillis();
    // 初始化API对接恒脑任务
    initHengnaoJobs();
    // 获取API对接恒脑系统配置信息
    HengnaoDbConfig hengnaoDbConfig = getHengnaoDbConfig();
    try {
      // 判断是否需要执行恒脑任务
      String hengnaoEnable = hengnaoDbConfig.getHengnaoEnable();
      if (StatusEnum.DISABLE.getValue().equals(hengnaoEnable)) {
        log.warn("API对接恒脑任务未启用，跳过执行");
        return;
      }
      // 对接恒脑服务地址
      String serverUrl = hengnaoDbConfig.getServerUrl();
      if (CharSequenceUtil.isBlank(serverUrl)) {
        log.warn("恒脑服务地址未配置，跳过执行");
        return;
      }
      // 对接恒脑应用标识和应用密钥
      String appKey = hengnaoDbConfig.getAppKey();
      String appSecret = hengnaoDbConfig.getAppSecret();
      if (CharSequenceUtil.hasBlank(appKey, appSecret)) {
        log.warn("恒脑应用标识和应用密钥未配置，跳过执行");
        return;
      }

      log.info("API对接恒脑任务执行开始");
      // 执行API对接恒脑任务
      hengnaoJobs.forEach(Runnable::run);
    } finally {
      hengnaoDbConfig.setLastExecuteTime(String.valueOf(currentTimeMillis));
      updateHengnaoDbConfig(hengnaoDbConfig, false);
      hengnaoJobs.clear();
      semaphore.release();
      log.info("API对接恒脑任务执行结束");
    }
  }

  /**
   * 立即执行API对接恒脑任务
   *
   * @author zhen.li
   * @date 2024/4/22 15:37
   */
  public void autoExecHengnaoJob(String hengnaoJobName) {
    // 立即执行API对接恒脑任务
    if (semaphore.tryAcquire()) {
      if (StrUtil.isNotBlank(hengnaoJobName)) {
        hengnaoJobs.add(SpringUtil.getBean(hengnaoJobName));
      }
      // 手动立即执行
      execHengnaoJobs();
    } else {
      log.warn("API对接恒脑任务正在执行中，跳过执行");
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "API对接恒脑任务正在执行中，请稍后再试");
    }
  }

  public ResApi getResApi(String apiId) {
    return this.resApiService.getBaseMapper().selectById(apiId);
  }

  public List<ReqRspResultData> getLatestAuditLogByApi(String apiId, String auditId, Boolean withDataTag) {
    return this.hengnaoMapper.findLatestAuditLogByApi(apiId, auditId, withDataTag);
  }

  /**
   * 判断脆弱性风险是否已执行过恒脑接口研判
   *
   * @param riskFragilityId 脆弱性风险ID
   *
   * @author zhen.li
   * @date 2024/7/2 15:22
   */
  public boolean checkRiskFragilityJudged(String riskFragilityId) {
    List<CorrectDeviationRiskFragility> list = new LambdaQueryChainWrapper<>(this.correctDeviationRiskFragilityMapper)
        .eq(CorrectDeviationRiskFragility::getRiskFragilityId, riskFragilityId).list();
    return CollUtil.isNotEmpty(list);
  }

  /**
   * 判断脆弱性风险策略是否为自定义策略
   * 返回结果有3个状态 0 脆弱性风险策略不存在 1 自定义策略 2 非自定义策略
   *
   * @param policyFragilityId	脆弱性风险策略ID
   *
   * @author zhen.li
   * @date 2025/5/15 16:10
  */
  public Integer checkCustomPolicyFragility(String policyFragilityId) {
    PolicyFragility policyFragility = new LambdaQueryChainWrapper<>(this.policyFragilityMapper)
        .eq(PolicyFragility::getPolicyFragilityId, policyFragilityId).one();
    if (policyFragility == null) {
      return 0;
    }
    return SourceEnum.USER.getValue().equals(policyFragility.getPolicyFragilitySource()) ? 1 : 2;
  }

}
