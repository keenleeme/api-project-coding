package com.dbappsecurity.aas.module.distributed.node;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 分布式节点表 Mapper 接口
 *
 * @author spike.wang
 * @createTime 2023/09/13 22:53:00
 */
@Mapper
public interface UserDistributedNodeMapper extends BaseMapper<UserDistributedNode> {

}
