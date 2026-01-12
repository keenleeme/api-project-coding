package com.dbappsecurity.aas.module.dict.person.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.dict.person.entity.DictPerson;
import com.dbappsecurity.aas.module.dict.person.entity.DictPersonQuery;
import com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 人员信息字典 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2022/05/12 09:40:00
 */
@Mapper
public interface DictPersonMapper extends BaseMapper<DictPerson> {

  /**
   * 人员信息字典 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2022/05/12 09:40:00
  */
  Page<DictPersonVO> findDictPersonPage(@Param("page") Page page, @Param("query") DictPersonQuery query);

  /**
   * 查询人员信息最大更新时间，用于后续新数据判定
   *
   * @return java.time.LocalDateTime 人员信息表最大更新时间
   *
   * @author spike.wang
   * @date 2023/12/13 11:01
   */
  LocalDateTime findMaxUpdateTime();

}
