package com.dbappsecurity.aas.module.policy.behavior.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyResAccountIgnoreRelation;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/**
 *
 * 策略与ACCOUNT资源例外关联表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2023/02/15 11:13:00
 */
@Mapper
public interface PolicyResAccountIgnoreRelationMapper extends BaseMapper<PolicyResAccountIgnoreRelation> {
  List<String> findEnablePolicyIgnoreRuleAccountIdList();
}
