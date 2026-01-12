package com.dbappsecurity.aas.module.dispatch.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.module.api.type.mark.service.ApiTypeMarkGraphHandler;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.datatag.entity.DataTag;
import com.dbappsecurity.aas.module.datatag.mapper.DataTagMapper;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIp;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.dispatch.entity.AllAccountPickConfigsVO;
import com.dbappsecurity.aas.module.dispatch.entity.AllAccountPickVO;
import com.dbappsecurity.aas.module.dispatch.entity.AllApiDivisionPolicyVO;
import com.dbappsecurity.aas.module.dispatch.entity.AllApiTypeMarkRuleVO;
import com.dbappsecurity.aas.module.dispatch.entity.AllPolicyVO;
import com.dbappsecurity.aas.module.dispatch.entity.AllSslCertPolicyVO;
import com.dbappsecurity.aas.module.dispatch.entity.AllUrlDivisionPolicyVO;
import com.dbappsecurity.aas.module.dispatch.entity.AppNameFindConfigVO;
import com.dbappsecurity.aas.module.dispatch.entity.LlmAuditVO;
import com.dbappsecurity.aas.module.dispatch.entity.DataTagFilterRuleVO;
import com.dbappsecurity.aas.module.dispatch.entity.DataTagSecValueCheckRuleVO;
import com.dbappsecurity.aas.module.dispatch.entity.LlmAuditVO.AppLlmConfig;
import com.dbappsecurity.aas.module.dispatch.entity.PolicyBehaviorVO;
import com.dbappsecurity.aas.module.dispatch.entity.PolicyFragilityVO;
import com.dbappsecurity.aas.module.dispatch.entity.PolicyIdsVO;
import com.dbappsecurity.aas.module.dispatch.entity.ResApiVO;
import com.dbappsecurity.aas.module.dispatch.entity.ResUrlVO;
import com.dbappsecurity.aas.module.dispatch.mapper.DispatchMapper;
import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler.Result;
import com.dbappsecurity.aas.module.license.License;
import com.dbappsecurity.aas.module.license.service.ILicenseGetService;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivision;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivision;
import com.dbappsecurity.aas.module.policy.apiDivision.mapper.PolicyApiDivisionMapper;
import com.dbappsecurity.aas.module.policy.apiDivision.mapper.PolicyArtificialDivisionMapper;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorApiConfig.PolicyBehaviorApiDimensionClassEnum;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorApiApiRelationMapper;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorApiAppRelationMapper;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorMapper;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyResAccountIgnoreRelationMapper;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyResAppIgnoreRelationMapper;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatConfig;
import com.dbappsecurity.aas.module.res.app.definition.ResAppDefinitionConfig;
import com.dbappsecurity.aas.module.resources.entity.AccountPickConfig;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.entity.enums.AccountPickStatusEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResAccountMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResUrlMapper;
import com.dbappsecurity.aas.module.resources.service.AccountPickService;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIdsRule;
import com.dbappsecurity.aas.module.risk.fragility.mapper.PolicyFragilityMapper;
import com.dbappsecurity.aas.module.risk.fragility.mapper.PolicyResApiIgnoreRelationMapper;
import com.dbappsecurity.aas.module.risk.fragility.service.PolicyIdsRuleService;
import com.dbappsecurity.aas.module.system.config.entity.SystemConfig;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRule;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleForResourceBO;
import com.dbappsecurity.aas.module.system.filterRule.mapper.FilterRuleMapper;
import com.dbappsecurity.aas.module.system.filterRule.service.FilterRuleService;
import com.google.common.collect.Iterables;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author stream.shen
 * @ClassName DispatchService.java
 * @createTime 2022/4/24 10:22:00
 */
@Slf4j
@Service
public class DispatchService {

  private static final String SECURITY_DOMAIN_STR = "安全域";

  @Getter
  private final DispatchMapper dispatchMapper;
  private final DictIpService dictIpService;
  private final FilterRuleMapper filterRuleMapper;
  private final AccountPickService accountPickService;
  private final PolicyApiDivisionMapper policyApiDivisionMapper;
  private final PolicyFragilityMapper policyFragilityMapper;
  private final PolicyBehaviorMapper policyBehaviorMapper;
  private final ResApiMapper resApiMapper;
  private final ResAccountMapper resAccountMapper;
  private final DataTagMapper dataTagMapper;
  private final PolicyBehaviorApiApiRelationMapper policyBehaviorApiApiRelationMapper;
  private final PolicyBehaviorApiAppRelationMapper policyBehaviorApiAppRelationMapper;
  private final PolicyResApiIgnoreRelationMapper policyResApiIgnoreRelationMapper;
  private final PolicyResAccountIgnoreRelationMapper policyResAccountIgnoreRelationMapper;
  private final PolicyResAppIgnoreRelationMapper policyResAppIgnoreRelationMapper;
  private final SystemConfigService systemConfigService;
  private final FilterRuleService filterRuleService;
  private final PolicyIdsRuleService policyIdsRuleService;
  private final PolicyArtificialDivisionMapper policyArtificialDivisionMapper;
  private final ResUrlMapper resUrlMapper;
  private final ResAppMapper resAppMapper;

