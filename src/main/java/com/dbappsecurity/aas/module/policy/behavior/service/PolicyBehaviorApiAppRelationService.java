package com.dbappsecurity.aas.module.policy.behavior.service;


import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorApiAppRelation;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorApiAppRelationMapper;
import java.util.List;
import org.springframework.stereotype.Service;


/**
 *
 * 行为策略指定API和App关联表 服务类
 *
 *
 * @author stream.shen

 * @createTime 2023/02/14 12:31:00
 */
@Service
public class PolicyBehaviorApiAppRelationService extends ServiceImpl<PolicyBehaviorApiAppRelationMapper, PolicyBehaviorApiAppRelation> {

  public void deletePolicyBehaviorApiAppRelation(List<String> policyBehaviorIdList){
    if(CollectionUtil.isNotEmpty(policyBehaviorIdList)){
      Wrapper<PolicyBehaviorApiAppRelation> deleteWrapper = new LambdaQueryChainWrapper<>(this.getBaseMapper()).in(
          PolicyBehaviorApiAppRelation::getPolicyBehaviorId, policyBehaviorIdList).getWrapper();
      this.getBaseMapper().delete(deleteWrapper);
    }
  }

}
