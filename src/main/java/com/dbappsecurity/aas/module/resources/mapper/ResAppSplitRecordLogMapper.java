package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRecordLog;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRecordLogQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRecordLogVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 应用拆分记录 Mapper 接口
 *
 *
 * @author yunke.cao

 * @createTime 2025/07/04 14:07:00
 */
@Mapper
public interface ResAppSplitRecordLogMapper extends BaseMapper<ResAppSplitRecordLog> {

  /**
   * 获取应用拆分记录列表
   *
   * @param page 分页数据
   * @param query 应用拆分记录查询条件
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.resources.entity.ResAppSplitRecordLogVO>
   * @author yunke.cao
   * @date 2025/7/4 14:48
   */
  Page<ResAppSplitRecordLogVO> findResAppSplitRecordLog(@Param("page") Page<ResAppSplitRecordLogVO> page, @Param("query") ResAppSplitRecordLogQuery query);
}
