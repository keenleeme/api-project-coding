package com.dbappsecurity.aas.module.distributed.config.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncItem;
import com.dbappsecurity.aas.module.distributed.config.mapper.ConfigSyncItemMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 分布式配置同步项 服务类
 *
 * @author spike.wang
 * @createTime 2023/09/01 10:11:00
 */
@Service
public class ConfigSyncItemService extends ServiceImpl<ConfigSyncItemMapper, ConfigSyncItem> {


  /**
   * 列出所有需要同步的项目，可以为表、文件、功能。只要delete不为0，即认为需要同步，相当于查这张表的全表
   *
   * @return java.util.List<com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncItem> 需要同步的项目
   *
   * @author spike.wang
   * @date 2023/9/15 15:30
   */
  public List<ConfigSyncItem> listAvailable() {
    QueryWrapper<ConfigSyncItem> queryWrapper = new QueryWrapper<ConfigSyncItem>()
        .eq(ConfigSyncItem.DELETED, 0);

    return this.list(queryWrapper);
  }

  /**
   * 根据同步项类型和名称查找配置同步项
   *
   * @param syncItemType 同步项类型
   * @param syncItemName 同步项名称
   * @return com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncItem 配置同步项
   *
   * @author spike.wang
   * @date 2025-5-29 14:00
   */
  public ConfigSyncItem findBySyncTypeAndName(String syncItemType, String syncItemName) {
    QueryWrapper<ConfigSyncItem> queryWrapper = new QueryWrapper<ConfigSyncItem>()
        .eq("sync_item_type", syncItemType)
        .eq("sync_item_name", syncItemName)
        .eq(ConfigSyncItem.DELETED, 0);

    return this.getOne(queryWrapper, false);
  }


}
