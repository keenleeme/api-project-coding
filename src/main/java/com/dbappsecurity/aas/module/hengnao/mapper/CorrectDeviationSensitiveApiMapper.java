package com.dbappsecurity.aas.module.hengnao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationSensitiveApi;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 敏感API纠偏表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2024/04/09 16:01:00
 */
@Mapper
public interface CorrectDeviationSensitiveApiMapper extends BaseMapper<CorrectDeviationSensitiveApi> {

  /**
   * 敏感API纠偏表 分页查询
   *
   * @param page 分页对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2024/04/09 16:01:00
  */
    Page<CorrectDeviationSensitiveApi> findCorrectDeviationSensitiveApiPage(@Param("page") Page page);

}
