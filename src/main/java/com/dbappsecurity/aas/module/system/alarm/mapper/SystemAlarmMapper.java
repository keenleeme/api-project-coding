package com.dbappsecurity.aas.module.system.alarm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarm;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmQuery;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 系统告警 Mapper 接口
 *
 *
 * @author spike.wang

 * @createTime 2022/05/30 21:47:00
 */
@Mapper
public interface SystemAlarmMapper extends BaseMapper<SystemAlarm> {
  /**
   * 系统告警 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2022/06/01 17:26:00
   */
  Page<SystemAlarmVO> findSystemAlarmPage(@Param("page") Page page, @Param("query") SystemAlarmQuery query);

}
