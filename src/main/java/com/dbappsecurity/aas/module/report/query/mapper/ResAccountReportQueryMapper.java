package com.dbappsecurity.aas.module.report.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskBehaviorVO;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskVO;
import com.dbappsecurity.aas.module.report.query.entity.ResLifeCycleVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.resources.entity.ResAccountVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 账号资产综合分析mapper
 *
 * @author zhen.li
 * @ClassName ResAccountOverallReportQueryMapper.java
 * @createTime 2023/3/21 11:24:00
 */
@Mapper
public interface ResAccountReportQueryMapper {

  /**
   * 账号数量
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/21 11:26
   */
  Long findResAccountNum(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 获取账号资源信息
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccountVO
   *
   * @author zhen.li
   * @date 2023/3/21 17:56
   */
  ResAccountVO findResAccount(@Param("accountId") String accountId);
  /**
   * 获取账号资源信息
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccountVO
   *
   * @author lxq
   * @date 2023/8/30 17:56
   */
  List<ResAccountVO> findResAccountList(String accountId);
  /**
   * 获取账号访问IP分布
   *
   * @param resAccountVO 账号信息
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/21 17:56
   */
  @DS("clickhouse")
  List<ReportChart> findSingleResAccountAccessIpDistribution(@Param("account") List<ResAccountVO> resAccountVO);

  /**
   * 账号生命周期分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ResLifeCycleVO>
   *
   * @author zhen.li
   * @date 2023/3/21 11:30
   */
  List<ResLifeCycleVO> findResAccountLifeCycleDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 账号组织架构分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/21 11:35
   */
  List<ReportChart> findResAccountDepartmentDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 账号访问应用分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/21 11:38
   */
  List<ReportChart> findResAccountAccessAppDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 账号访问量走势
   *
   * @param startTime     开始时间
   * @param endTime       结束时间
   * @param intervalXUnit 用于实现趋势图时间间隔的sql片段
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/21 11:45
   */
  @DS("clickhouse")
  List<TrendVO> findResAccountVisitNumTrend(@Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("intervalXUnit") String intervalXUnit, @Param("account") List<ResAccountVO> resAccountVO,
      @Param("authAppIdQueryConditionList") List<AppIdQueryCondition> authAppIdQueryConditionList);

  /**
   * @param startTime     开始时间
   * @param endTime       结束时间
   * @param apiType       API操作类型
   * @param intervalXUnit 用于实现趋势图时间间隔的sql片段
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/21 14:18
   */
  @DS("clickhouse")
  List<TrendVO> findResAccountFileTransferTrend(@Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("apiType") String apiType, @Param("intervalXUnit") String intervalXUnit,
      @Param("account") List<ResAccountVO> resAccountVO, @Param("authAppIdQueryConditionList") List<AppIdQueryCondition> authAppIdQueryConditionList);

  /**
   * 账号访问数据标签分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/21 15:09
   */
  List<DataTagNameVO> findResAccountAccessDataTagDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 单个账号访问数据标签分布
   *
   * @param resAccountVO 账号资源信息
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/3/22 9:26
   */
  @DS("clickhouse")
  List<String> findSingleAccountAccessDataTagDistribution(@Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("account") List<ResAccountVO> resAccountVO);

  /**
   * 风险账号等级分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/21 15:16
   */
  List<RiskPolicyDistributionVO> findRiskResAccountLevelDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  Long findSingleRiskResAccountNum(@Param("account") List<ResAccountVO> resAccountVO);

  List<RiskPolicyDistributionVO> findSingleRiskResAccountRiskLevelDistribution(
      @Param("account") List<ResAccountVO> resAccountVO, @Param("singleRiskResAccountNum") Long singleRiskResAccountNum);

  List<ReportChart> findSingleResAccountRiskHandleStatusDistribution(@Param("account") List<ResAccountVO> resAccountVO,
      @Param("singleRiskResAccountNum") Long singleRiskResAccountNum);

  /**
   * 统计有风险账号数
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/21 15:16
   */
  Long findRiskResAccountNum(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 风险账号策略分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/21 15:48
   */
  List<RiskPolicyDistributionVO> findRiskResAccountPolicyDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 获取账号清单列表
   *
   * @param page  分页数据
   * @param query 查询条件
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskVO>
   *
   * @author zhen.li
   * @date 2023/3/21 16:34
   */
  Page<ResAccountRiskVO> findResAccountRiskList(@Param("page") Page<ResAccountRiskVO> page,
      @Param("query") ResAccountRiskQuery query);

  /**
   * 获取账号关联的组织架构信息
   *
   * @param accountId 账号ID
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2023/3/21 16:35
   */
  String findResAccountDepartmentName(@Param("accountId") String accountId);

  /**
   * 行为清单
   *
   * @param page  分页数据
   * @param query 查询条件对象
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskBehaviorVO>
   *
   * @author zhen.li
   * @date 2023/3/22 16:36
   */
  Page<ResAccountRiskBehaviorVO> findResAccountRiskBehaviorList(@Param("page") Page<ResAccountRiskBehaviorVO> page,
      @Param("query") List<ResAccountVO> query);


}
