package com.dbappsecurity.aas.module.datatag.mapper;

import com.dbappsecurity.aas.module.datatag.entity.DataTagGrade;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.datatag.entity.DataTagGradeSelectVO;
import com.dbappsecurity.aas.module.datatag.entity.DataTagGradeVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;

/**
 *
 * 数据标签分级 Mapper 接口
 *
 *
 * @author zhen.li

 * @createTime 2022/12/22 15:17:00
 */
@Mapper
public interface DataTagGradeMapper extends BaseMapper<DataTagGrade> {

  /**
   * 获取数据标签分级下拉选择器
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagGradeSelectVO>
   * @author zhen.li
   * @date 2022/12/26 14:11
  */
  ArrayList<DataTagGradeSelectVO> findDataTagGradeSelect();

  /**
   * 获取列表数据标签分级
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagGradeVO>
   * @author zhen.li
   * @date 2022/12/26 15:47
  */
  ArrayList<DataTagGradeVO> findDataTagGradeList();

}
