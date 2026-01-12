package com.dbappsecurity.aas.module.audit.log.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutAreaBO;
import com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutProtocolBean;
import com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutSecurityMonitor;
import com.dbappsecurity.aas.module.audit.log.entity.AppVisitNumQuery;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLog;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLogRiskBehaviorApiInfo;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditDistributionQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditExportVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditSankeyVo;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditVO;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIp;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLogStatisticsBO;
import com.dbappsecurity.aas.module.resources.entity.ResApiOriginData;
import com.dbappsecurity.aas.module.resources.entity.ResApiStatisticsAggBO;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppStatisticsAggBO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlStatisticsAggBO;
import com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAnalyzeQuery;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorApiDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAppDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpPortRelation;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorTrendBO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorUADistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.SecondaryPackagingVO;
import java.util.ArrayList;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;

/**
 * Mapper 接口
 *
 * @author stream.shen
 * @createTime 2022/04/28 09:39:00
 */
@Mapper
@DS("clickhouse")
public interface LogAuditMapper extends BaseMapper<AuditLog> {

  /**
   * 审计日志分页查询
   *
   * @param page          分页条件
   * @param logAuditQuery 查询条件
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.audit.log.entity.LogAuditVO>
   *
   * @author stream.shen
   * @date 2022/7/7 20:16
   */
  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  Page<LogAuditVO> findLogAuditPage(@Param("page") Page page, @Param("query") LogAuditQuery logAuditQuery);

  Page<LogAuditExportVO> exportAuditLogPages(@Param("page") Page page, @Param("query") LogAuditQuery logAuditQuery);

  /**
   * 审计日志桑基图查询
   *
   * @param page          分页条件
   * @param logAuditQuery 查询条件
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.audit.log.entity.LogAuditSankeyVo>
   *
   * @author stream.shen
   * @date 2022/9/24 17:57
   */
  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  Page<LogAuditSankeyVo> getAuditSankey(@Param("page") Page page, @Param("query") LogAuditQuery logAuditQuery);

  /**
   * 查询行为风险API的审计日志数量
   *
   * @param logAuditQuery 查询条件
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/10/24 15:02
   */
  Long findRiskBehaviorApiAuditLogCount(@Param("query") LogAuditQuery logAuditQuery);

  /**
   * 查询行为风险API资源分组集合
   *
   * @param logAuditQuery 查询条件
   *
   * @return java.util.List<com.dbappsecurity.aas.module.audit.log.entity.AuditLogRiskBehaviorApiInfo>
   *
   * @author zhen.li
   * @date 2023/10/24 15:03
   */
  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  List<AuditLogRiskBehaviorApiInfo> findRiskBehaviorApiList(@Param("query") LogAuditQuery logAuditQuery);

  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  ArrayList<RiskBehaviorTrendBO> findRiskBehaviorHeatMap(@Param("query") LogAuditQuery logAuditQuery);

  /**
   * 查询应用或API的访问量趋势图
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author stream.shen
   * @date 2022/11/22 20:07
   */
  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  ArrayList<TrendVO> visitNumTrend(@Param("intervalXUnit") String intervalXUnit,
      @Param("query") AppVisitNumQuery appVisitNumQuery);

  /**
   * 查询账号去重个数
   *
   * @return java.lang.Long
   *
   * @author stream.shen
   * @date 2022/11/24 15:11
   */
  Long getResAccountDistinctCount(@Param("query") LogAuditQuery logAuditQuery);

  /**
   * 查询所有文件ID
   *
   * @return java.util.List<java.lang.String>
   *
   * @author stream.shen
   * @date 2022/11/24 16:26
   */
  List<String> getResFileList(@Param("query") LogAuditQuery logAuditQuery);

  /**
   * 查询数据标签命中详情字段
   *
   * @param auditIdList 审计日志主键集合
   *
   * @return java.util.List<java.lang.String>
   *
   * @author stream.shen
   * @date 2023/2/23 11:30
   */
  List<String> getDataTagHitDetails(@Param("auditIdList") List<Long> auditIdList);

  /**
   * 获取最早的event_time时间
   * <br>
   * 数据库中不存在审计日志是返回0
   *
   * @return java.lang.Long
   *
   * @author stream.shen
   * @date 2023/3/2 21:16
   */
  Long getFirstEventTime();

  /**
   * 获取最近的event_time时间
   * <br>
   * 数据库中不存在审计日志是返回0
   *
   * @return java.lang.Long
   *
   * @author stream.shen
   * @date 2023/3/2 21:16
   */
  Long getLastEventTime();

