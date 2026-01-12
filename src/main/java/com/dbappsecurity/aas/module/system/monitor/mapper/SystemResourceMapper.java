package com.dbappsecurity.aas.module.system.monitor.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmDto;
import com.dbappsecurity.aas.module.system.monitor.entity.SystemResource;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.system.monitor.entity.SystemResourceItemValueDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * system_resource Mapper 接口
 * @author lion.li

 * @createTime 2023/09/15 15:55:00
 */
@Mapper
@DS("clickhouse")
public interface SystemResourceMapper extends BaseMapper<SystemResource> {
  /**
   * 查询各指标数据
   * @param item item
   * @param startTime startTime
   * @param endTime endTime
   * @return List
   */
  List<SystemResourceItemValueDto> findItem(@Param("item")String item, @Param("startTime")Long startTime, @Param("endTime")Long endTime,@Param("interval")long interval);

  /**
   * 查询网卡名称list
   * @param startTime startTime
   * @param endTime endTime
   * @return ArrayList
   */
  ArrayList<String> findNetNameList(@Param("startTime")long startTime ,@Param("endTime")long endTime);

  /**
   *
   * 统计生成系统告警
   *
   * @param cpuSystemAlarmEnable	cpu系统告警开关
   * @param cpuUsageThreshold cpu系统告警触发阈值
   * @param cpuSystemAlarmLevel	cpu系统告警等级
   * @param memorySystemAlarmEnable	内存系统告警开关
   * @param memoryUsageThreshold	内存系统告警触发阈值
   * @param memorySystemAlarmLevel	内存系统告警等级
   * @param diskSystemAlarmEnable	磁盘系统告警开关
   * @param diskUsageThreshold	磁盘系统告警触发阈值
   * @param diskSystemAlarmLevel	磁盘系统告警等级
   * @param intervalPeriod	统计周期
   * @param startTime	起始时间
   * @param endTime	结束时间
   * @param resultHandler	流式处理器
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/3/18 18:21
   */
  void generateSystemAlarm(
          @Param("cpuSystemAlarmEnable") boolean cpuSystemAlarmEnable,
          @Param("cpuUsageThreshold") Integer cpuUsageThreshold,
          @Param("cpuSystemAlarmLevel") Integer cpuSystemAlarmLevel,
          @Param("memorySystemAlarmEnable") boolean memorySystemAlarmEnable,
          @Param("memoryUsageThreshold") Integer memoryUsageThreshold,
          @Param("memorySystemAlarmLevel") Integer memorySystemAlarmLevel,
          @Param("diskSystemAlarmEnable") boolean diskSystemAlarmEnable,
          @Param("diskUsageThreshold") Integer diskUsageThreshold,
          @Param("diskSystemAlarmLevel") Integer diskSystemAlarmLevel,
          @Param("intervalPeriod") Integer intervalPeriod,
          @Param("startTime") Integer startTime, @Param("endTime") Integer endTime, ResultHandler<SystemAlarmDto> resultHandler);
}
