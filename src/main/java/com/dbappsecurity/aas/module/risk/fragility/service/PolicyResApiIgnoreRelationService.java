package com.dbappsecurity.aas.module.risk.fragility.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorApiApiRelation;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyResAccountIgnoreRelation;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyResAppIgnoreRelation;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorApiConfig;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorApiConfig.PolicyBehaviorApiDimensionClassEnum;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyIgnoreRuleConfig;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorMapper;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyBehaviorApiApiRelationService;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyResAccountIgnoreRelationService;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyResAppIgnoreRelationService;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIgnoreRelation;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyResApiIgnoreRelation;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDeleteEvent;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.mapper.PolicyFragilityMapper;
import com.dbappsecurity.aas.module.risk.fragility.mapper.PolicyResApiIgnoreRelationMapper;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityMapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 策略与API资源例外关联表 服务类
 *
 * @author zhen.li
 * @createTime 2023/01/10 16:11:00
 */
@Slf4j
@Service
public class PolicyResApiIgnoreRelationService extends
    ServiceImpl<PolicyResApiIgnoreRelationMapper, PolicyResApiIgnoreRelation> {

  private final PolicyFragilityMapper policyFragilityMapper;
  private final PolicyBehaviorMapper policyBehaviorMapper;
  private final RiskFragilityMapper riskFragilityMapper;
  private final PolicyBehaviorApiApiRelationService policyBehaviorApiApiRelationService;
  private final PolicyResAccountIgnoreRelationService policyResAccountIgnoreRelationService;
  private final PolicyResAppIgnoreRelationService policyResAppIgnoreRelationService;

  public PolicyResApiIgnoreRelationService(PolicyFragilityMapper policyFragilityMapper,
      PolicyBehaviorMapper policyBehaviorMapper, RiskFragilityMapper riskFragilityMapper,
      PolicyBehaviorApiApiRelationService policyBehaviorApiApiRelationService,
      PolicyResAccountIgnoreRelationService policyResAccountIgnoreRelationService,
      PolicyResAppIgnoreRelationService policyResAppIgnoreRelationService) {
    this.policyFragilityMapper = policyFragilityMapper;
    this.policyBehaviorMapper = policyBehaviorMapper;
    this.riskFragilityMapper = riskFragilityMapper;
    this.policyBehaviorApiApiRelationService = policyBehaviorApiApiRelationService;
    this.policyResAccountIgnoreRelationService = policyResAccountIgnoreRelationService;
    this.policyResAppIgnoreRelationService = policyResAppIgnoreRelationService;
  }

  /**
   * 操作不再告警时，保存策略与API资源例外关联关系
   *
   * @param policyId        策略ID
   * @param policyClassEnum 策略类型
   * @param apiIds           API资源ID
   *
   * @author zhen.li
   * @date 2023/1/10 16:25
   */
  @Transactional
  public void savePolicyResApiIgnoreRelationForNoMoreAlarm(String policyId, PolicyClassEnum policyClassEnum,
      Set<String> apiIds) {
    Wrapper<PolicyResApiIgnoreRelation> deleteWrapper = new LambdaQueryChainWrapper<>(
        this.getBaseMapper())
        .eq(PolicyResApiIgnoreRelation::getPolicyClass, policyClassEnum)
        .eq(PolicyResApiIgnoreRelation::getPolicyId,policyId)
        .getWrapper();
    this.getBaseMapper().delete(deleteWrapper);
    if(CollectionUtil.isNotEmpty(apiIds)){
      List<PolicyResApiIgnoreRelation> relationList = apiIds.stream().map(el -> {
        PolicyResApiIgnoreRelation relation = new PolicyResApiIgnoreRelation();
        relation.setApiId(el);
        relation.setPolicyId(policyId);
        relation.setPolicyClass(policyClassEnum);
        return relation;
      }).collect(Collectors.toList());
      this.saveBatch(relationList);
    }
  }

  /**
   * 保存策略与APP资源例外关联关系
   *
   * @param policyId	      策略ID
   * @param policyClassEnum	策略类型
   * @param appIds	         应用主键集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/2/15 16:41
  */
  @Transactional
  public void savePolicyResAppIgnoreRelation(String policyId, PolicyClassEnum policyClassEnum, Set<String> appIds) {
    Wrapper<PolicyResAppIgnoreRelation> deleteWrapper = new LambdaQueryChainWrapper<>(
        this.policyResAppIgnoreRelationService.getBaseMapper())
        .eq(PolicyResAppIgnoreRelation::getPolicyClass, policyClassEnum)
        .eq(PolicyResAppIgnoreRelation::getPolicyId,policyId)
        .getWrapper();
    this.policyResAppIgnoreRelationService.getBaseMapper().delete(deleteWrapper);
    if(CollectionUtil.isNotEmpty(appIds)){
      List<PolicyResAppIgnoreRelation> relationList = appIds.stream().map(el -> {
        PolicyResAppIgnoreRelation relation = new PolicyResAppIgnoreRelation();
        relation.setAppId(el);
        relation.setPolicyId(policyId);
        relation.setPolicyClass(policyClassEnum);
        return relation;
      }).collect(Collectors.toList());
      this.policyResAppIgnoreRelationService.saveBatch(relationList);
    }
  }

  /**
   * 保存策略与ACCOUNT资源例外关联关系
   *
   * @param policyId	      策略ID
   * @param policyClassEnum	策略类型
   * @param accountIds	    账号主键集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/2/15 16:42
  */
  @Transactional
  public void savePolicyResAccountIgnoreRelation(String policyId, PolicyClassEnum policyClassEnum,
      Set<String> accountIds) {
    Wrapper<PolicyResAccountIgnoreRelation> deleteWrapper = new LambdaQueryChainWrapper<>(
        this.policyResAccountIgnoreRelationService.getBaseMapper())
        .eq(PolicyResAccountIgnoreRelation::getPolicyClass, policyClassEnum)
        .eq(PolicyResAccountIgnoreRelation::getPolicyId,policyId)
        .getWrapper();
    this.policyResAccountIgnoreRelationService.getBaseMapper().delete(deleteWrapper);
    if(CollectionUtil.isNotEmpty(accountIds)){
      List<PolicyResAccountIgnoreRelation> relationList = accountIds.stream().map(el->{
        PolicyResAccountIgnoreRelation relation = new PolicyResAccountIgnoreRelation();
        relation.setAccountId(el);
        relation.setPolicyId(policyId);
        relation.setPolicyClass(policyClassEnum);
        return relation;
      }).collect(Collectors.toList());
      this.policyResAccountIgnoreRelationService.saveBatch(relationList);
    }
  }

  /**
   * 更新策略时，保存策略 与 API资源、APP资源、ACCOUNT资源 例外关联关系
   *
   * @param policyId         策略ID
   * @param policyClassEnum  策略类型
   * @param policyIgnoreRule 策略例外规则
   *
   * @author zhen.li
   * @date 2023/1/10 16:36
   */
  @Transactional
  public void savePolicyResIgnoreRelationForUpdatePolicy(String policyId, PolicyClassEnum policyClassEnum,
      String policyIgnoreRule) {
    // 解析例外规则
    List<PolicyIgnoreRuleConfig> policyIgnoreRuleList = JSONObject.parseArray(policyIgnoreRule,
        PolicyIgnoreRuleConfig.class);
    Set<String> distinctApiIdSet = new HashSet<>();
    Set<String> distinctAccountIdSet = new HashSet<>();
    Set<String> distinctAppIdSet = new HashSet<>();
    if (CollUtil.isNotEmpty(policyIgnoreRuleList)) {
      for (PolicyIgnoreRuleConfig config : policyIgnoreRuleList) {
        Set<String> stringSet = CollUtil.newHashSet(config.getIgnoreValueList());
        if (CollectionUtil.isNotEmpty(stringSet)) {
          switch (config.getIgnoreRuleClass()) {
            case API:
              distinctApiIdSet.addAll(stringSet);
              break;
            case ACCOUNT:
              distinctAccountIdSet.addAll(stringSet);
              break;
            case APP:
              distinctAppIdSet.addAll(stringSet);
              break;
            default:
          }
        }
      }
    }

    // 遍历所有API资源ID，保存策略与API资源例外关联数据
    this.savePolicyResApiIgnoreRelationForNoMoreAlarm(policyId, policyClassEnum, distinctApiIdSet);

    //保存策略与APP资源例外关联数据
    this.savePolicyResAppIgnoreRelation(policyId, policyClassEnum, distinctAppIdSet);

    //保存策略与ACCOUNT资源例外关联数据
    this.savePolicyResAccountIgnoreRelation(policyId, policyClassEnum, distinctAccountIdSet);
  }

  /**
   * API合并之后，修改策略的例外规则配置 并删除对应的关联关系 修改行为风险策略的指定API配置 并删除对应的关联关系
   *
   * @param mergedApiId 合并后的API资源ID
   * @param apiIdList   需要删除的API资源ID集合
   *
   * @author zhen.li
   * @date 2023/1/10 17:14
   */
  @Transactional
  public void updatePolicyIgnoreRuleAndApiAfterMergeApi(String mergedApiId, List<String> apiIdList) {
    if (CharSequenceUtil.isBlank(mergedApiId)) {
      log.debug("mergedApiId为空，忽略");
      return;
    }
    if (CollectionUtil.isEmpty(apiIdList)) {
      log.debug("apiIdList为空，忽略");
      return;
    }
    String[] apiIdArray = CollUtil.union(apiIdList, Collections.singleton(mergedApiId)).toArray(new String[0]);
    List<PolicyResApiIgnoreRelation> ignoreRelationList = new LambdaQueryChainWrapper<>(this.getBaseMapper()).in(
        PolicyResApiIgnoreRelation::getApiId, (Object[]) apiIdArray).list();
    if (CollectionUtil.isNotEmpty(ignoreRelationList)) {
      Wrapper<PolicyResApiIgnoreRelation> wrapper1 = new LambdaQueryChainWrapper<>(this.getBaseMapper()).in(
          PolicyResApiIgnoreRelation::getApiId, CollectionUtil.newArrayList(apiIdArray)).getWrapper();
      this.getBaseMapper().delete(wrapper1);
      List<String> policyFragilityIdList = ignoreRelationList.stream()
          .filter(el -> PolicyClassEnum.FRAGILITY.equals(el.getPolicyClass()))
          .map(PolicyResApiIgnoreRelation::getPolicyId).filter(CharSequenceUtil::isNotBlank).distinct()
          .collect(Collectors.toList());
      List<String> policyBehaviorIdList = ignoreRelationList.stream()
          .filter(el -> PolicyClassEnum.BEHAVIOR.equals(el.getPolicyClass()))
          .map(PolicyResApiIgnoreRelation::getPolicyId)
          .filter(CharSequenceUtil::isNotBlank).distinct().collect(Collectors.toList());
      Set<PolicyResApiIgnoreRelation> newIgnoreRelationList = new HashSet<>();
      if(CollectionUtil.isNotEmpty(policyBehaviorIdList)){
        List<PolicyBehavior> policyBehaviorList = policyBehaviorMapper.selectBatchIds(policyBehaviorIdList);
        for (PolicyBehavior behavior : policyBehaviorList) {
          List<PolicyIgnoreRuleConfig> ignoreRuleList = JSONObject.parseArray(behavior.getPolicyBehaviorIgnoreRule(),
              PolicyIgnoreRuleConfig.class);
          ignoreRuleList.forEach(el -> CollectionUtil.removeAny(el.getIgnoreValueList(), apiIdArray));
          addMergedApiId2IgnoreRuleList(ignoreRuleList, mergedApiId);
          ignoreRuleList = ignoreRuleList.stream().filter(el->CollectionUtil.isNotEmpty(el.getIgnoreValueList())).collect(
              Collectors.toList());
          behavior.setPolicyBehaviorIgnoreRule(JSONObject.toJSONString(ignoreRuleList));
          newIgnoreRelationList.add(new PolicyResApiIgnoreRelation()
              .setApiId(mergedApiId)
              .setPolicyId(behavior.getPolicyBehaviorId())
              .setPolicyClass(PolicyClassEnum.BEHAVIOR));
        }
        policyBehaviorList.forEach(policyBehaviorMapper::updateById);
      }
      if(CollectionUtil.isNotEmpty(policyFragilityIdList)){
        List<PolicyFragility> policyFragilityList = policyFragilityMapper
            .selectBatchIds(policyFragilityIdList);
        for (PolicyFragility fragility : policyFragilityList) {
          List<PolicyIgnoreRuleConfig> ignoreRuleList = JSONObject.parseArray(fragility.getPolicyFragilityIgnoreRule(),
              PolicyIgnoreRuleConfig.class);
          ignoreRuleList.forEach(el -> CollectionUtil.removeAny(el.getIgnoreValueList(), apiIdArray));
          addMergedApiId2IgnoreRuleList(ignoreRuleList, mergedApiId);
          ignoreRuleList = ignoreRuleList.stream().filter(el->CollectionUtil.isNotEmpty(el.getIgnoreValueList())).collect(
              Collectors.toList());
          fragility.setPolicyFragilityIgnoreRule(JSONObject.toJSONString(ignoreRuleList));
          newIgnoreRelationList.add(new PolicyResApiIgnoreRelation()
              .setApiId(mergedApiId)
              .setPolicyId(fragility.getPolicyFragilityId())
              .setPolicyClass(PolicyClassEnum.FRAGILITY));
        }
        policyFragilityList.forEach(policyFragilityMapper::updateById);
      }
      if (CollectionUtil.isNotEmpty(newIgnoreRelationList)) {
        this.saveBatch(newIgnoreRelationList);
      }
    } else {
      log.debug("数据库中查询不到对应的关联关系，入参apiIdList为-{}，忽略例外规则相关api更新", apiIdList);
    }

    List<PolicyBehaviorApiApiRelation> apiApiRelationList = new ArrayList<>();
    for (List<String> list : CollectionUtil.split(apiIdList, 30_000)) {
      apiApiRelationList.addAll(new LambdaQueryChainWrapper<>(
          this.policyBehaviorApiApiRelationService.getBaseMapper())
          .in(PolicyBehaviorApiApiRelation::getApiId, list).list());
    }
    if (CollectionUtil.isNotEmpty(apiApiRelationList)) {
      List<String> policyBehaviorIdList = apiApiRelationList.stream()
          .map(PolicyBehaviorApiApiRelation::getPolicyBehaviorId).distinct().collect(Collectors.toList());
      List<PolicyBehavior> policyBehaviorList = policyBehaviorMapper.selectBatchIds(policyBehaviorIdList);
      List<PolicyBehaviorApiApiRelation> newApiApiRelationList = new ArrayList<>();
      for (PolicyBehavior behavior : policyBehaviorList) {
        PolicyBehaviorApiConfig apiConfig = JSONObject.parseObject(behavior.getPolicyBehaviorApi(),
            PolicyBehaviorApiConfig.class);
        if (PolicyBehaviorApiDimensionClassEnum.API_SPECIFY.equals(apiConfig.getApiDimensionClass())) {
          if (CollectionUtil.isNotEmpty(apiConfig.getApiIdList())) {
            List<String> finalApiIdList = CollectionUtil.removeAny(apiConfig.getApiIdList(), apiIdArray);
            finalApiIdList.add(mergedApiId);
            apiConfig.setApiIdList(finalApiIdList);
            behavior.setPolicyBehaviorApi(JSONUtil.toJsonStr(apiConfig));
            newApiApiRelationList.add(new PolicyBehaviorApiApiRelation()
                .setApiId(mergedApiId)
                .setPolicyBehaviorId(behavior.getPolicyBehaviorId()));
          }
        }
      }
      policyBehaviorList.forEach(policyBehaviorMapper::updateById);
      this.policyBehaviorApiApiRelationService.removeBatchByIds(apiIdList);
      if (CollectionUtil.isNotEmpty(newApiApiRelationList)) {
        this.policyBehaviorApiApiRelationService.saveBatch(newApiApiRelationList);
      }
    } else {
      log.debug("数据库中查询不到对应的关联关系，入参apiIdList为-{}，忽略行为风险指定API相关api更新", apiIdList);
    }
  }

  /**
   * API合并之后，同步合并脆弱性风险信息
   *
   * @param mergedApiId 合并后的APP资源ID
   * @param mergedApiId 合并后的API资源ID
   * @param apiIdList   需要删除的API资源ID集合
   *
   * @author zhen.li
   * @date 2023/1/10 19:53
   */
  @Transactional(rollbackFor = Exception.class)
  public void mergeRiskFragilityAfterMergeApi(String mergedAppId, String mergedApiId, List<String> apiIdList) {
    if (CollUtil.isNotEmpty(apiIdList)) {
      // 将合并后的API资源ID，添加进备选删除风险集合
      apiIdList.add(mergedApiId);
      // 根据API资源ID集合获取所有关联的脆弱性风险
      List<RiskFragility> riskFragilityList = new LambdaQueryChainWrapper<>(riskFragilityMapper).in(
          RiskFragility::getApiId, apiIdList).list();
      // 所有的脆弱性风险数据中会包含不同类型的脆弱性风险策略，一个脆弱性风险策略只会保留一条风险记录，保留发现时间最早的一条
      // 获取不同类型的脆弱性风险策略集合，再遍历集合按照发现时间升序 Limit 1
      List<String> policyFragilityIdListByApiIdList = riskFragilityMapper.findPolicyFragilityIdListByApiIdList(
          apiIdList);
      List<RiskFragility> policyRiskFragilityList = new ArrayList<>();
      policyFragilityIdListByApiIdList.forEach(policyFragilityId -> policyRiskFragilityList.add(
          riskFragilityMapper.findRiskFragilityByApiIdListAndPolicyId(apiIdList, policyFragilityId)));

      // 将待删除的脆弱性风险数据删除
      List<String> deleteBatchIds = CollUtil.subtractToList(getIdList(riskFragilityList), getIdList(policyRiskFragilityList));
      if(CollectionUtil.isNotEmpty(deleteBatchIds)){
        riskFragilityMapper.deleteByIds(deleteBatchIds);
        EventPublisher.publishEvent(new RiskFragilityDeleteEvent().setRiskFragilityIdList(deleteBatchIds));
      }

      // 对不同类型的脆弱性风险策略集合中的数据进行遍历，将策略中的API资源ID修改成合并后的apiId
      for (RiskFragility riskFragility : policyRiskFragilityList) {
        try {
          riskFragility.setAppId(mergedAppId);
          riskFragility.setApiId(mergedApiId);
          riskFragilityMapper.updateById(riskFragility);
        } catch (Exception e) {
          log.error("数据库内已存在最新的脆弱性风险，无需更新，删除该条风险, 异常信息：{}", e);
          riskFragilityMapper.deleteById(riskFragility.getRiskFragilityId());
        }
      }
    }
  }

  private List<String> getIdList(List<RiskFragility> riskFragilityList) {
    return riskFragilityList.stream().map(RiskFragility::getRiskFragilityId).collect(Collectors.toList());
  }


  /**
   * 将API资源ID从脆弱性风险/行为风险策略的例外规则配置中删除
   *
   * @param policyId        脆弱性风险/行为风险策略ID
   * @param policyClassEnum 策略类型
   * @param apiId           API资源ID
   *
   * @author zhen.li
   * @date 2023/1/10 19:39
   */
  @Transactional
  public void deleteResApiIdFromPolicyFragilityIgnoreRule(String policyId, PolicyClassEnum policyClassEnum,
      String apiId) {
    String policyIgnoreRule;
    PolicyFragility policyFragility;
    PolicyBehavior policyBehavior;
    if (PolicyClassEnum.FRAGILITY.equals(policyClassEnum)) {
      policyFragility = this.policyFragilityMapper.selectById(policyId);
      policyIgnoreRule = policyFragility.getPolicyFragilityIgnoreRule();
      // 解析并将该API资源ID从例外规则中删除，最后再将合并后的API资源ID添加到例外规则中
      List<PolicyIgnoreRuleConfig> ignoreRuleList = JSONObject.parseArray(policyIgnoreRule,
          PolicyIgnoreRuleConfig.class);
      if (CollUtil.isNotEmpty(ignoreRuleList)) {
        // 将该API资源ID从例外规则中删除
        removeApiIdFromIgnoreRuleList(ignoreRuleList, apiId);
      }

      policyFragility.setPolicyFragilityIgnoreRule(JSONObject.toJSONString(ignoreRuleList));
      this.policyFragilityMapper.updateById(policyFragility);
    } else {
      policyBehavior = this.policyBehaviorMapper.selectById(policyId);
      policyIgnoreRule = policyBehavior.getPolicyBehaviorIgnoreRule();
      // 解析并将该API资源ID从例外规则中删除，最后再将合并后的API资源ID添加到例外规则中
      List<PolicyIgnoreRuleConfig> ignoreRuleList = JSONObject.parseArray(policyIgnoreRule,
          PolicyIgnoreRuleConfig.class);

      if (CollUtil.isNotEmpty(ignoreRuleList)) {
        // 将该API资源ID从例外规则中删除
        removeApiIdFromIgnoreRuleList(ignoreRuleList, apiId);
      }
      policyBehavior.setPolicyBehaviorIgnoreRule(JSONObject.toJSONString(ignoreRuleList));
      this.policyBehaviorMapper.updateById(policyBehavior);
    }

    Wrapper<PolicyResApiIgnoreRelation> wrapper = new LambdaUpdateChainWrapper<>(
        this.getBaseMapper()).eq(
            PolicyResApiIgnoreRelation::getPolicyClass, policyClassEnum)
        .eq(PolicyResApiIgnoreRelation::getPolicyId, policyId).eq(PolicyResApiIgnoreRelation::getApiId, apiId)
        .getWrapper();
    this.getBaseMapper().delete(wrapper);

  }

  /**
   * 将API资源、ACCOUNT资源、APP资源 从关联关系表中删除
   *
   * @param policyBehaviorIdList
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/2/15 17:10
  */
  @Transactional
  public void deletePolicyResIgnoreRelation(List<String> policyBehaviorIdList, PolicyClassEnum policyClassEnum){
    Wrapper<PolicyResApiIgnoreRelation> apiDeleteWrapper = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .in(PolicyResApiIgnoreRelation::getPolicyId,policyBehaviorIdList)
        .eq(PolicyResApiIgnoreRelation::getPolicyClass,policyClassEnum).getWrapper();
    this.getBaseMapper().delete(apiDeleteWrapper);

    Wrapper<PolicyResAppIgnoreRelation> appDeleteWrapper = new LambdaQueryChainWrapper<>(this.policyResAppIgnoreRelationService.getBaseMapper())
        .in(PolicyResAppIgnoreRelation::getPolicyId,policyBehaviorIdList)
        .eq(PolicyResAppIgnoreRelation::getPolicyClass,policyClassEnum).getWrapper();
    this.policyResAppIgnoreRelationService.getBaseMapper().delete(appDeleteWrapper);

    Wrapper<PolicyResAccountIgnoreRelation> accountDeleteWrapper = new LambdaQueryChainWrapper<>(this.policyResAccountIgnoreRelationService.getBaseMapper())
        .in(PolicyResAccountIgnoreRelation::getPolicyId,policyBehaviorIdList)
        .eq(PolicyResAccountIgnoreRelation::getPolicyClass,policyClassEnum).getWrapper();
    this.policyResAccountIgnoreRelationService.getBaseMapper().delete(accountDeleteWrapper);
  }

  /**
   * 策略的例外规则处理
   *
   * @param ignoreRuleJsonStr 策略的例外规则
   * @param apiId             需要删除的API资源ID
   * @param mergedApiId       合并后的API资源ID
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2023/1/10 17:40
   */
  private String ignoreRuleHandle(String ignoreRuleJsonStr, String apiId, String mergedApiId) {
    // 解析并将该API资源ID从例外规则中删除，最后再将合并后的API资源ID添加到例外规则中
    List<PolicyIgnoreRuleConfig> ignoreRuleList = JSONObject.parseArray(ignoreRuleJsonStr,
        PolicyIgnoreRuleConfig.class);
    if (CollUtil.isNotEmpty(ignoreRuleList)) {
      // 将该API资源ID从例外规则中删除
      removeApiIdFromIgnoreRuleList(ignoreRuleList, apiId);
      // 将合并后的API资源ID添加到例外规则中(判断原例外规则中是否已经存在system配置的例外规则组)
      if (StrUtil.isNotBlank(mergedApiId)) {
        addMergedApiId2IgnoreRuleList(ignoreRuleList, mergedApiId);
      }
    }
    return JSONObject.toJSONString(ignoreRuleList);
  }

  private void removeApiIdFromIgnoreRuleList(List<PolicyIgnoreRuleConfig> ignoreRuleList, String apiId) {
    ignoreRuleList.forEach(v -> {
      if (CollUtil.isNotEmpty(v.getIgnoreValueList())) {
        v.getIgnoreValueList().remove(apiId);
      }
    });
  }

  private void addMergedApiId2IgnoreRuleList(List<PolicyIgnoreRuleConfig> ignoreRuleList, String mergedApiId) {
    Optional<PolicyIgnoreRuleConfig> ignoreRuleConfigOptional = ignoreRuleList.stream().filter(
        el -> PolicyIgnoreRuleClassEnum.API.equals(el.getIgnoreRuleClass()) && SourceEnum.SYSTEM.equals(
            el.getIgnoreRuleSource())).findAny();
    boolean isExistSystemApiIgnore = ignoreRuleConfigOptional.isPresent();
    if (isExistSystemApiIgnore) {
      //已经存在写入组
      PolicyIgnoreRuleConfig ruleConfig = ignoreRuleConfigOptional.get();
      CollectionUtil.addIfAbsent(ruleConfig.getIgnoreValueList(), mergedApiId);
    } else {
      //不存在写入组
      PolicyIgnoreRuleConfig ruleConfig = new PolicyIgnoreRuleConfig().setIgnoreRuleClass(PolicyIgnoreRuleClassEnum.API)
          .setIgnoreRuleSource(SourceEnum.SYSTEM).setIgnoreValueList(CollUtil.toList(mergedApiId));
      ignoreRuleList.add(ruleConfig);
    }
    //过滤掉空的例外规则

  }

  /**
   * 删除例外规则关联关系
   *
   * @param policyIgnoreRelations	例外规则关联关系
   *
   * @author zhen.li
   * @date 2023/3/27 11:54
  */
  public void deletePolicyIgnoreRelation(List<PolicyIgnoreRelation> policyIgnoreRelations) {
    for (PolicyIgnoreRelation policyIgnoreRelation : policyIgnoreRelations) {
      // 例外规则类型 API 或 APP 或 账号
      PolicyIgnoreRuleClassEnum ignoreRuleClassEnum = policyIgnoreRelation.getIgnoreRuleClassEnum();
      log.info("例外规则类型：{}", ignoreRuleClassEnum.getDesc());
      // 对API例外规则关联关系进行删除
      if (PolicyIgnoreRuleClassEnum.API.equals(ignoreRuleClassEnum)) {
        LambdaQueryWrapper<PolicyResApiIgnoreRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PolicyResApiIgnoreRelation::getPolicyClass, policyIgnoreRelation.getPolicyClass())
            .eq(PolicyResApiIgnoreRelation::getPolicyId, policyIgnoreRelation.getPolicyId())
            .eq(PolicyResApiIgnoreRelation::getApiId, policyIgnoreRelation.getAssetId());
        int deleteNum = this.baseMapper.delete(wrapper);
        log.info("删除的API例外规则关联关系数量：{}", deleteNum);
      }

      // 对APP例外规则关联关系进行删除
      if (PolicyIgnoreRuleClassEnum.APP.equals(ignoreRuleClassEnum)) {
        LambdaQueryWrapper<PolicyResAppIgnoreRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PolicyResAppIgnoreRelation::getPolicyClass, policyIgnoreRelation.getPolicyClass())
            .eq(PolicyResAppIgnoreRelation::getPolicyId, policyIgnoreRelation.getPolicyId())
            .eq(PolicyResAppIgnoreRelation::getAppId, policyIgnoreRelation.getAssetId());
        int deleteNum = policyResAppIgnoreRelationService.getBaseMapper().delete(wrapper);
        log.info("删除的APP例外规则关联关系数量：{}", deleteNum);
      }

      // 对账号例外规则关联关系进行删除
      if (PolicyIgnoreRuleClassEnum.ACCOUNT.equals(ignoreRuleClassEnum)) {
        LambdaQueryWrapper<PolicyResAccountIgnoreRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PolicyResAccountIgnoreRelation::getPolicyClass, policyIgnoreRelation.getPolicyClass())
            .eq(PolicyResAccountIgnoreRelation::getPolicyId, policyIgnoreRelation.getPolicyId())
            .eq(PolicyResAccountIgnoreRelation::getAccountId, policyIgnoreRelation.getAssetId());
        int deleteNum = policyResAccountIgnoreRelationService.getBaseMapper().delete(wrapper);
        log.info("删除的账号例外规则关联关系数量：{}", deleteNum);
      }
    }
  }

}