  private final ApiTypeMarkGraphHandler apiTypeMarkGraphHandler;
  private final ILicenseGetService licenseGetService;

  public DispatchService(DispatchMapper dispatchMapper, DictIpService dictIpService, FilterRuleMapper filterRuleMapper,
                         AccountPickService accountPickService, PolicyApiDivisionMapper policyApiDivisionMapper,
                         PolicyFragilityMapper policyFragilityMapper, PolicyBehaviorMapper policyBehaviorMapper,
                         ResApiMapper resApiMapper, ResAccountMapper resAccountMapper, DataTagMapper dataTagMapper,
                         PolicyBehaviorApiApiRelationMapper policyBehaviorApiApiRelationMapper,
                         PolicyBehaviorApiAppRelationMapper policyBehaviorApiAppRelationMapper,
                         PolicyResApiIgnoreRelationMapper policyResApiIgnoreRelationMapper,
                         PolicyResAccountIgnoreRelationMapper policyResAccountIgnoreRelationMapper,
                         PolicyResAppIgnoreRelationMapper policyResAppIgnoreRelationMapper,
                         SystemConfigService systemConfigService, FilterRuleService filterRuleService,
                         PolicyIdsRuleService policyIdsRuleService, PolicyArtificialDivisionMapper policyArtificialDivisionMapper,
                         ResUrlMapper resUrlMapper, ResAppMapper resAppMapper, ApiTypeMarkGraphHandler apiTypeMarkGraphHandler,
                         ILicenseGetService licenseGetService) {
    this.dispatchMapper = dispatchMapper;
    this.dictIpService = dictIpService;
    this.filterRuleMapper = filterRuleMapper;
    this.accountPickService = accountPickService;
    this.policyApiDivisionMapper = policyApiDivisionMapper;
    this.policyFragilityMapper = policyFragilityMapper;
    this.policyBehaviorMapper = policyBehaviorMapper;
    this.resApiMapper = resApiMapper;
    this.resAccountMapper = resAccountMapper;
    this.dataTagMapper = dataTagMapper;
    this.policyBehaviorApiApiRelationMapper = policyBehaviorApiApiRelationMapper;
    this.policyBehaviorApiAppRelationMapper = policyBehaviorApiAppRelationMapper;
    this.policyResApiIgnoreRelationMapper = policyResApiIgnoreRelationMapper;
    this.policyResAccountIgnoreRelationMapper = policyResAccountIgnoreRelationMapper;
    this.policyResAppIgnoreRelationMapper = policyResAppIgnoreRelationMapper;
    this.systemConfigService = systemConfigService;
    this.filterRuleService = filterRuleService;
    this.policyIdsRuleService = policyIdsRuleService;
    this.policyArtificialDivisionMapper = policyArtificialDivisionMapper;
    this.resUrlMapper = resUrlMapper;
    this.resAppMapper = resAppMapper;
    this.apiTypeMarkGraphHandler = apiTypeMarkGraphHandler;
    this.licenseGetService = licenseGetService;
  }

  private static <T> Iterator<T> idListConvertIterator(Set<String> idSet,
      Function<List<String>, ? extends Stream<T>> mapper) {
    return idListConvertIterator(idSet, mapper, Function.identity());
  }

  private static <T> Iterator<T> idListConvertIterator(Set<String> idSet,
      Function<List<String>, ? extends Stream<T>> mapper, Function<T, T> consumer) {
    if (CollectionUtil.isNotEmpty(idSet)) {
      Iterable<List<String>> idPartitions = Iterables.partition(idSet, 1000);
      return StreamSupport.stream(idPartitions.spliterator(), false).flatMap(mapper).map(consumer).iterator();
    } else {
      return Collections.emptyIterator();
    }
  }

