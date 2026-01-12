package com.dbappsecurity.aas.module.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobQuery;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 定时任务表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2023/02/21 16:32:00
 */
@Mapper
public interface ScheduleJobMapper extends BaseMapper<ScheduleJob> {

  /**
   * 定时任务表 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2023/02/21 16:32:00
  */
    Page<ScheduleJobVO> findScheduleJobPage(@Param("page") Page page, @Param("query") ScheduleJobQuery query);

}
