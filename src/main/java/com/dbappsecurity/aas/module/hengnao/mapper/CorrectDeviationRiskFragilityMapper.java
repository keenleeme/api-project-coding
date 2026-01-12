package com.dbappsecurity.aas.module.hengnao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationRiskFragility;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationRiskFragilityQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 风险行为纠偏表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2024/04/09 10:01:00
 */
@Mapper
public interface CorrectDeviationRiskFragilityMapper extends BaseMapper<CorrectDeviationRiskFragility> {

  /**
   * 风险行为纠偏表 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2024/04/09 10:01:00
  */
    Page<CorrectDeviationRiskFragility> findCorrectDeviationRiskFragilityPage(@Param("page") Page page, @Param("query") CorrectDeviationRiskFragilityQuery query);

}