  /**
   * 获取所有策略配置
   *
   * @return com.dbappsecurity.aas.module.dispatch.entity.AllPolicyVO
   *
   * @author stream.shen
   * @date 2022/12/30 17:09
   */
  public AllPolicyVO listAllPoliciesAndRules() {
    AllPolicyVO allPolicyVO = new AllPolicyVO();

    //脆弱性策略
    Set<String> policyFragilityIdSet = new LambdaQueryChainWrapper<>(policyFragilityMapper).select(
            PolicyFragility::getPolicyFragilityId).eq(PolicyFragility::getPolicyFragilityStatus, StatusEnum.ENABLE)
        .ne(PolicyFragility::getPolicyFragilityCheckRule,"{}")
        .isNull(PolicyFragility::getIdsTagId)
        .list()
        .stream().map(PolicyFragility::getPolicyFragilityId).collect(Collectors.toSet());
    allPolicyVO.setPolicyFragilityList(
        idListConvertIterator(policyFragilityIdSet, el1 -> dispatchMapper.findPolicyFragilities(el1).stream(),
            this::policyFragilityHandler));

    //脆弱性策略-ids
    Set<String> policyFragilityIdsIdSet = new LambdaQueryChainWrapper<>(policyFragilityMapper).select(
            PolicyFragility::getPolicyFragilityId).eq(PolicyFragility::getPolicyFragilityStatus, StatusEnum.ENABLE)
        .isNotNull(PolicyFragility::getIdsTagId)
        .list()
        .stream().map(PolicyFragility::getPolicyFragilityId).collect(Collectors.toSet());
    allPolicyVO.setPolicyIdsList(
        idListConvertIterator(policyFragilityIdsIdSet, el1 -> dispatchMapper.findPolicyIds(el1).stream(),
            this::policyIdsHandler));

    //行为策略
    Set<String> policyBehaviorIdSet = new LambdaQueryChainWrapper<>(policyBehaviorMapper).select(
            PolicyBehavior::getPolicyBehaviorId).eq(PolicyBehavior::getPolicyBehaviorStatus, StatusEnum.ENABLE)
        .ne(PolicyBehavior::getPolicyBehaviorCheckRule,"{}")
        .list()
        .stream().map(PolicyBehavior::getPolicyBehaviorId).collect(Collectors.toSet());
    allPolicyVO.setPolicyBehaviorList(
        idListConvertIterator(policyBehaviorIdSet, el1 -> dispatchMapper.findPolicyBehaviors(el1).stream(),
            this::policyBehaviorHandler));

    //IP组
    //TODO：行为风险策略主体信息涉及到的IP组，可以直接下发全部IP组，IP组的量不大
    Set<String> ipIdSet = new LambdaQueryChainWrapper<>(dictIpService.getBaseMapper()).eq(DictIp::getIpDictStatus, StatusEnum.ENABLE).select(DictIp::getIpDictId).list().stream()
        .map(DictIp::getIpDictId).collect(Collectors.toSet());
    allPolicyVO.setIpDictList(idListConvertIterator(ipIdSet, el -> dispatchMapper.findIpDicts(el).stream()));

    // 人工划分策略集合
    List<PolicyArtificialDivision> policyArtificialDivisionList = new LambdaQueryChainWrapper<>(this.policyArtificialDivisionMapper).list();
    allPolicyVO.setPolicyArtificialDivisionList(policyArtificialDivisionList);

    // URL资源集合
    List<String> urlIdList = policyArtificialDivisionList.stream()
        .filter(el -> ApiClassEnum.URL.getValue().equals(el.getResourceType()))
        .map(PolicyArtificialDivision::getResourceId).toList();
    allPolicyVO.setResUrlList(
        idListConvertIterator(CollUtil.newHashSet(urlIdList), el -> dispatchMapper.findResUrls(el).stream(), this::resUrlHandler));

    //api资源集合
    //已经启用的脆弱性风险策略和行为风险策略例外规则涉及到的api资源集合
    List<String> policyIgnoreEnableApiIdList = this.policyResApiIgnoreRelationMapper.findEnablePolicyIgnoreRuleApiIdList();
    //已经启用的行为风险策略例指定API涉及到的api资源集合
    List<String> policyBehaviorEnableSpecifyApiApiIdList = this.policyBehaviorApiApiRelationMapper.getPolicyEnableApiIdList();
    //人工划分策略内配置的api资源集合
    List<String> apiIdList = policyArtificialDivisionList.stream()
        .filter(el -> ApiClassEnum.API.getValue().equals(el.getResourceType()))
        .map(PolicyArtificialDivision::getResourceId).toList();
    //所有需要下发的所有api资源集合
    Set<String> apiIdDistinctUnionList = CollectionUtil.unionDistinct(policyIgnoreEnableApiIdList, policyBehaviorEnableSpecifyApiApiIdList, apiIdList);
    allPolicyVO.setResApiList(
          idListConvertIterator(apiIdDistinctUnionList, el -> dispatchMapper.findResApis(el).stream(), this::resApiHandler));

    //账号资源集合
    //已经启用的脆弱性风险策略和行为风险策略例外规则涉及到的account资源集合
    List<String> policyIgnoreEnableAccountIdList = this.policyResAccountIgnoreRelationMapper.findEnablePolicyIgnoreRuleAccountIdList();
    //TODO：行为风险主体信息涉及到的账号资源，暂时不做，主体信息账号选项目前只有全部账号
    Set<String> accountIdDistinctUnionList = CollectionUtil.unionDistinct(policyIgnoreEnableAccountIdList,new ArrayList<>());
    allPolicyVO.setResAccountList(
        idListConvertIterator(accountIdDistinctUnionList, el -> dispatchMapper.findResAccounts(el).stream()));

    //app资源
    //TODO:账号资源涉及到的app资源，
    //已经启用的行为风险策略例外规则涉及到的app资源集合
    List<String> policyIgnoreEnableAppIdList = this.policyResAppIgnoreRelationMapper.findEnablePolicyIgnoreRuleAppIdList();
    //行为风险指定API关联的app
    List<String> policyBehaviorEnableSpecifyApiAppIdList = this.policyBehaviorApiAppRelationMapper.getPolicyEnableAppIdList();
    //apiIdDistinctUnionList 涉及到的所有app资源集合
    List<String> apiIdDistinctUnionListAppIdList = new ArrayList<>();
    if(CollectionUtil.isNotEmpty(apiIdDistinctUnionList)){
     apiIdDistinctUnionListAppIdList = new LambdaQueryChainWrapper<>(this.resApiMapper).in(ResApi::getApiId,apiIdDistinctUnionList).list().stream().map(ResApi::getAppId).distinct().collect(
         Collectors.toList());
    }
    Set<String> urlIdDistinctUnionListAppIdSet = new HashSet<>();
    //urlIdList 涉及到的所有app资源集合
    if (CollUtil.isNotEmpty(urlIdList)) {
      // 分批次处理，避免SQL语句参数过多
      List<List<String>> urlIdSplitList = CollUtil.split(urlIdList, 5000);
      urlIdSplitList.forEach(el -> {
        List<String> appIdList = new LambdaQueryChainWrapper<>(this.resUrlMapper).in(ResUrl::getUrlId, el).list().stream()
            .map(ResUrl::getAppId).distinct().toList();
        urlIdDistinctUnionListAppIdSet.addAll(appIdList);
      });
    }
    //accountIdDistinctUnionList关联的app资源集合
    List<String> accountIdDistinctUnionListAppIdList = new ArrayList<>();
    if(CollectionUtil.isNotEmpty(accountIdDistinctUnionList)){
      accountIdDistinctUnionListAppIdList  = new LambdaQueryChainWrapper<>(resAccountMapper)
          .select(ResAccount::getAppId)
          .in(ResAccount::getAccountId,accountIdDistinctUnionList).list()
          .stream().map(ResAccount::getAppId).distinct().collect(Collectors.toList());
    }
    Set<String> appIdDistinctUnionList = CollUtil.unionDistinct(accountIdDistinctUnionListAppIdList,policyIgnoreEnableAppIdList,
        policyBehaviorEnableSpecifyApiAppIdList, apiIdDistinctUnionListAppIdList, urlIdDistinctUnionListAppIdSet);
    allPolicyVO.setResAppList(idListConvertIterator(appIdDistinctUnionList, el -> dispatchMapper.findResApps(el).stream()));

    // 行为风险策略指定状态应用下的app资源
    List<String> resAppIdListByAppStatus = this.dispatchMapper.findResAppIdListByAppStatus();
    allPolicyVO.setAppointAppStatusResAppList(idListConvertIterator(CollUtil.newHashSet(resAppIdListByAppStatus), el -> dispatchMapper.findResApps(el).stream()));

    //数据标签配置集合
    Set<String> dataTagIdSet = new LambdaQueryChainWrapper<>(dataTagMapper).select(DataTag::getDataTagId)
        .eq(DataTag::getDataTagStatus, StatusEnum.ENABLE).list().stream().map(DataTag::getDataTagId)
        .collect(Collectors.toSet());
    allPolicyVO.setDataTagList(idListConvertIterator(dataTagIdSet, el -> dispatchMapper.findDataTags(el).stream()));
    allPolicyVO.setDataTagSecValueCheckList(idListConvertIterator(dataTagIdSet,el->new LambdaQueryChainWrapper<>(this.dataTagMapper)
        .select(DataTag::getDataTagId,DataTag::getDataTagSecValueCheckRule).in(DataTag::getDataTagId,el).ne(DataTag::getDataTagSecValueCheckRule,"{}").list().stream().map(DataTagSecValueCheckRuleVO::new),this::dataTagSecCheckHandler));
    allPolicyVO.setDataTagValueFilterRuleList(idListConvertIterator(dataTagIdSet,el->new LambdaQueryChainWrapper<>(this.dataTagMapper)
        .select(DataTag::getDataTagId,DataTag::getDataTagFilterRule).in(DataTag::getDataTagId,el).ne(DataTag::getDataTagFilterRule,"[]").list().stream().map(DataTagFilterRuleVO::new)));

    return allPolicyVO;
  }

