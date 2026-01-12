package com.dbappsecurity.aas.module.report.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIpPortQueryCondition;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 应用分析报表mapper
 *
 * @author stream.shen
 * @ClassName ResAppAnalyseReportQueryMapper.java
 * @createTime 2023/3/15 15:27:00
 */
@Mapper
@DS("clickhouse")
public interface ResAppAnalyseReportQueryMapper {

  /**
   * 资产暴露面分析-应用访问量趋势
   *
   * @param startTime	起始时间
   * @param endTime	结束时间
   * @param appId	应用Id 查询条件集合
   * @param authAppIdList	应用权限范围
   * @param intervalXUnit	用于实现趋势图时间间隔的sql片段
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   * @throws
   * @author stream.shen
   * @date 2023/3/16 14:25
  */
  List<TrendVO> resAppVisitNumTrend(@Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("appId") String appId,
      @Param("authAppIdList") List<String> authAppIdList,
      @Param("intervalXUnit") String intervalXUnit);

  /**
   * 统计应用数量
   *
   * @param authAppIdList	应用权限限制应用主键ID集合
   * @return java.lang.Long
   * @throws
   * @author stream.shen
   * @date 2025/10/29 19:20
  */
  Long resAppNum(@Param("authAppIdList") List<String> authAppIdList);

}
