package com.dbappsecurity.aas.module.policy.behavior.service;


import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.notification.entity.config.PolicyNotificationGroupConfig;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyNotificationGroupRelation;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyNotificationGroupRelationMapper;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 策略与通知配置分组关联表 服务类
 *
 * @author stream.shen
 * @createTime 2023/02/02 16:30:00
 */
@Slf4j
@Service
public class PolicyNotificationGroupRelationService extends
    ServiceImpl<PolicyNotificationGroupRelationMapper, PolicyNotificationGroupRelation> {

  @Transactional
  public void savePolicyNotificationGroupRelation(String policyId, PolicyClassEnum policyClassEnum,
      String policyNotificationJsonStr) {

    this.deletePolicyNotificationGroupRelation(CollectionUtil.newArrayList(policyId), policyClassEnum);

    PolicyNotificationGroupConfig groupConfig = JSONObject.parseObject(policyNotificationJsonStr,
        PolicyNotificationGroupConfig.class);

    List<PolicyNotificationGroupRelation> relationList = CollectionUtil.unionDistinct(
        groupConfig.getDingtalkNotificationGroupIdList(), groupConfig.getSmsNotificationGroupIdList(),
        groupConfig.getMailNotificationGroupIdList()).stream().map(el -> {
      PolicyNotificationGroupRelation relation = new PolicyNotificationGroupRelation();
      relation.setNotificationGroupId(el);
      relation.setPolicyClass(policyClassEnum);
      relation.setPolicyId(policyId);
      return relation;
    }).collect(Collectors.toList());
    if (CollectionUtil.isNotEmpty(relationList)) {
      this.saveBatch(relationList);
    }
  }

  @Transactional
  public void deletePolicyNotificationGroupRelation(List<String> policyId, PolicyClassEnum policyClassEnum) {
    Wrapper<PolicyNotificationGroupRelation> deleteWrapper = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .in(PolicyNotificationGroupRelation::getPolicyId, policyId)
        .eq(PolicyNotificationGroupRelation::getPolicyClass, policyClassEnum).getWrapper();
    this.getBaseMapper().delete(deleteWrapper);

  }
}
