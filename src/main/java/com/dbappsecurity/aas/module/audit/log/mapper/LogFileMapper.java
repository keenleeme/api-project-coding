package com.dbappsecurity.aas.module.audit.log.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.audit.log.entity.FileLog;
import com.dbappsecurity.aas.module.audit.log.entity.LogFileQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogFileVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper 接口
 *
 * @author stream.shen
 * @createTime 2022/04/28 09:39:00
 */
@Mapper
@DS("clickhouse")
public interface LogFileMapper extends BaseMapper<FileLog> {

  /**
   * 文件日志分页查询
   *
   * @param toMpPage 分页条件
   * @param logFile  查询条件
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.audit.log.entity.LogFileVO>
   *
   * @author stream.shen
   * @date 2022/7/8 11:22
   */
  Page<LogFileVO> findLogFilePage(@Param("page") Page toMpPage, @Param("query") LogFileQuery logFile);
}
