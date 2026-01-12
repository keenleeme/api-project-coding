package com.dbappsecurity.aas.module.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLog;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLogQuery;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLogVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 定时任务日志记录表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2023/02/21 16:32:00
 */
@Mapper
public interface ScheduleJobLogMapper extends BaseMapper<ScheduleJobLog> {

  /**
   * 定时任务日志记录表 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2023/02/21 16:32:00
  */
    Page<ScheduleJobLogVO> findScheduleJobLogPage(@Param("page") Page page, @Param("query") ScheduleJobLogQuery query);

}
