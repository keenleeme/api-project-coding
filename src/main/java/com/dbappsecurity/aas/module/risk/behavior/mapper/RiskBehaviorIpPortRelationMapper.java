package com.dbappsecurity.aas.module.risk.behavior.mapper;

import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpPortRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 行为风险映射ip和port关联关系表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2023/12/26 17:24:00
 */
@Mapper
public interface RiskBehaviorIpPortRelationMapper extends BaseMapper<RiskBehaviorIpPortRelation> {

  void insertBatchOnConflictDoNothing(@Param("relations") List<RiskBehaviorIpPortRelation> relations);

}