  /**
   * 获取全部启用的过滤规则
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dispatch.entity.AllFilterRulesVO>
   *
   * @author zhen.li
   * @date 2022/9/3 9:31
   */
  public HashMap<String, Object> listAllFilterRules() {
    List<FilterRule> filterRuleList = new LambdaQueryChainWrapper<>(filterRuleMapper).eq(
        FilterRule::getFilterRuleStatus, AccountPickStatusEnum.ENABLE.intValueOf()).list();
    HashMap<String, Object> map = new HashMap<>();
    List<FilterRuleForResourceBO> allFilterRulesVOS = filterRuleList.stream().map(v -> {
      FilterRuleForResourceBO bo = new FilterRuleForResourceBO();
      BeanUtil.copyProperties(v, bo);
      bo.setFilterRuleClass(v.getFilterRuleClass().getValue());
      // 兼容R5版本历史数据，当自定义过滤规则中的协议为空时，默认设置HTTP协议
      if (StrUtil.isBlank(bo.getProtoApp())) {
        bo.setProtoApp("http");
      }
      return bo;
    }).collect(Collectors.toCollection(ArrayList::new));
    filterRuleService.handleFilterRuleConfig(allFilterRulesVOS);
    map.put("filterRuleList", allFilterRulesVOS);
    return map;
  }

