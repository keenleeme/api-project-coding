package com.dbappsecurity.aas.module.log.delivery.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfQuery;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 日志外送接口 Mapper 接口
 *
 * @author stream.shen
 * @createTime 2022/05/26 20:13:00
 */
@Mapper
public interface LogDeliveryInfMapper extends BaseMapper<LogDeliveryInf> {

  /**
   * 日志外送接口 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   *
   * @author stream.shen
   * @date 2022/05/26 20:13:00
   */
  Page<LogDeliveryInfVO> findLogDeliveryInfPage(@Param("page") Page page, @Param("query") LogDeliveryInfQuery query);

}
