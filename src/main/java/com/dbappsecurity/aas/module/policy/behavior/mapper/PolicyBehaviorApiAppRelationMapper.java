package com.dbappsecurity.aas.module.policy.behavior.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorApiAppRelation;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/**
 *
 * 行为策略指定API和App关联表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2023/02/14 12:31:00
 */
@Mapper
public interface PolicyBehaviorApiAppRelationMapper extends BaseMapper<PolicyBehaviorApiAppRelation> {

  /**
   * 获取enable行为策略关联的App主键集合
   *
   * @param
   * @return java.util.List<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2023/2/14 13:42
   */
  List<String> getPolicyEnableAppIdList();
}