  /**
   * 查询所有账号提取配置
   *
   * @return com.dbappsecurity.aas.module.dispatch.entity.AllAccountPickConfigsVO
   *
   * @author zhen.li
   * @date 2022/9/6 10:20
   */
  public AllAccountPickConfigsVO listAllAccountPickConfigs() {
    AllAccountPickConfigsVO accountPickConfigsVO = new AllAccountPickConfigsVO();
    AccountPickConfig accountPickConfig = accountPickService.getAccountPickConfig();
    accountPickConfigsVO.setAccountPickConfig(accountPickConfig);
    List<AllAccountPickVO> allEnableAccountPick = accountPickService.getAllEnableAccountPickDispatch();
    accountPickConfigsVO.setAccountPickAll(allEnableAccountPick);
    return accountPickConfigsVO;
  }

  /**
   * 查询所有API划分策略
   *
   * @return java.util.HashMap < java.lang.String, java.lang.Object>
   *
   * @author stream.shen
   * @date 2022/12/20 16:54
   */
  public HashMap<String, Object> listAllApiDivisionPolicies() {
    HashMap<String, Object> map = new HashMap<>();
    List<PolicyApiDivision> apiDivisionPolicyList = new LambdaQueryChainWrapper<>(policyApiDivisionMapper).eq(
        PolicyApiDivision::getPolicyApiDivisionStatus, StatusEnum.ENABLE)
        .eq(PolicyApiDivision::getPolicyApiDivisionType, ApiClassEnum.API).list();
    List<AllApiDivisionPolicyVO> allApiDivisionPolicyVOList = apiDivisionPolicyList.stream().map(el -> {
      AllApiDivisionPolicyVO apiDivisionPolicyVO = new AllApiDivisionPolicyVO();
      apiDivisionPolicyVO.setPolicyApiDivisionId(el.getPolicyApiDivisionId());
      apiDivisionPolicyVO.setPolicyApiDivisionSource(el.getPolicyApiDivisionSource());
      apiDivisionPolicyVO.setPolicyApiDivisionStatus(el.getPolicyApiDivisionStatus());
      apiDivisionPolicyVO.setPolicyApiDivisionName(el.getPolicyApiDivisionName());
      apiDivisionPolicyVO.setPolicyApiDivisionComment(el.getPolicyApiDivisionComment());
      Result result = PolicyCheckRuleConfigHandler.convert(el.getPolicyApiDivisionRuleConfig());
      apiDivisionPolicyVO.setPolicyApiDivisionRuleConfigList(result.getRuleInfoList());
      apiDivisionPolicyVO.setPolicyApiDivisionRuleExpression(result.getRuleExpression());
      return apiDivisionPolicyVO;
    }).toList();

    List<PolicyApiDivision> urlDivisionPolicyList = new LambdaQueryChainWrapper<>(policyApiDivisionMapper).eq(
            PolicyApiDivision::getPolicyApiDivisionStatus, StatusEnum.ENABLE)
        .eq(PolicyApiDivision::getPolicyApiDivisionType, ApiClassEnum.URL).list();
    List<AllUrlDivisionPolicyVO> allUrlDivisionPolicyVOList = urlDivisionPolicyList.stream().map(el -> {
      AllUrlDivisionPolicyVO urlDivisionPolicyVO = new AllUrlDivisionPolicyVO();
      urlDivisionPolicyVO.setPolicyUrlDivisionId(el.getPolicyApiDivisionId());
      urlDivisionPolicyVO.setPolicyUrlDivisionSource(el.getPolicyApiDivisionSource());
      urlDivisionPolicyVO.setPolicyUrlDivisionStatus(el.getPolicyApiDivisionStatus());
      urlDivisionPolicyVO.setPolicyUrlDivisionName(el.getPolicyApiDivisionName());
      urlDivisionPolicyVO.setPolicyUrlDivisionComment(el.getPolicyApiDivisionComment());
      Result result = PolicyCheckRuleConfigHandler.convert(el.getPolicyApiDivisionRuleConfig());
      urlDivisionPolicyVO.setPolicyUrlDivisionRuleConfigList(result.getRuleInfoList());
      urlDivisionPolicyVO.setPolicyUrlDivisionRuleExpression(result.getRuleExpression());
      return urlDivisionPolicyVO;
    }).toList();

    map.put("policyApiDivisionList", allApiDivisionPolicyVOList);
    map.put("policyUrlDivisionList", allUrlDivisionPolicyVOList);
    return map;
  }

