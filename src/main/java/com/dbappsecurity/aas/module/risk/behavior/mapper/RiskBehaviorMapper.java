package com.dbappsecurity.aas.module.risk.behavior.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLogRiskBehaviorApiInfo;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccessAppInfoSelectVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountSelectVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAppDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAppIpPortRelation;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorConfirmedNumRecord;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDataTagNameSelectVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleStatusDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorLevelDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyInfoVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorQuery;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskBehaviorPolicyTypeAggregationVO;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterBodyInfoBO;
import com.dbappsecurity.aas.module.system.filterRule.entity.RiskBehaviorIdBO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

/**
 * 行为风险表 Mapper 接口
 *
 * @author stream.shen
 * @createTime 2022/12/22 13:11:00
 */
@Mapper
public interface RiskBehaviorMapper extends BaseMapper<RiskBehavior> {

  /**
   * 行为风险表 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   *
   * @author stream.shen
   * @date 2022/12/22 13:11:00
   */
  Page<RiskBehaviorVO> findRiskBehaviorPage(@Param("page") Page page, @Param("query") RiskBehaviorQuery query);

  /**
   * 行为风险访问账号分布(行为风险清单)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < * * * * com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/28 14:27
   */
  @DS("clickhouse")
  ArrayList<RiskBehaviorAccountDistributionVO> riskBehaviorAccountDistribution(@Param("query") RiskBehaviorQuery query);

  /**
   * 行为风险访问IP分布(行为风险清单)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < * * com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/28 14:49
   */
  @DS("clickhouse")
  ArrayList<RiskBehaviorIpDistributionVO> riskBehaviorIpDistribution(@Param("query") RiskBehaviorQuery query);

  /**
   * 行为风险策略分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyDistributionVO>
   *
   * @author stream.shen
   * @date 2022/12/28 15:13
   */
  @DS("clickhouse")
  ArrayList<RiskBehaviorPolicyDistributionVO> riskBehaviorPolicyDistribution(@Param("query") RiskBehaviorQuery query);

  /**
   * 行为风险等级分布
   *
   * @return java.util.ArrayList <
   * com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorLevelDistributionVO>
   *
   * @author stream.shen
   * @date 2022/12/28 15:25
   */
  @DS("clickhouse")
  ArrayList<RiskBehaviorLevelDistributionVO> riskBehaviorLevelDistribution(@Param("query") RiskBehaviorQuery query);

  /**
   * 行为风险等级分组筛选
   *
   * @return java.util.ArrayList < *
   * com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorLevelDistributionVO>
   *
   * @author stream.shen
   * @date 2022/12/29 9:55
   */
  ArrayList<RiskBehaviorLevelDistributionVO> riskBehaviorLevelGroup(@Param("query") RiskBehaviorQuery query);

  /**
   * 行为风险处置状态分组筛选
   *
   * @return java.util.ArrayList<RiskBehaviorHandleStatusDistributionVO>
   * @throws
   * @author stream.shen
   * @date 2023/2/17 15:48
   */
  ArrayList<RiskBehaviorHandleStatusDistributionVO> riskBehaviorHandleStatusGroup(@Param("query") RiskBehaviorQuery query);

  /**
   * 风险行为策略分组筛选
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < * com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/29 10:13
   */
  ArrayList<RiskBehaviorPolicyDistributionVO> riskBehaviorPolicyGroup(@Param("query") RiskBehaviorQuery query);

  /**
   * 获取行为风险请求数据标签下拉选择器
   *
   * @param query	行为风险查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDataTagNameSelectVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/26 15:30
  */
  ArrayList<RiskBehaviorDataTagNameSelectVO> findRiskBehaviorReqDataTagNameSelect(@Param("query") RiskBehaviorQuery query);

  /**
   * 获取行为风险返回数据标签下拉选择器
   *
   * @param query	行为风险查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDataTagNameSelectVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/26 15:30
  */
  ArrayList<RiskBehaviorDataTagNameSelectVO> findRiskBehaviorRspDataTagNameSelect(@Param("query") RiskBehaviorQuery query);

  /**
   * 行为风险清单IP下拉列表查询
   *
   * @param query	行为风险查询条件
   * @return java.util.ArrayList<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2023/2/1 14:58
  */
  ArrayList<String> findRiskBehaviorIpSelect(@Param("query") RiskBehaviorQuery query);

  /**
   * 行为风险清单account下拉列表查询
   *
   * @param query	 行为风险表查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountSelectVO>
   * @throws
   * @author stream.shen
   * @date 2023/2/1 15:07
  */
  ArrayList<RiskBehaviorAccountSelectVO> findRiskBehaviorAccountSelect(@Param("query")RiskBehaviorQuery query);

