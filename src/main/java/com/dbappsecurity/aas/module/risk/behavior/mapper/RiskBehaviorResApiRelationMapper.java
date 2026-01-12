package com.dbappsecurity.aas.module.risk.behavior.mapper;

import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorResApiRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/**
 * 行为风险与API资源关联表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2024/09/14 17:10:00
 */
@Mapper
public interface RiskBehaviorResApiRelationMapper extends BaseMapper<RiskBehaviorResApiRelation> {

  /**
   * 查询没有关联API资源的行为风险ID集合
   *
   * @return java.util.List<java.lang.String>
   * @author zhen.li
   * @date 2024/11/14 14:16
  */
  List<String> findRiskBehaviorIdWithoutResApiRelation();

}