  /**
   * 查询所有ip nat策略
   *
   * @param
   * @return java.util.HashMap<java.lang.String,java.lang.Object>
   * @throws
   * @author stream.shen
   * @date 2023/3/30 14:49
  */
  public HashMap<String,Object> listAllIpNatPolicies(){
    HashMap<String, Object> map = new HashMap<>();
    map.put("ipNatStatus",systemConfigService.getConfigBean(PolicyIpNatConfig.class).getPolicyIpNatEnable());
    map.put("ipNatRuleList",dispatchMapper.findPolicyIpNats());
    return map;
  }

  /**
   * 查询所有ssl策略
   *
   * @return java.util.HashMap<java.lang.String,java.lang.Object>
   * @throws
   * @author stream.shen
   * @date 2023/3/31 16:38
  */
  public HashMap<String,Object> listAllSslCertPolicies(){
    HashMap<String,Object> map =new HashMap<>();
    List<AllSslCertPolicyVO> allSslCertPolicyVOS = dispatchMapper.findPolicySslCerts();
    if(CollectionUtil.isNotEmpty(allSslCertPolicyVOS)){
      for (AllSslCertPolicyVO allSslCertPolicyVO : allSslCertPolicyVOS) {
        allSslCertPolicyVO.setPolicySslCertFilePath("/data/ssl/"+allSslCertPolicyVO.getPolicySslCertId()+ StringPool.UNDERSCORE+allSslCertPolicyVO.getPolicySslCertFilePath());
        if(CharSequenceUtil.isNotBlank(allSslCertPolicyVO.getPolicySslCertPassword())){
          allSslCertPolicyVO.setPolicySslCertPassword(systemConfigService.decryptValue(allSslCertPolicyVO.getPolicySslCertPassword()));
        }
      }
    }
    map.put("policySslCertList",allSslCertPolicyVOS);
    return map;
  }

  /**
   * 查询所有API类型打标规则
   *
   * @return java.util.HashMap<java.lang.String,java.lang.Object>
   * @throws
   * @author stream.shen
   * @date 2024/1/11 15:23
  */
  public HashMap<String,Object> listAllApiTypeMarkRules(){
    //API类型打标规则数量不多，并且同脆弱性风险策略和行为风险策略关联，忽略状态返回全部给后端
    Set<String> apiTypeMarkIdSet  = apiTypeMarkGraphHandler.getSortedIdsFromReversePaths();
    Iterator<AllApiTypeMarkRuleVO> iterator = idListConvertIterator(apiTypeMarkIdSet,el->dispatchMapper.findRuleApiTypeMarks(el).stream(),
        this::ruleApiTypeMarkHandler);
    HashMap<String,Object> map = new HashMap<>();
    map.put("apiTypeMarkRuleList",iterator);
    return map;
  }

  private AllApiTypeMarkRuleVO ruleApiTypeMarkHandler(AllApiTypeMarkRuleVO allApiTypeMarkRuleVO){
    Result result = PolicyCheckRuleConfigHandler.convert(allApiTypeMarkRuleVO.getApiTypeMarkRuleConfig());
    allApiTypeMarkRuleVO.setApiTypeMarkRuleConfigList(result.getRuleInfoList());
    allApiTypeMarkRuleVO.setApiTypeMarkRuleConfigExpression(result.getRuleExpression());
    return allApiTypeMarkRuleVO;
  }

