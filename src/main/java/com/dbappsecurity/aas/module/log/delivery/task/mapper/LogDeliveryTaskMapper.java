package com.dbappsecurity.aas.module.log.delivery.task.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTask;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskQuery;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 日志外送任务 Mapper 接口
 *
 * @author stream.shen
 * @createTime 2022/05/26 20:13:00
 */
@Mapper
public interface LogDeliveryTaskMapper extends BaseMapper<LogDeliveryTask> {

  /**
   * 日志外送任务 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   *
   * @author stream.shen
   * @date 2022/05/26 20:13:00
   */
  Page<LogDeliveryTaskVO> findLogDeliveryTaskPage(@Param("page") Page page, @Param("query") LogDeliveryTaskQuery query);

}
