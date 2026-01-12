package com.dbappsecurity.aas.module.datatag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.datatag.entity.DataTagBusiness;
import com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessQuery;
import com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 业务数据标签表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2024/07/18 20:31:00
 */
@Mapper
public interface DataTagBusinessMapper extends BaseMapper<DataTagBusiness> {

  /**
   * 查询业务数据标签列表
   *
   * @param page  分页数据
   * @param query 业务数据标签查询对象
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO>
   *
   * @author zhen.li
   * @date 2024/7/19 10:01
   */
  Page<DataTagBusinessVO> findDataTagBusinessList(@Param("page") Page<DataTagBusinessVO> page,
      @Param("query") DataTagBusinessQuery query);

}
