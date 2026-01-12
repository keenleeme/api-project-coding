package com.dbappsecurity.aas.module.policy.behavior.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyNotificationGroupRelation;
import org.apache.ibatis.annotations.Mapper;

/**
 *
 * 策略与通知配置分组关联表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2023/02/02 16:30:00
 */
@Mapper
public interface PolicyNotificationGroupRelationMapper extends BaseMapper<PolicyNotificationGroupRelation> {
}
