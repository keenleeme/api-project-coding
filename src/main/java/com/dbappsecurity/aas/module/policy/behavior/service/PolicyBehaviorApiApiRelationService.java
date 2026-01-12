package com.dbappsecurity.aas.module.policy.behavior.service;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorApiApiRelation;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorApiAppRelation;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorApiConfig;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorApiConfig.PolicyBehaviorApiDimensionClassEnum;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorApiApiRelationMapper;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyBehaviorApiRelation;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


/**
 * 行为策略指定API和API关联表 服务类
 *
 * @author stream.shen
 * @createTime 2023/02/14 12:31:00
 */
@Slf4j
@Service
public class PolicyBehaviorApiApiRelationService extends
    ServiceImpl<PolicyBehaviorApiApiRelationMapper, PolicyBehaviorApiApiRelation> {

  private final ResApiMapper resApiMapper;

  private final PolicyBehaviorApiAppRelationService policyBehaviorApiAppRelationService;

  private final PolicyBehaviorMapper policyBehaviorMapper;

  public PolicyBehaviorApiApiRelationService(ResApiMapper resApiMapper,
      PolicyBehaviorApiAppRelationService policyBehaviorApiAppRelationService, PolicyBehaviorMapper policyBehaviorMapper) {
    this.resApiMapper = resApiMapper;
    this.policyBehaviorApiAppRelationService = policyBehaviorApiAppRelationService;
    this.policyBehaviorMapper = policyBehaviorMapper;
  }

  public void savePolicyBehaviorApiApiAndAppRelation(PolicyBehavior policyBehavior) {
    PolicyBehaviorApiConfig apiConfig = JSONObject.parseObject(policyBehavior.getPolicyBehaviorApi(),
        PolicyBehaviorApiConfig.class);
    if (PolicyBehaviorApiDimensionClassEnum.API_SPECIFY.equals(apiConfig.getApiDimensionClass())) {
      Wrapper<PolicyBehaviorApiApiRelation> deleteWrapper = new LambdaQueryChainWrapper<>(this.getBaseMapper()).eq(
          PolicyBehaviorApiApiRelation::getPolicyBehaviorId, policyBehavior.getPolicyBehaviorId()).getWrapper();
      this.getBaseMapper().delete(deleteWrapper);
      List<String> apiIdList = apiConfig.getApiIdList();
      if (CollectionUtil.isNotEmpty(apiIdList)) {
        List<PolicyBehaviorApiApiRelation> relationList = apiIdList.stream().map(el -> {
          PolicyBehaviorApiApiRelation relation = new PolicyBehaviorApiApiRelation();
          relation.setPolicyBehaviorId(policyBehavior.getPolicyBehaviorId());
          relation.setApiId(el);
          return relation;
        }).collect(Collectors.toList());
        this.saveBatch(relationList);
        Wrapper<PolicyBehaviorApiAppRelation> deleteWrapper2 = new LambdaQueryChainWrapper<>(
            this.policyBehaviorApiAppRelationService.getBaseMapper()).eq(
            PolicyBehaviorApiAppRelation::getPolicyBehaviorId, policyBehavior.getPolicyBehaviorId()).getWrapper();
        this.policyBehaviorApiAppRelationService.getBaseMapper().delete(deleteWrapper2);
        List<String> appIdList = new LambdaQueryChainWrapper<>(this.resApiMapper).select(ResApi::getAppId)
            .in(ResApi::getApiId, apiIdList).list().stream().map(ResApi::getAppId).distinct()
            .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(appIdList)) {
          List<PolicyBehaviorApiAppRelation> relation2List = appIdList.stream().map(el -> {
            PolicyBehaviorApiAppRelation relation = new PolicyBehaviorApiAppRelation();
            relation.setPolicyBehaviorId(policyBehavior.getPolicyBehaviorId());
            relation.setAppId(el);
            return relation;
          }).collect(Collectors.toList());
          this.policyBehaviorApiAppRelationService.saveBatch(relation2List);
        }
      }
    } else if (PolicyBehaviorApiDimensionClassEnum.APP.equals(apiConfig.getApiDimensionClass())) {
      Wrapper<PolicyBehaviorApiAppRelation> deleteWrapper2 = new LambdaQueryChainWrapper<>(
          this.policyBehaviorApiAppRelationService.getBaseMapper()).eq(
          PolicyBehaviorApiAppRelation::getPolicyBehaviorId, policyBehavior.getPolicyBehaviorId()).getWrapper();
      this.policyBehaviorApiAppRelationService.getBaseMapper().delete(deleteWrapper2);
      List<String> appIdList = apiConfig.getAppIdList();
      if (CollectionUtil.isNotEmpty(appIdList)) {
        List<PolicyBehaviorApiAppRelation> relation2List = appIdList.stream().map(el -> {
          PolicyBehaviorApiAppRelation relation = new PolicyBehaviorApiAppRelation();
          relation.setPolicyBehaviorId(policyBehavior.getPolicyBehaviorId());
          relation.setAppId(el);
          return relation;
        }).collect(Collectors.toList());
        this.policyBehaviorApiAppRelationService.saveBatch(relation2List);
      }
    }else {
      Wrapper<PolicyBehaviorApiApiRelation> deleteWrapper = new LambdaQueryChainWrapper<>(this.getBaseMapper()).eq(
          PolicyBehaviorApiApiRelation::getPolicyBehaviorId, policyBehavior.getPolicyBehaviorId()).getWrapper();
      this.getBaseMapper().delete(deleteWrapper);

      Wrapper<PolicyBehaviorApiAppRelation> deleteWrapper2 = new LambdaQueryChainWrapper<>(
          this.policyBehaviorApiAppRelationService.getBaseMapper()).eq(
          PolicyBehaviorApiAppRelation::getPolicyBehaviorId, policyBehavior.getPolicyBehaviorId()).getWrapper();
      this.policyBehaviorApiAppRelationService.getBaseMapper().delete(deleteWrapper2);
    }
  }


  public void deletePolicyBehaviorApiApiRelation(List<String> policyBehaviorIdList) {
    if (CollectionUtil.isNotEmpty(policyBehaviorIdList)) {
      Wrapper<PolicyBehaviorApiApiRelation> deleteWrapper = new LambdaQueryChainWrapper<>(this.getBaseMapper()).in(
          PolicyBehaviorApiApiRelation::getPolicyBehaviorId, policyBehaviorIdList).getWrapper();
      this.getBaseMapper().delete(deleteWrapper);
    }
  }

  /**
   * 更新行为风险指定API配置与API关联关系
   *
   * @param resApiIds API资源ID集合
   *
   * @author zhen.li
   * @date 2023/3/27 13:57
   */
  public void handlePolicyBehaviorApiApiRelation(List<String> resApiIds) {
  this.updatePolicyBehaviorApiRelation(resApiIds, PolicyBehaviorApiDimensionClassEnum.API_SPECIFY);
  }

  /**
   * 更新行为风险指定API配置与APP关联关系
   *
   * @param resAppIds APP资源ID集合
   *
   * @author zhen.li
   * @date 2023/3/27 15:00
   */
  public void handlePolicyBehaviorApiAppRelation(List<String> resAppIds) {
    this.updatePolicyBehaviorApiRelation(resAppIds, PolicyBehaviorApiDimensionClassEnum.APP);
  }

  /**
   * 更新行为风险策略配置指定API规则配置信息
   *
   * @param ids           资产id集合
   * @param apiDimensionClassEnum 例外规则类型
   *
   * @author zhen.li
   * @date 2023/3/27 16:10
   */
  private void updatePolicyBehaviorApiRelation(List<String> ids, PolicyBehaviorApiDimensionClassEnum apiDimensionClassEnum) {
    // 获取所有指定了API的风险策略配置
    List<PolicyBehaviorVO> policyBehaviorVOList = policyBehaviorMapper.findPolicyBehaviorWithApiRule();
    log.debug("获取所有行为风险策略配置的指定API规则：{}", JSONObject.toJSONString(policyBehaviorVOList));

    // 需要删除的脆弱性风险与APP资源ID或API资源ID绑定的关联关系
    List<PolicyBehaviorApiRelation> policyBehaviorApiRelations = new ArrayList<>();
    // 遍历策略
    for (PolicyBehaviorVO policyBehaviorVO : policyBehaviorVOList) {
      // 是否需要更新指定API规则配置标识
      boolean updateConfigFlag = false;
      // 指定API规则
      String policyBehaviorApi = policyBehaviorVO.getPolicyBehaviorApi();
      log.debug("当前行为风险策略配置的指定API规则：{}", policyBehaviorApi);
      PolicyBehaviorApiConfig config = JSONObject.parseObject(policyBehaviorApi, PolicyBehaviorApiConfig.class);

      // 处理例外规则中配置的API资源ID | APP资源ID
      if (apiDimensionClassEnum.equals(config.getApiDimensionClass())) {
        List<String> list = apiDimensionClassEnum.equals(PolicyBehaviorApiDimensionClassEnum.API_SPECIFY) ? config.getApiIdList() : config.getAppIdList();
        List<String> newValueList = new ArrayList<>();
        for (String v : list) {
          // 如果ids集合中包含当前ID，说明当前ID需要被删除，要解除当前关联关系
          if (ids.contains(v)) {
            PolicyBehaviorApiRelation policyBehaviorApiRelation = new PolicyBehaviorApiRelation()
                .setPolicyId(policyBehaviorVO.getPolicyBehaviorId())
                .setPolicyBehaviorApiDimensionClassEnum(apiDimensionClassEnum)
                .setAssetId(v);
            policyBehaviorApiRelations.add(policyBehaviorApiRelation);
            updateConfigFlag = true;
          } else {
            newValueList.add(v);
          }
        }
        if (apiDimensionClassEnum.equals(PolicyBehaviorApiDimensionClassEnum.API_SPECIFY)) {
          config.setApiIdList(newValueList);
        } else {
          config.setAppIdList(newValueList);
        }
        if (CollUtil.isEmpty(newValueList)) {
          config.setApiDimensionClass(PolicyBehaviorApiDimensionClassEnum.NONE);
        }
      }
      // 如果当前策略配置需要更新，则更新例外规则配置
      if (updateConfigFlag) {
        policyBehaviorVO.setPolicyBehaviorApi(JSONUtil.toJsonStr(config));
        policyBehaviorMapper.updateById(policyBehaviorVO);
      }
    }

    // 如果绑定关联关系集合不为空，则删除APP资源ID或API资源ID绑定的关联关系
    if (CollUtil.isNotEmpty(policyBehaviorApiRelations)) {
      log.debug("需要删除的关联关系信息：{}", JSONObject.toJSONString(policyBehaviorApiRelations));
      deletePolicyApiRelation(policyBehaviorApiRelations);
    }
  }

  private void deletePolicyApiRelation(List<PolicyBehaviorApiRelation> policyBehaviorApiRelations) {
    for (PolicyBehaviorApiRelation behaviorApiRelation : policyBehaviorApiRelations) {
      PolicyBehaviorApiDimensionClassEnum apiDimensionClassEnum = behaviorApiRelation.getPolicyBehaviorApiDimensionClassEnum();
      log.debug("指定API规则类型：{}", apiDimensionClassEnum.getValue());
      switch (apiDimensionClassEnum) {
        case API_SPECIFY:
          // 对API指定API规则关联关系进行删除
          LambdaQueryWrapper<PolicyBehaviorApiApiRelation> wrapper = new LambdaQueryWrapper<>();
          wrapper.eq(PolicyBehaviorApiApiRelation::getPolicyBehaviorId, behaviorApiRelation.getPolicyId())
              .eq(PolicyBehaviorApiApiRelation::getApiId, behaviorApiRelation.getAssetId());
          int deleteNum = this.baseMapper.delete(wrapper);
          log.debug("删除的API指定API规则关联关系数量：{}", deleteNum);
          continue;
        case APP:
          // 对APP指定API规则关联关系进行删除
          LambdaQueryWrapper<PolicyBehaviorApiAppRelation> wrapper2 = new LambdaQueryWrapper<>();
          wrapper2.eq(PolicyBehaviorApiAppRelation::getPolicyBehaviorId, behaviorApiRelation.getPolicyId())
              .eq(PolicyBehaviorApiAppRelation::getAppId, behaviorApiRelation.getAssetId());
          int deleteNum2 = policyBehaviorApiAppRelationService.getBaseMapper().delete(wrapper2);
          log.debug("删除的APP指定API规则关联关系数量：{}", deleteNum2);
      }
    }
  }

}
