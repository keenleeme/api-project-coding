package com.dbappsecurity.aas.module.report.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ResLifeCycleVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyRepairedDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * API资产综合统计分析报表Mapper
 *
 * @author zhen.li
 * @ClassName ResApiOverallReportQueryMapper.java
 * @createTime 2023/3/15 9:58:00
 */
@Mapper
public interface ResApiOverallReportQueryMapper {

  /**
   * API数量
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/15 10:03
   */
  @DS("clickhouse")
  Long findResApiNum(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * API生命周期分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ResLifeCycleVO>
   *
   * @author zhen.li
   * @date 2023/3/15 10:20
   */
  @DS("clickhouse")
  List<ResLifeCycleVO> findResApiLifeCycleDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * API返回类型分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/15 10:56
   */
  @DS("clickhouse")
  List<ReportChart> findResApiContentTypeDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * API暴露数据标签分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/21 14:29
   */
  @DS("clickhouse")
  List<DataTagNameVO> findResApiExposedDataTagDistribution(@Param("query") ReportQueryDTO reportQueryDTO,@Param("startTime") LocalDateTime startTime,
      @Param("endTime") LocalDateTime endTime);

  /**
   * API访问量走势分析
   *
   * @param startTime	    开始时间
   * @param endTime	      结束时间
   * @param intervalXUnit	用于实现趋势图时间间隔的sql片段
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2024/6/6 14:02
   */
  @DS("clickhouse")
  List<TrendVO> findResApiVisitNumTrend(
      @Param("authAppIdQueryConditionList") List<AppIdQueryCondition> authAppIdQueryConditionList,
      @Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("intervalXUnit") String intervalXUnit);

  /**
   * API暴露数据量走势
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   *
   * @return java.util.List<com.dbappsecurity.aas.module.audit.log.entity.AlarmLog>
   *
   * @author zhen.li
   * @date 2023/3/15 16:02
   */
  @DS("clickhouse")
  List<AlarmLog> findResApiExposedDataTagNumTrend(@Param("startTime") Long startTime,
      @Param("endTime") Long endTime);

  /**
   * API包含数据标签的审计日志条数
   *
   * @param startTime	开始时间
   * @param endTime	  开始时间
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/4/20 17:14
   */
  @DS("clickhouse")
  Long findResApiExposedDataTagNumCount(@Param("startTime") Long startTime,
      @Param("endTime") Long endTime);

  /**
   * 风险API等级分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/15 16:09
   */
  @DS("clickhouse")
  List<RiskPolicyDistributionVO> findRiskApiLevelDistribution(@Param("query") ReportQueryDTO query);

  /**
   * 风险API策略分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/15 16:17
   */
  List<RiskPolicyDistributionVO> findRiskApiPolicyDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * API脆弱性修复统计
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyRepairedDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/15 16:23
   */
  @DS("clickhouse")
  List<RiskPolicyRepairedDistributionVO> findResApiFragilityRepairedSummary(@Param("query") ReportQueryDTO reportQueryDTO);

}
