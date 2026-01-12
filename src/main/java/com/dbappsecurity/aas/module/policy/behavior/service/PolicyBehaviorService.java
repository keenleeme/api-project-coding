package com.dbappsecurity.aas.module.policy.behavior.service;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.api.type.mark.service.ApiTypeMarkGraphHandler;
import com.dbappsecurity.aas.module.license.service.DataEyeConfigService;
import com.dbappsecurity.aas.module.notification.service.NotificationGroupService;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorBO;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorQuery;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyIgnoreRuleConfig;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorMapper;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIgnoreRelation;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.service.PolicyResApiIgnoreRelationService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 行为风险策略表 服务类
 *
 * @author stream.shen
 * @createTime 2022/12/21 17:11:00
 */
@Slf4j
@Service
public class PolicyBehaviorService extends ServiceImpl<PolicyBehaviorMapper, PolicyBehavior> {

  private final PolicyResApiIgnoreRelationService policyResApiIgnoreRelationService;

  private final PolicyNotificationGroupRelationService policyNotificationGroupRelationService;

  private final PolicyBehaviorApiAppRelationService policyBehaviorApiAppRelationService;

  private final  PolicyBehaviorApiApiRelationService policyBehaviorApiApiRelationService;

  private final DataEyeConfigService dataEyeConfigService;

  public PolicyBehaviorService(PolicyResApiIgnoreRelationService policyResApiIgnoreRelationService,
      PolicyNotificationGroupRelationService policyNotificationGroupRelationService,
      PolicyBehaviorApiAppRelationService policyBehaviorApiAppRelationService,
      PolicyBehaviorApiApiRelationService policyBehaviorApiApiRelationService,
      DataEyeConfigService dataEyeConfigService) {
    this.policyResApiIgnoreRelationService = policyResApiIgnoreRelationService;
    this.policyNotificationGroupRelationService = policyNotificationGroupRelationService;
    this.policyBehaviorApiAppRelationService = policyBehaviorApiAppRelationService;
    this.policyBehaviorApiApiRelationService = policyBehaviorApiApiRelationService;
    this.dataEyeConfigService = dataEyeConfigService;
  }