  /**
   * 查询行为风险最近活跃趋势图
   *
   * @param startTime	开始时间
   * @param endTime	结束时间
   * @param intervalSql	 时间补全间隔表达式
   * @param timeFormatSql	时间格式化表达式
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   * @throws
   * @author stream.shen
   * @date 2023/2/28 11:26
  */
  List<TrendVO> riskBehaviorTrend(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime,
      @Param("intervalSql") String intervalSql, @Param("timeFormatSql") String timeFormatSql);

  /**
   * 查询行为风险ID和告警日志ID集合
   *
   * @return java.util.List<com.dbappsecurity.aas.module.system.filterRule.entity.RiskBehaviorIdBO>
   *
   * @author zhen.li
   * @date 2024/8/2 15:48
   */
  List<RiskBehaviorIdBO> findRiskBehaviorIdList();

  /**
   * 查询行为风险过滤主体信息集合
   *
   * @return java.util.List<com.dbappsecurity.aas.module.system.filterRule.entity.FilterBodyInfoBO>
   * @author zhen.li
   * @date 2023/4/3 20:18
  */
  @DS("clickhouse")
  List<FilterBodyInfoBO> findResBehaviorFilterBodyInfo();

  /**
   * 查询行为风险关联的审计日志ID集合
   *
   * @return java.util.List<com.dbappsecurity.aas.module.system.filterRule.entity.FilterBodyInfoBO>
   * @author zhen.li
   * @date 2023/4/3 20:19
  */
  @DS("clickhouse")
  List<FilterBodyInfoBO> findResBehaviorRelatedAuditIds();

  /**
   * 根据审计日志ID查询过滤主体信息
   *
   * @param auditIds 设计日志id集合
   * @return java.util.List<com.dbappsecurity.aas.module.system.filterRule.entity.FilterBodyInfoBO>
   * @author zhen.li
   * @date 2023/4/3 20:19
  */
  @DS("clickhouse")
  List<FilterBodyInfoBO> findFilterBodyInfoByAuditIds(@Param("auditIds") List<String> auditIds);

  ArrayList<RiskBehaviorPolicyInfoVO> findRiskBehaviorPolicyInfo(@Param("policyBehaviorId") String policyBehaviorId, @Param("riskBehaviorId") String riskBehaviorId);

  @DS("clickhouse")
  ArrayList<RiskBehaviorAppIpPortRelation> findRiskBehaviorAppIpPortRelation(@Param("riskBehaviorId") String riskBehaviorId);

  ArrayList<RiskBehaviorAccessAppInfoSelectVO> findRiskBehaviorAccessAppNameSelect(@Param("query") RiskBehaviorQuery query);

  ArrayList<RiskBehaviorAccessAppInfoSelectVO> findRiskBehaviorAccessAppStatusSelect(@Param("query") RiskBehaviorQuery query);

  List<RiskBehaviorConfirmedNumRecord> findConfirmedNumGroupByAppIdList();

  /**
   * 查询行为风险的访问应用分布集合
   *
   * @param query	行为风险查询条件对象
   * @return java.util.ArrayList<RiskBehaviorAppDistributionVO>
   *
   * @author zhen.li
   * @date 2024/9/30 15:24
   */
  @DS("clickhouse")
  ArrayList<RiskBehaviorAppDistributionVO> findRiskBehaviorAppDistributionList(@Param("query") RiskBehaviorQuery query);

  /**
   * 查询没有关API资源的行为风险ID集合
   *
   * @return java.util.List<java.lang.String>
   * @author zhen.li
   * @date 2024/9/27 10:46
  */
  List<String> findRiskBehaviorIdListByRelationship();

  /**
   * 查询行为风险关联的API资源列表
   *
   * @param query	行为风险查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.audit.log.entity.AuditLogRiskBehaviorApiInfo>
   * @author zhen.li
   * @date 2024/9/27 10:45
  */
  ArrayList<AuditLogRiskBehaviorApiInfo> findRiskBehaviorApiInfoList(@Param("query") RiskBehaviorQuery query);

  /***
   * 根据策略类型分类
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskBehaviorPolicyTypeAggregationVO>
   * @throws
   * @author dylan.zhang1
   * @date 2025/9/28 16:50
  */
  ArrayList<RiskBehaviorPolicyTypeAggregationVO> getRiskBehaviorPolicyTypeAggregation(@Param("query") RiskBehaviorQuery riskBehavior);

  /**
   * 查询告警日志按小时定时统计行为风险聚合数据
   *
   * @param resultHandler 行为风险聚合查询结果处理器
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/4 13:33
   */
  @DS("clickhouse")
  void getRiskBehaviorStatisticsAggResultByHourStreaming(ResultHandler<RiskBehavior> resultHandler);

  /**
   * 查询合并后的行为风险所有需要合并的字段数据
   *
   * @param apiIds	待合并的api主键集合
   * @return java.util.List<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior>
   * @throws
   * @author stream.shen
   * @date 2025/3/13 15:07
  */
  List<RiskBehavior> findRiskBehaviorMergeColumn(@Param("apiIds") Collection<String> apiIds);

}
