package com.dbappsecurity.aas.module.datatag.mapper;

import com.dbappsecurity.aas.module.datatag.entity.DataTagCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.datatag.entity.DataTagCategoryGradeRelation;
import com.dbappsecurity.aas.module.datatag.entity.DataTagCategorySelectVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.ArrayList;

/**
 *
 * 数据标签分类 Mapper 接口
 *
 *
 * @author zhen.li

 * @createTime 2022/12/22 15:17:00
 */
@Mapper
public interface DataTagCategoryMapper extends BaseMapper<DataTagCategory> {

  /**
   * 获取数据标签分类下拉选择器
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagCategorySelectVO>
   * @author zhen.li
   * @date 2022/12/26 14:20
  */
  ArrayList<DataTagCategorySelectVO> findDataTagCategorySelect();

  /**
   * 获取数据标签分类ID
   *
   * @param templateId 数据标签分类分级模板ID
   * @param dataTagId	数据标签名称
   * @author zhen.li
   * @date 2022/12/27 16:31
  */
  DataTagCategoryGradeRelation findDataTagCategoryId(@Param("templateId") String templateId, @Param("dataTagId") String dataTagId);

}
