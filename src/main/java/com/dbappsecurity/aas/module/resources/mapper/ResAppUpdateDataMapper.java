package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.resources.entity.ResAppUpdateData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 应用资源更新数据表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2025/11/26 15:41:00
 */
@Mapper
public interface ResAppUpdateDataMapper extends BaseMapper<ResAppUpdateData> {

  void createBatchPartitionIfNotExists(@Param("batchId") String batchId);

  int batchUpdateResApp(@Param("batchId") String batchId, @Param("limit") int limit, @Param("offset") int offset);

  void dropBatchPartition(@Param("batchId") String batchId);

}