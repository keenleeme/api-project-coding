package com.dbappsecurity.aas.module.report.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ResApiRiskPolicyQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResApiRiskPolicyVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleInfoAggregationVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * API资产单个统计分析报表mapper
 *
 * @author zhen.li
 * @ClassName ResApiSingleReportQueryMapper.java
 * @createTime 2023/3/16 9:32:00
 */
@Mapper
public interface ResApiSingleReportQueryMapper {

  /**
   * API暴露数据标签分布
   *
   * @param query 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/20 13:59
   */
  @DS("clickhouse")
  List<DataTagNameVO> findSingleResApiExposedDataTagDistribution(@Param("query") ReportQueryDTO query);

  /**
   * API暴露数据量走势
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   * @param query     查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.audit.log.entity.AlarmLog>
   *
   * @author zhen.li
   * @date 2023/3/20 14:00
   */
  @DS("clickhouse")
  List<AlarmLog> findSingleResApiExposedDataTagNumTrend(@Param("startTime") Long startTime,
      @Param("endTime") Long endTime, @Param("query") ReportQueryDTO query);

  /**
   * 单个API访问量走势分析
   *
   * @param startTime	    开始时间
   * @param endTime	      结束时间
   * @param intervalXUnit	用于实现趋势图时间间隔的sql片段
   * @param query	        查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2024/5/30 19:40
   */
  @DS("clickhouse")
  List<TrendVO> findSingleResApiVisitNumTrend(@Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("intervalXUnit") String intervalXUnit, @Param("query") ReportQueryDTO query);

  /**
   * API风险等级分布
   *
   * @param query 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/21 11:12
   */
  @DS("clickhouse")
  List<RiskPolicyDistributionVO> findSingleRiskApiLevelDistribution(@Param("query") ReportQueryDTO query);

  /**
   * API风险状态分布
   *
   * @param query 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleInfoAggregationVO>
   *
   * @author zhen.li
   * @date 2023/3/20 14:00
   */
  @DS("clickhouse")
  List<RiskFragilityHandleInfoAggregationVO> findSingleRiskApiHandleStatusDistribution(
      @Param("query") ReportQueryDTO query);

  /**
   * API脆弱性清单
   *
   * @param query 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityVO>
   *
   * @author zhen.li
   * @date 2023/3/20 14:15
   */
  @DS("clickhouse")
  Page<ResApiRiskPolicyVO> findResApiRiskFragilityList(@Param("page") Page<ResApiRiskPolicyVO> page,
      @Param("query") ResApiRiskPolicyQuery query);


}
