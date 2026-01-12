package com.dbappsecurity.aas.module.hengnao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApi;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApiQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * API纠偏表 Mapper 接口
 *
 * @author stream.shen
 * @createTime 2024/04/08 20:04:00
 */
@Mapper
public interface CorrectDeviationApiMapper extends BaseMapper<CorrectDeviationApi> {

  /**
   * API纠偏表 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   *
   * @author stream.shen
   * @date 2024/04/09 10:01:00
   */
  Page<CorrectDeviationApi> findCorrectDeviationApiPages(@Param("page") Page page,
      @Param("query") CorrectDeviationApiQuery query);

}
