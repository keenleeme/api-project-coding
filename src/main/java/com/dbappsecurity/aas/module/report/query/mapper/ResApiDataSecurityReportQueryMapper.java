package com.dbappsecurity.aas.module.report.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskBehaviorBodyInfoBO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyRepairedDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAppDistributionVO;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * API数据安全运营报表mapper
 *
 * @author zhen.li
 * @ClassName ResApiDataSecurityReportQueryMapper.java
 * @createTime 2023/3/14 9:41:00
 */
@Mapper
@DS("clickhouse")
public interface ResApiDataSecurityReportQueryMapper {

  /**
   * APP资源活跃资产数统计
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/14 9:51
   */
  Long findActiveAppNum(@Param("authAppIdList")List<String> authAppIdList,@Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * API资源活跃资产数统计
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/14 9:52
   */
  Long findActiveApiNum(@Param("authAppIdList") List<String> authAppIdList,@Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * 账号资源活跃资产数统计
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/14 9:52
   */
  Long findActiveAccountNum(@Param("authAppIdList") List<String> authAppIdList ,@Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * 周期内活跃脆弱性风险总数统计
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.lang.Long
   *
   * @author yunke.cao
   * @date 2025/10/24 15:03
   */
  Long findActiveFragilityRiskNum(@Param("authAppIdList") List<String> authAppIdList,@Param("startTime") Long startTime, @Param("endTime") Long endTime);


  /**
   * 周期内活跃脆弱性风险严重等级数量统计
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskPolicyDistributionVO>
   * @author yunke.cao
   * @date 2025/10/24 15:04
   */
  List<RiskPolicyDistributionVO> findActiveRiskFragilityLevelList(@Param("authAppIdList") List<String> authAppIdList, @Param("startTime") Long startTime,
      @Param("endTime") Long endTime);

  /**
   * 行为风险总数统计
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.lang.Long
   * @author yunke.cao
   * @date 2025/10/24 15:06
   */
  Long findActiveBehaviorRiskNum(@Param("authAppIdList") List<String> authAppIdList,@Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * 行为风险严重等级数量统计
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorLevelDistributionVO>
   * @author yunke.cao
   * @date 2025/10/24 15:07
   */
  List<RiskPolicyDistributionVO> findActiveRiskBehaviorLevelList(@Param("authAppIdList") List<String> authAppIdList, @Param("startTime") Long startTime,
      @Param("endTime") Long endTime);

  /**
   * 脆弱性风险总数统计
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/14 10:42
   */
  Long findFragilityRiskNum(@Param("authAppIdList") List<String> authAppIdList,@Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * 行为风险总数统计
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/14 10:43
   */
  Long findBehaviorRiskNum(@Param("authAppIdList") List<String> authAppIdList,@Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * API访问量走势分析
   *
   * @param startTime     开始时间 Unix秒
   * @param endTime       结束时间 Unix秒
   * @param intervalXUnit 用于实现趋势图时间间隔的sql片段
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/14 13:52
   */
  List<TrendVO> findResApiVisitNumTrend(@Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("intervalXUnit") String intervalXUnit,@Param("authAppIdQueryConditionList") List<AppIdQueryCondition> authAppIdQueryConditionList);

  /**
   * 敏感特征分析
   *
   * @param startTime   开始时间 Unix秒
   * @param endTime     结束时间 Unix秒
   * @param dataTagName 数据标签名称
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/14 14:17
   */
  List<DataTagNameVO> findResApiSensitiveDataAnalysis(@Param("startTime") Long startTime,
      @Param("endTime") Long endTime, @Param("dataTagName") String dataTagName,
      @Param("authAppIdQueryConditionList") List<AppIdQueryCondition> authAppIdQueryConditionList);

  /**
   * 脆弱性风险策略分布
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 14:28
   */
  List<RiskPolicyDistributionVO> findRiskApiFragilityRiskPolicyDistribution(@Param("authAppIdList") List<String> authAppIdList,
      @Param("startTime") Long startTime, @Param("endTime") Long endTime, @Param("fragilityRiskNum") Long fragilityRiskNum);

  /**
   * 脆弱性风险等级分布
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 14:28
   */
  List<RiskPolicyDistributionVO> findRiskApiFragilityRiskLevelDistribution(@Param("authAppIdList") List<String> authAppIdList,
      @Param("startTime") Long startTime, @Param("endTime") Long endTime, @Param("fragilityRiskNum") Long fragilityRiskNum);

  /**
   * 脆弱性风险新增趋势
   *
   * @param startTime     发现开始时间
   * @param endTime       发现结束时间
   * @param intervalXUnit 时间补全间隔表达式
   * @param timeFormatSql 时间格式化表达式
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/14 16:06
   */
  List<TrendVO> findRiskApiFragilityRiskIncreasingTrend(
      @Param("authAppIdList")  List<String> authAppIdList,
      @Param("startTime") Long startTime,
      @Param("endTime") Long endTime, @Param("intervalXUnit") String intervalXUnit,
      @Param("timeFormatSql") String timeFormatSql);

  /**
   * 脆弱性风险新增已修复趋势
   *
   * @param startTime     发现开始时间
   * @param endTime       统计结束时间
   * @param intervalXUnit 时间补全间隔表达式
   * @param timeFormatSql 时间格式化表达式
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/14 16:06
   */
  List<TrendVO> findRiskApiFragilityRiskIncreasingRepairedTrend(@Param("authAppIdList") List<String> authAppIdList,
      @Param("startTime") Long startTime,
      @Param("endTime") Long endTime, @Param("intervalXUnit") String intervalXUnit,
      @Param("timeFormatSql") String timeFormatSql);

  /**
   * 脆弱性修复统计
   *
   * @param startTime        开始时间 Unix秒
   * @param endTime          结束时间 Unix秒
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyRepairedDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 16:55
   */
  List<RiskPolicyRepairedDistributionVO> findRiskApiFragilityRiskRepairedSummary(@Param("authAppIdList") List<String> authAppIdList,
      @Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * 脆弱性应用TOP10
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAppDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 17:04
   */
  List<RiskFragilityAppDistributionVO> findRiskApiFragilityAppTop10(@Param("authAppIdList") List<String> authAppIdList,
      @Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * 行为风险策略分布
   *
   * @param startTime       开始时间 Unix秒
   * @param endTime         结束时间 Unix秒
   * @param behaviorRiskNum 行为风险总数
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 17:18
   */
  List<RiskPolicyDistributionVO> findRiskApiBehaviorRiskPolicyDistribution(@Param("authAppIdList") List<String> authAppIdList,
      @Param("startTime") Long startTime, @Param("endTime") Long endTime, @Param("behaviorRiskNum") Long behaviorRiskNum);

  /**
   * 行为风险等级分布
   *
   * @param startTime       开始时间 Unix秒
   * @param endTime         结束时间 Unix秒
   * @param behaviorRiskNum 行为风险总数
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 17:21
   */
  List<RiskPolicyDistributionVO> findRiskApiBehaviorRiskLevelDistribution(@Param("authAppIdList") List<String> authAppIdList,
      @Param("startTime") Long startTime, @Param("endTime") Long endTime, @Param("behaviorRiskNum") Long behaviorRiskNum);

  /**
   * 行为风险新增趋势
   *
   * @param startTime     发现开始时间
   * @param endTime       发现结束时间
   * @param intervalXUnit 时间补全间隔表达式
   * @param timeFormatSql 时间格式化表达式
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/14 17:27
   */
  List<TrendVO> findRiskApiBehaviorRiskIncreasingTrend(@Param("authAppIdList") List<String> authAppIdList,
      @Param("startTime") Long startTime, @Param("endTime") Long endTime, @Param("intervalXUnit") String intervalXUnit,
      @Param("timeFormatSql") String timeFormatSql);

  /**
   * 行为风险新增已修复风险数趋势
   *
   * @param startTime     统计开始时间
   * @param endTime       统计结束时间
   * @param intervalXUnit 时间补全间隔表达式
   * @param timeFormatSql 时间格式化表达式
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/14 17:33
   */
  List<TrendVO> findRiskApiBehaviorRiskIncreasingConfirmedTrend(
      @Param("authAppIdList") List<String> authAppIdList,
      @Param("startTime") Long startTime, @Param("endTime") Long endTime, @Param("intervalXUnit") String intervalXUnit,
      @Param("timeFormatSql") String timeFormatSql);

  /**
   * 风险主体TOP5
   *
   * @param startTime 开始时间 Unix秒
   * @param endTime   结束时间 Unix秒
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskBehaviorBodyInfoBO>
   *
   * @author zhen.li
   * @date 2023/3/14 19:06
   */
  List<RiskBehaviorBodyInfoBO> findRiskApiBehaviorRiskBodyInfoTop5(@Param("authAppIdList") List<String> authAppIdList,
      @Param("startTime") Long startTime,
      @Param("endTime") Long endTime);

}
