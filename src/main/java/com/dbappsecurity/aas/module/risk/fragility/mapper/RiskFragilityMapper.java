package com.dbappsecurity.aas.module.risk.fragility.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.*;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterBodyInfoBO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

/**
 * 脆弱性风险 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2022/12/08 14:07:00
 */
@Mapper
public interface RiskFragilityMapper extends BaseMapper<RiskFragility> {

  /**
   * 获取脆弱性风险列表
   *
   * @param page  分页数据
   * @param query 脆弱性风险查询条件
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<RiskFragilityVO>
   *
   * @author zhen.li
   * @date 2022/12/13 14:41
   */
  Page<RiskFragilityVO> findRiskFragility(@Param("page") Page page, @Param("query") RiskFragilityQuery query);

  @DS("clickhouse")
  Page<RiskFragilityVO> findRiskFragilityForExport(@Param("page") Page page, @Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险详情
   *
   * @param riskFragilityId 脆弱性风险ID
   *
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityVO
   *
   * @author zhen.li
   * @date 2022/12/13 14:41
   */
  RiskFragilityVO findRiskFragilityById(@Param("riskFragilityId") String riskFragilityId);

  /**
   * 获取脆弱性风险策略聚合
   *
   * @param query 脆弱性风险查询条件
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyAggregationVO>
   *
   * @author zhen.li
   * @date 2022/12/13 15:25
   */
  ArrayList<RiskFragilityPolicyAggregationVO> findRiskFragilityPolicyAggregation(
      @Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险策略严重等级聚合
   *
   * @param query 脆弱性风险查询条件
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyAggregationVO>
   *
   * @author zhen.li
   * @date 2023/1/4 10:36
   */
  ArrayList<RiskFragilityPolicyAggregationVO> findRiskFragilityPolicyLevelAggregation(
      @Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险处理信息聚合
   *
   * @param query 脆弱性风险查询条件
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleInfoAggregationVO>
   *
   * @author zhen.li
   * @date 2022/12/13 16:02
   */
  ArrayList<RiskFragilityHandleInfoAggregationVO> findRiskFragilityHandleInfoAggregation(
      @Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险请求数据标签下拉选择器
   *
   * @param query 脆弱性风险查询条件
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDataTagNameSelectVO>
   *
   * @author stream.shen
   * @date 2023/5/26 16:04
   */
  ArrayList<RiskFragilityDataTagNameSelectVO> findRiskFragilityReqDataTagNameSelect(
      @Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险返回数据标签下拉选择器
   *
   * @param query 脆弱性风险查询条件
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDataTagNameSelectVO>
   *
   * @author stream.shen
   * @date 2023/5/26 16:04
   */
  ArrayList<RiskFragilityDataTagNameSelectVO> findRiskFragilityRspDataTagNameSelect(
      @Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险访问域下拉选择器
   *
   * @param query 脆弱性风险查询条件
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityApiSrcDomainSelectVO>
   *
   * @author zhen.li
   * @date 2022/12/13 17:12
   */
  ArrayList<RiskFragilityApiSrcDomainSelectVO> findRiskFragilityApiSrcDomainSelect(
      @Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险部署域下拉选择器
   *
   * @param query 脆弱性风险查询条件
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityApiDestDomainSelectVO>
   *
   * @author zhen.li
   * @date 2022/12/13 17:12
   */
  ArrayList<RiskFragilityApiDestDomainSelectVO> findRiskFragilityApiDestDomainSelect(
      @Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险应用状态下拉选择器
   *
   * @param query	脆弱性风险查询条件
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAppStatusSelectVO>
   *
   * @author zhen.li
   * @date 2023/12/25 15:45
  */
  ArrayList<RiskFragilityAppStatusSelectVO> findRiskFragilityAppStatusSelect(
      @Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDistributionVO>
   *
   * @author zhen.li
   * @date 2022/12/13 19:21
   */
  @DS("clickhouse")
  ArrayList<RiskFragilityDistributionVO> findRiskFragilityDistribution(@Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险等级分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityLevelDistributionVO>
   *
   * @author zhen.li
   * @date 2022/12/13 19:58
   */
  @DS("clickhouse")
  ArrayList<RiskFragilityLevelDistributionVO> findRiskFragilityLevelDistribution(@Param("query") RiskFragilityQuery query);

  /**
   * 获取脆弱性风险应用分布
   *
   * @param query 脆弱性风险查询条件
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAppDistributionVO>
   *
   * @author zhen.li
   * @date 2022/12/13 20:20
   */
  @DS("clickhouse")
  ArrayList<RiskFragilityAppDistributionVO> findRiskFragilityAppDistribution(@Param("query") RiskFragilityQuery query);

  /**
   * 获取通知方式配置
   *
   * @param notificationGroupChannel 通知配置发送渠道
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.NotificationGroupVO>
   *
   * @author zhen.li
   * @date 2022/12/29 15:42
   */
  List<NotificationGroupVO> getNotificationGroupList(
      @Param("notificationGroupChannel") String notificationGroupChannel);

  @DS("clickhouse")
  List<Long> findApiVisitNumGroupList();

  @DS("clickhouse")
  List<Long> findApiNoRepeatVolumeGroupList();

  @DS("clickhouse")
  List<Long> findApiDataTagNumGroupList();

  @DS("clickhouse")
  List<Long> findApiSrcDomainNumGroupList(@Param("createFlag") Boolean createFlag);

  /**
   * 获取脆弱性风险影响面评估API数据量集合
   *
   * @return java.util.Long
   *
   * @author zhen.li
   * @date 2023/1/3 11:20
   */
  @DS("clickhouse")
  Long findRiskFragilityImpactAssessmentResApiNum(@Param("querySql") String querySql);

  /**
   * 根据API资源ID集合获取脆弱性风险策略分组集合
   *
   * @param apiIdList API资源ID集合
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/1/11 10:30
   */
  List<String> findPolicyFragilityIdListByApiIdList(@Param("apiIdList") List<String> apiIdList);

  /**
   * 根据API资源ID集合和脆弱性风险策略ID获取脆弱性风险信息
   *
   * @param apiIdList         API资源ID集合
   * @param policyFragilityId 脆弱性风险策略ID
   *
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility
   *
   * @author zhen.li
   * @date 2023/1/11 10:41
   */
  RiskFragility findRiskFragilityByApiIdListAndPolicyId(@Param("apiIdList") List<String> apiIdList,
      @Param("policyFragilityId") String policyFragilityId);

  /**
   * 脆弱性风险严重等级分布
   *
   * @param query 报表查询条件
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskSeverityLevelVO>
   *
   * @author zhen.li
   * @date 2023/2/13 14:23
   */
  List<RiskSeverityLevelVO> findRiskFragilitySeverityLevelDistribution(@Param("query") ReportQueryDTO query);

  /**
   * 行为风险严重等级分布
   *
   * @param query 报表查询条件
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskSeverityLevelVO>
   *
   * @author zhen.li
   * @date 2023/2/13 14:24
   */
  List<RiskSeverityLevelVO> findRiskBehaviorSeverityLevelDistribution(@Param("query") ReportQueryDTO query);

  /**
   * 查询脆弱性风险最近活跃趋势图
   *
   * @param startTime     开始时间
   * @param endTime       结束时间
   * @param intervalSql   时间补全间隔表达式
   * @param timeFormatSql 时间格式化表达式
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author stream.shen
   * @date 2023/2/28 11:26
   */
  List<TrendVO> riskFragilityTrend(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime,
      @Param("intervalSql") String intervalSql, @Param("timeFormatSql") String timeFormatSql);

  /**
   * 根据API资源ID删除脆弱性风险
   *
   * @param apiIds API资源ID集合
   *
   * @author zhen.li
   * @date 2023/3/27 10:35
   */
  void deleteByBatchApiIds(@Param("apiIds") List<String> apiIds);

  @DS("clickhouse")
  List<FilterBodyInfoBO> findResFragilityFilterBodyInfo(@Param("offset") Long offset, @Param("pageSize") Long pageSize);

  ArrayList<RiskFragilityPolicyInfoVO> findRiskFragilityPolicyInfo(
      @Param("policyFragilityId") String policyFragilityId, @Param("riskFragilityId") String riskFragilityId);

  /**
   * 构建合并后的脆弱性风险集合
   *
   * @param mergedapiid 合并后的API主键ID
   * @param mergedAppId 合并后的APP主键ID
   * @param sourceApis  被合并的API主键集合
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility>
   *
   * @author stream.shen
   * @date 2023/8/26 14:06
   */
  List<RiskFragility> buildMergedRiskFragilites(@Param("mergedApiId") String mergedapiid,
      @Param("mergedAppId") String mergedAppId, @Param("sourceApis") List<String> sourceApis);

  /**
   * 新增或更新合并后的脆弱性风险集合
   *
   * @param mergedApiId           合并后的API主键ID
   * @param mergedAppId           合并后的APP主键ID
   * @param mergedRiskFragilities 合并后的脆弱性风险集合
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/8/26 14:25
   */
  void insertOrUpdateRiskFragilites(@Param("mergedApiId") String mergedApiId,
      @Param("mergedAppId") String mergedAppId,
      @Param("mergedRiskFragilities") List<RiskFragility> mergedRiskFragilities);

  /**
   * 根据脆弱性风险ID查询最早的一条风险研判的告警日志ID
   *
   * @param riskFragilityId	脆弱性风险ID
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/7/2 16:28
   */
  String findLatestAlarmIdByRiskFragilityId(@Param("riskFragilityId") String riskFragilityId);

  /***
   * 根据脆弱性策略分类
   *

   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyAggregationVO>
   * @throws
   * @author dylan.zhang1
   * @date 2025/9/28 10:29
  */
  ArrayList<RiskFragilityPolicyTypeAggregationVO> findRiskFragilityPolicyTypeAggregation(@Param("query") RiskFragilityQuery query);

  /**
   * 查询告警日志按小时定时统计行为风险聚合数据
   *
   * @param resultHandler	脆弱性风险聚合查询结果处理器
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/4 20:33
   */
  @DS("clickhouse")
  void getRiskFragilityStatisticsAggResultByHourStreaming(ResultHandler<RiskFragility> resultHandler);

  /**
   * 查询脆弱性风险AI解读需要的信息
   *
   * @param riskFragilityId	脆弱性风险ID
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAiInterpretationBO
   *
   * @author zhen.li
   * @date 2025/12/15 11:10
  */
  RiskFragilityAiInterpretationBO findRiskFragilityAiInterpretationNeedInfo(@Param("riskFragilityId") String riskFragilityId);

}
