package com.dbappsecurity.aas.module.risk.fragility.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIdsRule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 *
 *  Mapper 接口
 *
 *
 * @author lion.li

 * @createTime 2023/07/03 14:07:00
 */
@Mapper
public interface PolicyIdsRuleMapper extends BaseMapper<PolicyIdsRule> {

  void saveBatch(List<PolicyIdsRule> newIdsRules);

  @DS("clickhouse")
  List<String> findRiskFragilityIdList(@Param("policyFragilityId") String policyFragilityId, @Param("idsRuleId") String idsRuleId);

}