  /**
   * 新增行为风险策略表
   *
   * @param policyBehavior 新增行为风险策略表实体对象
   *
   * @return com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior
   *
   * @author stream.shen
   * @date 2022/12/21 17:11:00
   */
  @CacheEvict(value = {NotificationGroupService.NOTIFICATION_RULE_CONFIG_CACHE_VALUE, ApiTypeMarkGraphHandler.LOAD_GRAPH_MAP_CACHE},allEntries = true)
  @Transactional(rollbackFor = Exception.class)
  public PolicyBehaviorBO addPolicyBehavior(PolicyBehaviorBO policyBehavior) {
    // 判断脆弱性风险名称是否已存在
    Long count = new LambdaQueryChainWrapper<>(this.baseMapper).eq(PolicyBehavior::getPolicyBehaviorName,
        policyBehavior.getPolicyBehaviorName()).count();
    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前行为风险名称已存在，不可重复录入");
    }
    policyBehavior.setPolicyBehaviorType(dataEyeConfigService.getDataEyeRuleTypeEnum());
    this.baseMapper.insert(policyBehavior);
    this.policyResApiIgnoreRelationService.savePolicyResIgnoreRelationForUpdatePolicy(
        policyBehavior.getPolicyBehaviorId(), PolicyClassEnum.BEHAVIOR, policyBehavior.getPolicyBehaviorIgnoreRule());
    this.policyNotificationGroupRelationService.savePolicyNotificationGroupRelation(
        policyBehavior.getPolicyBehaviorId(), PolicyClassEnum.BEHAVIOR, policyBehavior.getPolicyBehaviorNotification());
    this.policyBehaviorApiApiRelationService.savePolicyBehaviorApiApiAndAppRelation(policyBehavior);
    return policyBehavior;
  }

  /**
   * 修改行为风险策略表
   *
   * @param policyBehavior 修改行为风险策略表实体对象
   *
   * @return com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior
   *
   * @author stream.shen
   * @date 2022/12/21 17:11:00
   */
  @CacheEvict(value = {NotificationGroupService.NOTIFICATION_RULE_CONFIG_CACHE_VALUE, ApiTypeMarkGraphHandler.LOAD_GRAPH_MAP_CACHE},allEntries = true)
  @Transactional(rollbackFor = Exception.class)
  public PolicyBehaviorBO updatePolicyBehavior(PolicyBehaviorBO policyBehavior) {
    this.updateById(policyBehavior);
    this.policyResApiIgnoreRelationService.savePolicyResIgnoreRelationForUpdatePolicy(
        policyBehavior.getPolicyBehaviorId(), PolicyClassEnum.BEHAVIOR, policyBehavior.getPolicyBehaviorIgnoreRule());
    this.policyNotificationGroupRelationService.savePolicyNotificationGroupRelation(
        policyBehavior.getPolicyBehaviorId(), PolicyClassEnum.BEHAVIOR, policyBehavior.getPolicyBehaviorNotification());
    this.policyBehaviorApiApiRelationService.savePolicyBehaviorApiApiAndAppRelation(policyBehavior);
    return policyBehavior;
  }

  /**
   * 查询行为风险策略表列表
   *
   * @param policyBehavior 行为风险策略表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO>
   *
   * @author stream.shen
   * @date 2022/12/21 17:11:00
   */
  public Pages<PolicyBehaviorVO> getPolicyBehaviorPages(PolicyBehaviorQuery policyBehavior) {
    Page<PolicyBehaviorVO> page = this.baseMapper.findPolicyBehaviorPage(policyBehavior.getPages().toMpPage(),
        policyBehavior);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个行为风险策略表
   *
   * @param policyBehaviorId 行为风险策略表ID
   *
   * @return com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO
   *
   * @author stream.shen
   * @date 2022/12/21 17:11:00
   */
  public PolicyBehaviorVO getPolicyBehavior(Long policyBehaviorId) {
    PolicyBehaviorVO policyBehaviorVO = new PolicyBehaviorVO();
    PolicyBehavior policyBehavior = this.getById(policyBehaviorId);
    if (ObjectUtil.isNotNull(policyBehavior)) {
      BeanUtils.copyProperties(policyBehavior, policyBehaviorVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return policyBehaviorVO;
  }

  /**
   * 删除行为风险策略表
   *
   * @param policyBehaviorId 行为风险策略表ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO>
   *
   * @author stream.shen
   * @date 2022/12/21 17:11:00
   */
  @CacheEvict(value = {NotificationGroupService.NOTIFICATION_RULE_CONFIG_CACHE_VALUE, ApiTypeMarkGraphHandler.LOAD_GRAPH_MAP_CACHE},allEntries = true)
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<PolicyBehaviorVO> delete(Collection<Long> policyBehaviorId) {
    if (CollectionUtil.isEmpty(policyBehaviorId)) {
      return new ArrayList<>(0);
    }

    Wrapper<PolicyBehavior> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper).in(
        PolicyBehavior::getPolicyBehaviorId, policyBehaviorId).getWrapper();
    List<PolicyBehavior> policyBehaviorList = this.baseMapper.selectList(wrapper);

    //判断是否包含内置行为策略(内置行为策略不可删除)
    long systemCount = policyBehaviorList.stream().filter(el-> SourceEnum.SYSTEM.equals(el.getPolicyBehaviorSource())).count();
    if(systemCount > 0){
      log.warn("当前行为风险策略包含系统内置，不可进行删除");
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前行为风险策略包含系统内置，不可进行删除");
    }

    ArrayList<PolicyBehaviorVO> voList = policyBehaviorList.stream().map(o -> {
      PolicyBehaviorVO vo = new PolicyBehaviorVO();
      BeanUtils.copyProperties(o, vo);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    List<String> idList = policyBehaviorList.stream().map(PolicyBehavior::getPolicyBehaviorId)
        .collect(Collectors.toList());
    this.policyNotificationGroupRelationService.deletePolicyNotificationGroupRelation(idList, PolicyClassEnum.BEHAVIOR);
    this.policyResApiIgnoreRelationService.deletePolicyResIgnoreRelation(idList,PolicyClassEnum.BEHAVIOR);
    this.policyBehaviorApiApiRelationService.deletePolicyBehaviorApiApiRelation(idList);
    this.policyBehaviorApiAppRelationService.deletePolicyBehaviorApiAppRelation(idList);
    return voList;
  }

  /**
   * 批量修改行为风险策略状态
   *
   * @param policyBehavior 行为风险策略表批量修改状态对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < java.lang.String>>
   *
   * @author stream.shen
   * @date 2022/12/22 12:45
   */
  @CacheEvict(value = {ApiTypeMarkGraphHandler.LOAD_GRAPH_MAP_CACHE},allEntries = true)
  public ArrayList<String> batchEditStatus(PolicyBehaviorBO policyBehavior) {
    List<String> policyBehaviorIdList = CharSequenceUtil.split(policyBehavior.getPolicyBehaviorId(), StringPool.COMMA,
        0, true, true);
    if (CollectionUtil.isEmpty(policyBehaviorIdList)) {
      return new ArrayList();
    }
    new LambdaUpdateChainWrapper<>(this.baseMapper).in(PolicyBehavior::getPolicyBehaviorId, policyBehaviorIdList)
        .update(new PolicyBehavior().setPolicyBehaviorStatus(policyBehavior.getPolicyBehaviorStatus()));
    return CollectionUtil.newArrayList(policyBehaviorIdList);
  }

  /**
   * 处理脆弱性风险策略例外规则API关联关系
   *
   * @param resApiIds API资源ID集合
   *
   * @author zhen.li
   * @date 2023/3/27 13:57
   */
  public void handlePolicyBehaviorResApiIgnoreRelation(List<String> resApiIds) {
    this.updatePolicyBehaviorIgnoreRelation(resApiIds, PolicyIgnoreRuleClassEnum.API);
  }

  /**
   * 处理脆弱性风险策略例外规则APP关联关系
   *
   * @param resAppIds APP资源ID集合
   *
   * @author zhen.li
   * @date 2023/3/27 15:00
   */
  public void handlePolicyBehaviorResAppIgnoreRelation(List<String> resAppIds) {
    this.updatePolicyBehaviorIgnoreRelation(resAppIds, PolicyIgnoreRuleClassEnum.APP);
  }

  /**
   * 处理脆弱性风险策略例外规则账号关联关系
   *
   * @param resAccountIds 账号资源ID
   *
   * @author zhen.li
   * @date 2023/3/27 15:00
   */
  public void handlePolicyBehaviorResAccountIgnoreRelation(List<String> resAccountIds) {
    this.updatePolicyBehaviorIgnoreRelation(resAccountIds, PolicyIgnoreRuleClassEnum.ACCOUNT);
  }

  /**
   * 更新行为风险策略配置例外规则配置信息
   *
   * @param ids           资产id集合
   * @param ruleClassEnum 例外规则类型
   *
   * @author zhen.li
   * @date 2023/3/27 16:10
   */
  private void updatePolicyBehaviorIgnoreRelation(List<String> ids, PolicyIgnoreRuleClassEnum ruleClassEnum) {
    // 获取所有例外规则不为空的脆弱性风险策略
    List<PolicyBehaviorVO> policyFragilities = this.baseMapper.findPolicyBehaviorWithIgnoreRule();
    log.debug("获取所有行为风险策略配置的例外规则：{}", JSONObject.toJSONString(policyFragilities));

    // 需要删除的脆弱性风险与APP资源ID或API资源ID绑定的关联关系
    List<PolicyIgnoreRelation> policyIgnoreRelations = new ArrayList<>();
    // 遍历策略
    for (PolicyBehaviorVO policyFragility : policyFragilities) {
      // 是否需要更新例外规则配置标识
      boolean updateConfigFlag = false;
      // 例外规则
      String policyBehaviorIgnoreRule = policyFragility.getPolicyBehaviorIgnoreRule();
      log.debug("当前行为风险策略配置的例外规则：{}", policyBehaviorIgnoreRule);
      List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigs = JSONObject.parseArray(policyBehaviorIgnoreRule,
          PolicyIgnoreRuleConfig.class);
      List<PolicyIgnoreRuleConfig> newPolicyIgnoreRuleConfigs = new ArrayList<>();
      for (PolicyIgnoreRuleConfig config : policyIgnoreRuleConfigs) {
        // 处理例外规则中配置的API资源ID | APP资源ID | 账号资源ID
        if (ruleClassEnum.equals(config.getIgnoreRuleClass())) {
          List<String> ignoreValueList = config.getIgnoreValueList();
          Set<String> newIgnoreValueSet = new HashSet<>();
          for (String v : ignoreValueList) {
            // 如果ids集合中包含当前ID，说明当前ID需要被删除，要解除当前关联关系
            if (ids.contains(v)) {
              PolicyIgnoreRelation policyIgnoreRelation = new PolicyIgnoreRelation()
                  .setPolicyId(policyFragility.getPolicyBehaviorId())
                  .setPolicyClass(PolicyClassEnum.BEHAVIOR)
                  .setIgnoreRuleClassEnum(ruleClassEnum)
                  .setAssetId(v);
              policyIgnoreRelations.add(policyIgnoreRelation);
              updateConfigFlag = true;
            } else {
              newIgnoreValueSet.add(v);
            }
          }
          if (CollUtil.isNotEmpty(newIgnoreValueSet)) {
            config.setIgnoreValueList(CollUtil.newArrayList(newIgnoreValueSet));
            newPolicyIgnoreRuleConfigs.add(config);
          }
        } else {
          newPolicyIgnoreRuleConfigs.add(config);
        }
      }
      // 如果当前策略配置需要更新，则更新例外规则配置
      if (updateConfigFlag) {
        policyFragility.setPolicyBehaviorIgnoreRule(JSONUtil.toJsonStr(newPolicyIgnoreRuleConfigs));
        this.baseMapper.updateById(policyFragility);
      }
    }

    // 如果绑定关联关系集合不为空，则删除APP资源ID或API资源ID绑定的关联关系
    if (CollUtil.isNotEmpty(policyIgnoreRelations)) {
      log.debug("需要删除的关联关系信息：{}", JSONObject.toJSONString(policyIgnoreRelations));
      this.policyResApiIgnoreRelationService.deletePolicyIgnoreRelation(policyIgnoreRelations);
    }
  }

}
