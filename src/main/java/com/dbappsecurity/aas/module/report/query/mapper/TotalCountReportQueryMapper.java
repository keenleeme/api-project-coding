package com.dbappsecurity.aas.module.report.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 总数相关的报表Mapper
 *
 * @author stream.shen
 * @ClassName TotalCountReportQueryMapper.java
 * @createTime 2022/6/23 19:09:00
 */
@Mapper
@DS("clickhouse")
public interface TotalCountReportQueryMapper {

  /**
   * 获取指定api的访问数量
   *
   * @param startTime       起始时间(Unix微妙)
   * @param endTime         起始时间(Unix微妙)
   * @param apiIdList       API主键ID集合
   *
   * @return java.lang.Long 访问数量
   *
   * @Param("isAlarm") YesNoEnum isAlarm
   * @author stream.shen
   * @date 2022/8/22 10:17
   */
  Long apiAccessIpCount(@Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("apiIdList") List<String> apiIdList);

  /**
   * 获取指定API的告警数量
   *
   * @param startTime                 起始时间(Unix微妙)
   * @param endTime                   起始时间(Unix微妙)
   * @param apiIdList       API主键ID集合
   *
   * @return java.lang.Long 告警数量
   *
   * @author spike.wang
   * @date 2023/1/10 14:57
   */
  Long apiAlarmCount(@Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("apiIdList") List<String> apiIdList);

}
