package com.dbappsecurity.aas.module.report.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.report.query.entity.AccessFlowDirectionVO;
import com.dbappsecurity.aas.module.report.query.entity.AlarmDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.MaxAlarmNumSipVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.RiskTrendStatisticsVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAppQuery;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart;
import java.util.ArrayList;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 首页的报表Mapper
 *
 * @author stream.shen
 * @ClassName TotalCountReportQueryMapper.java
 * @createTime 2022/6/23 19:09:00
 */
@Mapper
@DS("clickhouse")
public interface FrontPageQueryMapper {

  /**
   * 风险数最大的20个IP
   *
   * @param sip	源IP
   * @param startTime 开始时间
   * @param endTime	结束时间
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.MaxAlarmNumSipVO>
   * @author zhen.li
   * @date 2022/11/24 16:21
   */
  List<MaxAlarmNumSipVO> maxAlarmNumSipTop20(@Param("sip") String sip,
      @Param("startTime") Long startTime,
      @Param("endTime") Long endTime);

  /**
   * 获取访问流向数据连接集合
   *
   * @param sip	源IP
   * @param startTime 开始时间
   * @param endTime	结束时间
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.AccessFlowLink>
   * @author zhen.li
   * @date 2022/11/24 17:04
   */
  List<AccessFlowDirectionVO> findAccessFlowDirection(@Param("sip") String sip,
      @Param("startTime") Long startTime,
      @Param("endTime") Long endTime);

  /**
   * 脆弱性风险新增趋势统计
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskTrendStatisticsVO>
   *
   * @author zhen.li
   * @date 2023/2/6 11:26
   */
  List<RiskTrendStatisticsVO> findNewRiskFragilityTrend();

  /**
   * 行为风险新增趋势统计
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskTrendStatisticsVO>
   *
   * @author zhen.li
   * @date 2023/2/6 11:27
   */
  List<RiskTrendStatisticsVO> findNewRiskBehaviorTrend();

  /**
   * 统计API生命周期分布
   *
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 11:31
   */
  ArrayList<ReportChart> findResApiLifeCycleDistribution();

  /**
   * 应用生命周期分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   * @throws
   * @author stream.shen
   * @date 2022/11/24 9:44
   */
  ArrayList<ReportChart> findResAppLifeCycleDistribution();

  /**
   * 统计请求敏感数据特征分布
   *
   *
   * @return com.dbappsecurity.aas.module.resources.entity.chart.ReportChart
   *
   * @author zhen.li
   * @date 2022/11/23 14:07
   */
  List<ReportChart>  findResApiReqSensitiveDataDistribution();

  /**
   * 统计请求敏感数据特征分布
   *
   *
   * @return com.dbappsecurity.aas.module.resources.entity.chart.ReportChart
   *
   * @author zhen.li
   * @date 2022/11/23 14:07
   */
  List<ReportChart>  findResApiRspSensitiveDataDistribution();

  /**
   * 查询API总数
   *
   * @return java.lang.Integer
   * @throws
   * @author stream.shen
   * @date 2025/10/28 16:01
  */
  Integer apiTotalCount();

  /**
   * 查询API总数
   *
   * @return java.lang.Integer
   * @throws
   * @author stream.shen
   * @date 2025/10/28 16:01
   */
  Integer accountTotalCount();

  /**
   * 查询应用总数
   *
   * @return java.lang.Integer
   * @throws
   * @author stream.shen
   * @date 2025/10/28 16:01
   */
  Integer appTotalCount();

  /**
   * 查询文件总数
   *
   * @return java.lang.Integer
   * @throws
   * @author stream.shen
   * @date 2025/10/28 16:01
   */
  Integer fileTotalCount();

  /**
   * 脆弱性风险告警分布统计
   *
   * @param query 报表查询条件
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.AlarmDistributionVO>
   *
   * @author zhen.li
   * @date 2022/11/24 15:33
   */
  List<AlarmDistributionVO> riskFragilityDistribution(@Param("query") ReportQueryDTO query);

  /**
   * 行为风险告警分布统计
   *
   * @param query 报表查询条件
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.AlarmDistributionVO>
   *
   * @author zhen.li
   * @date 2023/1/11 14:14
   */
  List<AlarmDistributionVO> riskBehaviorDistribution(@Param("query") ReportQueryDTO query);

}
