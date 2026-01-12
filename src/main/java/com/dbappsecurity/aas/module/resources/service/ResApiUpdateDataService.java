package com.dbappsecurity.aas.module.resources.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.resources.entity.ResApiUpdateData;
import com.dbappsecurity.aas.module.resources.mapper.ResApiUpdateDataMapper;
import org.springframework.stereotype.Service;

/**
 * API资源更新数据服务类
 *
 * @author zhen.li
 * @ClassName ResApiUpdateDataService.java
 * @createTime 2025/11/25 15:54:00
 */
@Service
public class ResApiUpdateDataService extends ServiceImpl<ResApiUpdateDataMapper, ResApiUpdateData> {

  public void createBatchPartitionIfNotExists(String batchId) {
    this.baseMapper.createBatchPartitionIfNotExists(batchId);
  }

  public void batchUpdateResApiNoRepeatDataVolume(String batchId, int limit, int offset) {
    this.baseMapper.batchUpdateResApiNoRepeatDataVolume(batchId, limit, offset);
  }

  public void batchUpdateResApi(String batchId, int limit, int offset) {
    this.baseMapper.batchUpdateResApi(batchId, limit, offset);
  }

  public void dropBatchPartition(String batchId) {
    this.baseMapper.dropBatchPartition(batchId);
  }

}