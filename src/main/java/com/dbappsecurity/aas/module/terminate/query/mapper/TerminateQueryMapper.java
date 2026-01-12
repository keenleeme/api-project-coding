package com.dbappsecurity.aas.module.terminate.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 查询性能提升 终止查询Mapper
 *
 * @author zhen.li
 * @ClassName TerminateQueryMapper.java
 * @createTime 2023/12/4 11:05:00
 */
@Mapper
public interface TerminateQueryMapper {

  @DS("clickhouse")
  void killCkQuery(@Param("requestId") String requestId);

  List<Map<String, Object>> findPgPidQuery(@Param("requestId") String requestId);

  boolean cancelPgQuery(@Param("pid") Integer pid);

}
