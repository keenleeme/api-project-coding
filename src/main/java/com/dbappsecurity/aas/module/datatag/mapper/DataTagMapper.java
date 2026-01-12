package com.dbappsecurity.aas.module.datatag.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.datatag.entity.*;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 数据标签 Mapper 接口
 *
 *
 * @author zhen.li

 * @createTime 2022/12/22 15:17:00
 */
@Mapper
public interface DataTagMapper extends BaseMapper<DataTag> {

  /**
   * 获取数据标签列表
   *
   * @param page 分页数据
   * @param query 数据标签查询条件
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.datatag.entity.DataTagVO>
   * @author zhen.li
   * @date 2022/12/22 16:31
  */
  Page<DataTagVO> findDataTagList(@Param("page") Page<DataTagVO> page, @Param("query") DataTagQuery query);

  /**
   * 更新数据标签的分类信息
   *
   * @param dataTag	数据标签信息
   * @author zhen.li
   * @date 2022/12/28 15:22
  */
  void updateDataTagCategory(DataTag dataTag);

  /**
   * 获取数据标签被策略占用情况
   *
   * @param dataTagId	数据标签ID
   * @return java.util.List<com.dbappsecurity.aas.module.datatag.entity.DataTagOccupancyInfoBO>
   * @author zhen.li
   * @date 2023/2/14 11:28
  */
  List<DataTagOccupancyInfoBO> findDataTagOccupancyInfo(@Param("dataTagId") String dataTagId);

  /***
   * 通过接口查询API审计存储的数据去重条数
   *
   * @param dataTagName
   * @return java.util.List<com.dbappsecurity.aas.module.datatag.entity.DataTagNoRepeatDataVolumeBO>
   * @throws
   * @author dylan.zhang1
   * @date 2025/11/21 15:20
  */
  @DS("clickhouse")
  List<DataTagNoRepeatDataVolumeBO> getDataTagNoRepeatDataVolume(@Param("dataTagName") String dataTagName);

  /***
   * 通过接口查询API审计存储的数据时间范围(最大值和最小值）
   *
   * @param dataTagName
   * @return java.util.List<com.dbappsecurity.aas.module.datatag.entity.DataTagNoRepeatDataVolumeBO>
   * @throws
   * @author dylan.zhang1
   * @date 2025/11/21 15:20
   */
  @DS("clickhouse")
  DataTagNoRepeatDataVolumeBO getDataTagNoRepeatDataVolumeDateRange(@Param("dataTagName") String dataTagName);

}