  private PolicyFragilityVO policyFragilityHandler(PolicyFragilityVO policyFragilityVO) {
    Result result = PolicyCheckRuleConfigHandler.convert(policyFragilityVO.getPolicyFragilityCheckRule());
    policyFragilityVO.setPolicyFragilityCheckRuleList(result.getRuleInfoList());
    policyFragilityVO.setPolicyFragilityCheckRuleExpression(result.getRuleExpression());
    return policyFragilityVO;
  }

  private PolicyBehaviorVO policyBehaviorHandler(PolicyBehaviorVO policyBehaviorVO) {
    Result result = PolicyCheckRuleConfigHandler.convert(policyBehaviorVO.getPolicyBehaviorCheckRule());
    policyBehaviorVO.setPolicyBehaviorCheckRuleList(result.getRuleInfoList());
    policyBehaviorVO.setPolicyBehaviorCheckRuleExpression(result.getRuleExpression());
    String policyBehaviorApi = policyBehaviorApiConfigHandler(policyBehaviorVO.getPolicyBehaviorApi());
    policyBehaviorVO.setPolicyBehaviorApi(policyBehaviorApi);
    return policyBehaviorVO;
  }
  private PolicyIdsVO policyIdsHandler(PolicyIdsVO policyIdsVO) {
    Result result = PolicyCheckRuleConfigHandler.convert(policyIdsVO.getPolicyIdsCheckRule());
    policyIdsVO.setPolicyIdsCheckRuleList(result.getRuleInfoList());
    policyIdsVO.setPolicyIdsCheckRuleExpression(result.getRuleExpression());
    //查询禁用的ids规则
    List<PolicyIdsRule> ignoreIdsRuleList = policyIdsRuleService.getIgnoreIdsRuleListByTagId(policyIdsVO.getIdsTagId());
    List<String> ignoreIdsRule = ignoreIdsRuleList.stream()
        .map(PolicyIdsRule::getIdsRuleId).collect(Collectors.toList());
    policyIdsVO.setIdsIgnoreRuleList(ignoreIdsRule);
    return policyIdsVO;
  }
  /**
   * API资源处理方法
   * <br>
   * 需要特殊处理api_path_segments为{}的情况，{}实际表示的是/
   * @param resApiVO
   * @return com.dbappsecurity.aas.module.dispatch.entity.ResApiVO
   * @throws
   * @author stream.shen
   * @date 2023/4/26 10:35
  */
  private ResApiVO resApiHandler(ResApiVO resApiVO) {
    StringBuilder apiRealPath = new StringBuilder();
    try {
      if (!CharSequenceUtil.isAllNotBlank(resApiVO.getApiPathSegments(), resApiVO.getApiParamConfig())) {
        log.warn("apiPathSegments-{}和apiParamConfig-{}参数不正确，默认将apiRealPath设置为apiPath", resApiVO.getApiPathSegments(),
            resApiVO.getApiParamConfig());
        resApiVO.setApiRealPath(resApiVO.getApiPath());
        return resApiVO;
      }
      Map<String, String> apiPathSegments = JSON.parseObject(resApiVO.getApiPathSegments(), HashMap.class);
      if(MapUtil.isEmpty(apiPathSegments)){
        apiRealPath.append("/");
      }else {
        List<ApiParamConfig> apiParamConfigList = JSONArray.parseArray(resApiVO.getApiParamConfig(),
            ApiParamConfig.class);
        Map<String, String> map = MapUtil.map(apiPathSegments, (k, v) -> v);
        CollectionUtil.forEach(apiParamConfigList,
            (value, index) -> map.put(String.valueOf(value.getApiParamIndex()), "{???}"));
        for (int i = 0; i < map.size(); ++i) {
          apiRealPath.append("/");
          apiRealPath.append(map.get(String.valueOf(i)));
        }
      }
      resApiVO.setApiRealPath(apiRealPath.toString());
    } catch (Exception e) {
      log.error("根据apiPathSegments-{}和apiParamConfig-{}构建apiRealPath异常，默认将apiRealPath设置为apiPath",
          resApiVO.getApiPathSegments(), resApiVO.getApiParamConfig(), e);
      resApiVO.setApiRealPath(resApiVO.getApiPath());
    }

    return resApiVO;
  }