  /**
   * 行为风险应用访问分布(风险性分析)
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAppDistributionVO>
   *
   * @author stream.shen
   * @date 2022/12/27 21:07
   */
  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  List<RiskBehaviorAppDistributionVO> riskBehaviorAnalyzeAppDistribution(
      @Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 行为风险访问IP分布(风险性分析)
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/14 20:23
   */
  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  ArrayList<RiskBehaviorIpDistributionVO> riskBehaviorAnalyzeIpDistribution(
      @Param("query") RiskBehaviorAnalyzeQuery query);

  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  List<RiskBehaviorIpPortRelation> findRiskBehaviorIpPortRelationList(@Param("query") RiskBehaviorAnalyzeQuery query);

  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  String findLogAuditSipRegionNameById(@Param("auditId") String auditId);

  /**
   * 行为风险访问Account分布(风险性分析)
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/14 20:23
   */
  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  ArrayList<RiskBehaviorAccountDistributionVO> riskBehaviorAnalyzeAccountDistribution(
      @Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 行为风险访问UA集合 用于恒脑研判
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorUADistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/14 20:23
   */
  ArrayList<RiskBehaviorUADistributionVO> riskBehaviorAnalyzeUserAgentDistributionForHengnao(
      @Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 行为风险访问UA分布(风险性分析)
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorUADistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/14 20:23
   */
  ArrayList<RiskBehaviorUADistributionVO> riskBehaviorAnalyzeUserAgentDistribution(
      @Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 查询行为风险的访问应用分布集合
   *
   * @param query	行为风险查询条件对象
   * @return java.util.ArrayList<RiskBehaviorAppDistributionVO>
   *
   * @author zhen.li
   * @date 2024/9/30 15:24
   */
  ArrayList<RiskBehaviorAppDistributionVO> findRiskBehaviorAppDistributionList(@Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 行为风险访问api分布(风险性分析)
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorApiDistributionVO>
   *
   * @author stream.shen
   * @date 2023/4/3 13:54
   */
  ArrayList<RiskBehaviorApiDistributionVO> riskBehaviorAnalyzeApiDistribution(@Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 行为风险用户画像下载文件数趋势集合
   *
   * @param intervalXUnit 时间间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author stream.shen
   * @date 2022/12/27 19:44
   */
  ArrayList<TrendVO> riskBehaviorUserPortraitDownloadFileNumTrendList(@Param("intervalXUnit") String intervalXUnit,
      @Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 行为风险用户画像上传文件数趋势集合
   *
   * @param intervalXUnit 时间间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author stream.shen
   * @date 2022/12/27 19:44
   */
  ArrayList<TrendVO> riskBehaviorUserPortraitUploadFileNumTrendList(@Param("intervalXUnit") String intervalXUnit,
      @Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 行为风险用户画像访问量趋势集合
   *
   * @param intervalXUnit 时间间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.report.query.entity.TrendVO>   *
   *
   * @author stream.shen
   * @date 2022/12/27 19:44
   */
  ArrayList<TrendVO> riskBehaviorUserPortraitVisitNumTrendList(@Param("intervalXUnit") String intervalXUnit,
      @Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 行为风险用户画像访问数据量告警日志集合
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.audit.log.entity.AlarmLog>
   *
   * @author stream.shen
   * @date 2023/3/14 20:59
   */
  ArrayList<TrendVO> riskBehaviorUserPortraitDataTagNumList(@Param("intervalXUnit") String intervalXUnit,
      @Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 查询二次封装链路图
   *
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.behavior.entity.SecondaryPackagingVO>
   *
   * @author stream.shen
   * @date 2023/4/14 15:43
   */
  List<SecondaryPackagingVO> getSecondaryPackagingVOList(@Param("query")RiskBehaviorAnalyzeQuery query);

  /**
   * 获取去重API总数
   *
   * @param logAuditQuery 查询条件对象
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/5/4 15:57
   */
  Long getResApiDistinctCount(@Param("query") LogAuditQuery logAuditQuery);

  List<String> findRspCodeByApiId(@Param("query") LogAuditQuery logAuditQuery);

  List<String> findSipByApiId(@Param("query") LogAuditQuery logAuditQuery);

  /**
   * 统计数据出域请求次数和出域流量
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   *
   * @return com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutSecurityMonitor
   *
   * @author zhen.li
   * @date 2023/6/15 11:13
   */
  DataOutSecurityMonitor findDataOutTotalAndFlow(@Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * 统计敏感数据标签命中详情
   *
   * @param startTime   开始时间
   * @param endTime     结束时间
   * @param dataTagName 数据标签
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/6/15 11:17
   */
  List<String> findSensitiveTagDataOut(@Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("dataTagName") String dataTagName);

  /**
   * 统计数据跨地域传输
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   *
   * @return java.util.List<com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutAreaBO>
   *
   * @author zhen.li
   * @date 2023/6/15 11:18
   */
  List<DataOutAreaBO> findDataOutAreaBOList(@Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * 统计数据出域协议
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   *
   * @return java.util.List<com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutProtocolBean>
   *
   * @author zhen.li
   * @date 2023/6/15 11:19
   */
  List<DataOutProtocolBean> findDataOutProtocol(@Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * 审计日志访问趋势集合
   *
   * @param intervalXUnit 时间间隔
   * @param startTime     开始时间
   * @param endTime       结束时间
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author stream.shen
   * @date 2023/9/20 11:04
   */
  List<TrendVO> auditLogTrends(@Param("intervalXUnit") String intervalXUnit, @Param("startTime") Long startTime,
      @Param("endTime") Long endTime);


  /**
   * 行为风险应用状态下拉查询(风险性分析)
   *
   * @return java.util.List<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/1/10 14:15
   */
  @Retryable(value = {Exception.class},maxAttempts = 5,backoff = @Backoff(delay = 1000))
  List<String> riskBehaviorAnalyzeAppStatusSelect(@Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 行为风来源IP下拉框查询(风险性分析)
   *
   * @return java.util.List<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/1/10 15:00
   */
  List<String> riskBehaviorAnalyzeIpSelect(@Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 行为风险对应告警日志涉及到的所有审计日志主键ID(风险性分析)
   *
   * @param query
   * @return java.util.ArrayList<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2024/1/15 22:03
  */
  ArrayList<String> riskBehaviorAnalyzeAuditIdAllFlattenList(@Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 流式查询API资源聚合数据
   *
   * @param startCursor	查询开始时间游标，包含该时间点
   * @param endCursor	查询结束时间游标，不包含该时间点
   * @param resultHandler	流式处理结果集处理器
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/7 15:09
  */
  void execResApiStatisticsStreamingAggByCursorRange(@Param("startCursor") String startCursor, @Param("endCursor")String endCursor,
      ResultHandler<ResApiStatisticsAggBO> resultHandler);

  /**
   * 流式查询URL资源聚合数据
   *
   * @param startCursor	查询开始时间游标，包含该时间点
   * @param endCursor	查询结束时间游标，不包含该时间点
   * @param resultHandler	流式处理结果集消费者
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/12 15:50
   */
   void execResUrlStatisticsStreamingAggByCursorRange(@Param("startCursor") String startCursor, @Param("endCursor")String endCursor,
       ResultHandler<ResUrlStatisticsAggBO> resultHandler);

  /**
   * 流式查询APP资源聚合数据
   *
   * @param startCursor	查询开始时间游标，包含该时间点
   * @param endCursor	查询结束时间游标，不包含该时间点
   * @param resultHandler	流式处理结果集处理器
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/11 20:58
  */
  void execResAppStatisticsStreamingAggByCursorRange(@Param("startCursor") String startCursor, @Param("endCursor")String endCursor,
      ResultHandler<ResAppStatisticsAggBO> resultHandler);

  /**
   * 查询审计日志应用层协议分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   * @throws
   * @author stream.shen
   * @date 2025/7/23 16:34
  */
  ArrayList<ResAppChart> resAppProtoAppDistribution(@Param("query") LogAuditDistributionQuery logAuditQuery);

  /**
   * 按小时定时统计APP资源聚合数据
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApp>
   *
   * @author zhen.li
   * @date 2025/10/30 11:02
  */
  List<ResApp> getResAppStatisticsAggByHour();

  /**
   * 更新t_res_app_hourly_statistics表中app_id
   *
   * @param fromAppIds	合并来源APP主键ID集合
   * @param toAppId	合并目标APP主键ID
   * @return int
   * @throws
   * @author stream.shen
   * @date 2025/12/9 17:12
  */
  int updateResAppStatisticsHourly(@Param("fromAppIds") List<String> fromAppIds, @Param("toAppId") String toAppId);

  /**
   * 按小时定时统计API资源聚合数据
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApi>
   * @author zhen.li
   * @date 2025/10/30 17:07
  */
  List<ResApi> getResApiStatisticsAggByHour();

  /**
   * 更新t_res_api_hourly_statistics表中api_id
   *
   * @param fromApiIds	合并来源API主键ID集合
   * @param toApiId	合并目标API主键ID
   * @return int
   * @throws
   * @author stream.shen
   * @date 2025/12/9 15:47
  */
  int updateResApiStatisticsHourly(@Param("fromApiIds") List<String> fromApiIds, @Param("toApiId") String toApiId);

  /**
   * 按小时定时统计API资源的源数据聚合数据
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApiOriginData>
   * @author zhen.li
   * @date 2025/10/30 19:27
  */
  List<ResApiOriginData> getResApiOriginDataStatisticsAggByHour();

  /**
   * 按小时定时统计API资源的数据标签命中详情聚合数据
   *
   * @return java.util.List<ResApiDataTagHitLogStatisticsBO>
   *
   * @author zhen.li
   * @date 2025/11/13 10:59
  */
  List<ResApiDataTagHitLogStatisticsBO> getResApiDataTagHitDetailStatisticsAggByHour();

  /**
   * 行为风险对应访问域下拉框(风险性分析)
   *
   * @param query
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.ip.entity.DictIp>
   * @throws
   * @author stream.shen
   * @date 2025/11/11 19:32
  */
  ArrayList<DictIp> riskBehaviorAnalyzeDictIpSelect(@Param("query") RiskBehaviorAnalyzeQuery query);

}
