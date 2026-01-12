package com.dbappsecurity.aas.module.agent.mapper;

import com.dbappsecurity.aas.module.agent.entity.AgentTagRelation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * Agent与标签关联关系 Mapper 接口
 *
 * @author spike.wang
 * @createTime 2025/05/20 15:18:00
 */
@Mapper
public interface AgentTagRelationMapper extends BaseMapper<AgentTagRelation> {

}