  /**
   * URL资源处理方法，复用API资源的处理
   *
   * @param resUrlVO URL资源视图
   * @return com.dbappsecurity.aas.module.dispatch.entity.ResUrlVO
   * @author zhen.li
   * @date 2024/1/15 17:45
  */
  private ResUrlVO resUrlHandler(ResUrlVO resUrlVO) {
    ResApiVO resApiVO = new ResApiVO()
        .setApiParamConfig(resUrlVO.getApiParamConfig())
        .setApiPathSegments(resUrlVO.getApiPathSegments());
    this.resApiHandler(resApiVO);
    resUrlVO.setUrlRealPath(resApiVO.getApiRealPath());
    return resUrlVO;
  }

  /**
   * 行为风险指定API配置处理器
   *
   * @param policyBehaviorApi	行为风险指定API配置信息
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2023/7/12 14:58
  */
  private String policyBehaviorApiConfigHandler(String policyBehaviorApi) {
    JSONObject policyBehaviorApiJson = JSONObject.parseObject(policyBehaviorApi);
    String apiDimensionClass = policyBehaviorApiJson.getString("apiDimensionClass");
    // 判断指定API类型是否为指定部署域下的API
    if (PolicyBehaviorApiDimensionClassEnum.DEST_DOMAIN.getValue().equals(apiDimensionClass)) {
      List<String> destDomainIpList = policyBehaviorApiJson.getObject("destDomainIpList", List.class);
      if (destDomainIpList.contains(SECURITY_DOMAIN_STR)) {
        Set<String> dictIpExpressionSet = dictIpService.getAllDomainDictIpExpression();
        dictIpExpressionSet.addAll(destDomainIpList);
        dictIpExpressionSet.remove(SECURITY_DOMAIN_STR);
        policyBehaviorApiJson.put("destDomainIpList", CollUtil.join(dictIpExpressionSet, StrPool.COMMA));
      } else {
        policyBehaviorApiJson.put("destDomainIpList", CollUtil.join(destDomainIpList, StrPool.COMMA));
      }
    }
    return policyBehaviorApiJson.toJSONString();
  }

  public DataTagSecValueCheckRuleVO dataTagSecCheckHandler(DataTagSecValueCheckRuleVO dataTagSecValueCheckRuleVO){
    Result result = PolicyCheckRuleConfigHandler.convert(dataTagSecValueCheckRuleVO.getDataTagSecCheckRule());
    dataTagSecValueCheckRuleVO.setDataTagSecCheckRuleList(result.getRuleInfoList());
    dataTagSecValueCheckRuleVO.setDataTagSecCheckRuleExpression(result.getRuleExpression());
    return dataTagSecValueCheckRuleVO;
  }

  /**
   * 查询应用名称自动提取配置
   *
   * @return com.dbappsecurity.aas.module.dispatch.entity.AppNameFindConfigVO
   * @throws
   * @author stream.shen
   * @date 2024/2/26 16:17
  */
  public AppNameFindConfigVO appNameFindConfig(){
    SystemConfig systemConfig = systemConfigService.getConfig("appNameFind","config");
    if(CharSequenceUtil.isNotBlank(systemConfig.getSystemConfigValue())){
      return JSONObject.parseObject(systemConfig.getSystemConfigValue(),AppNameFindConfigVO.class);
    }else {
      return JSONObject.parseObject(systemConfig.getSystemConfigDefaultValue(),AppNameFindConfigVO.class);
    }
  }

  /**
   * 获取LLM审计配置
   *
   * @return com.dbappsecurity.aas.module.dispatch.entity.LlmAuditListVO
   * @author system
   * @date 2024/12/22
   */
  public LlmAuditVO getLlmAuditConfig() {
    License license = this.licenseGetService.getIncludeDistributed();
    if (!Boolean.TRUE.equals(license.getLicenseLlmAuditAvailable())) {
      // 大模型流量审计许可非true（可能为false或null），则直接让后台认为当前没有大模型应用，起到关闭功能的作用
      return new LlmAuditVO()
          .setAppDefinitionMode(null)
          .setAppDefinitionSteps(null)
          .setAppLlmConfigMapping(MapUtil.empty());
    }

    ResAppDefinitionConfig resAppDefinitionConfig = this.systemConfigService.getConfigBean(ResAppDefinitionConfig.class);

    Map<String,List<AppLlmConfig>> appLlmConfigMapping =  this.resAppMapper.selectLlmConfig(resAppDefinitionConfig.getAppDefinitionSteps()).stream()
        .filter(el->CharSequenceUtil.isNotBlank(el.getAppName()))
        .collect(Collectors.groupingBy(ResApp::getAppName,Collectors.mapping(AppLlmConfig::new,Collectors.toList())));

    return new LlmAuditVO().setAppDefinitionMode(resAppDefinitionConfig.getAppDefinitionMode())
        .setAppDefinitionSteps(resAppDefinitionConfig.getAppDefinitionSteps())
        .setAppLlmConfigMapping(appLlmConfigMapping);
  }

}





