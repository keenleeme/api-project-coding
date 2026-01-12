package com.dbappsecurity.aas.module.resources.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.resources.entity.ResAppUpdateData;
import com.dbappsecurity.aas.module.resources.mapper.ResAppUpdateDataMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 应用资源更新数据 - 临时/staging 表 服务
 *
 * @author zhen.li
 * @createTime 2025/11/26 15:35:00
 */
@Slf4j
@Service
public class ResAppUpdateDataService extends ServiceImpl<ResAppUpdateDataMapper, ResAppUpdateData> {

  /**
   * 若不存在则创建批次分区
   *
   * @param batchId 批次ID
   *
   * @author zhen.li
   * @date 2025/11/26 15:41
   */
  public void createBatchPartitionIfNotExists(String batchId) {
    this.baseMapper.createBatchPartitionIfNotExists(batchId);
    log.info("创建/存在 临时表分区: t_res_app_update_data_p_{}", batchId);
  }

  /**
   * 统一更新主表 t_res_app 资源表
   *
   * @param batchId 批次ID
   *
   * @author zhen.li
   * @date 2025/11/26 15:42
   */
  public void batchUpdateResApp(String batchId, int limit, int offset) {
    int updated = this.baseMapper.batchUpdateResApp(batchId, limit, offset);
    log.info("统一更新 t_res_app 完成，batchId={}，更新行数={}", batchId, updated);
  }

  /**
   * 删除批次分区
   *
   * @param batchId 批次ID
   *
   * @author zhen.li
   * @date 2025/11/26 15:42
   */
  public void dropBatchPartition(String batchId) {
    this.baseMapper.dropBatchPartition(batchId);
    log.info("删除临时表分区: t_res_app_update_data_p_{}", batchId);
  }

}