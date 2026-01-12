package com.dbappsecurity.aas.module.risk.fragility.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyResApiIgnoreRelation;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 策略与API资源例外关联表 Mapper 接口
 *
 *
 * @author zhen.li

 * @createTime 2023/01/10 16:11:00
 */
@Mapper
public interface PolicyResApiIgnoreRelationMapper extends BaseMapper<PolicyResApiIgnoreRelation> {

  List<String> findEnablePolicyIgnoreRuleApiIdList();

  void insertOrDoNothingPolicyIgnoreRuleApiIdList(@Param("policyResApiIgnoreRelations") List<PolicyResApiIgnoreRelation> policyResApiIgnoreRelations);

}
