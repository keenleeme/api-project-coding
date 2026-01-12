package com.dbappsecurity.aas.module.distributed.config.mapper;

import com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 分布式配置同步项 Mapper 接口
 *
 * @author spike.wang
 * @createTime 2023/09/01 10:11:00
 */
@Mapper
public interface ConfigSyncItemMapper extends BaseMapper<ConfigSyncItem> {


}
