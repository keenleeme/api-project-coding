package com.dbappsecurity.aas.module.report.query.data;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditMapper;
import com.dbappsecurity.aas.module.report.query.annotation.ReportData;
import com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ReportResAppApiRiskPolicyVO;
import com.dbappsecurity.aas.module.report.query.entity.ResApiDataSecuritySummaryVO;
import com.dbappsecurity.aas.module.report.query.entity.ResAppApiRiskPolicyQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAppRiskAppQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAppRiskAppVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskBehaviorBodyInfoBO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyRepairedDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.report.query.mapper.ResApiDataSecurityReportQueryMapper;
import com.dbappsecurity.aas.module.report.query.utils.TrendUtil;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorBodyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAppDistributionVO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * API数据安全运营报表查询
 *
 * @author zhen.li
 * @ClassName ResApiDataSecurityReportQueryService.java
 * @createTime 2023/3/14 9:28:00
 */
@Slf4j
@Service
public class ResApiDataSecurityReportQueryService {

  private final ResApiDataSecurityReportQueryMapper resApiDataSecurityReportQueryMapper;
  private final ResAppMapper resAppMapper;
  private final ResApiMapper resApiMapper;
  private final LogAuditMapper logAuditMapper;

  public ResApiDataSecurityReportQueryService(ResApiDataSecurityReportQueryMapper resApiDataSecurityReportQueryMapper,
      ResAppMapper resAppMapper, ResApiMapper resApiMapper, LogAuditMapper logAuditMapper) {
    this.resApiDataSecurityReportQueryMapper = resApiDataSecurityReportQueryMapper;
    this.resAppMapper = resAppMapper;
    this.resApiMapper = resApiMapper;
    this.logAuditMapper = logAuditMapper;
  }

  /**
   * API数据安全运营综合概述
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return com.dbappsecurity.aas.module.report.query.entity.ResApiDataSecuritySummaryVO
   *
   * @author zhen.li
   * @date 2023/3/14 11:25
   */
  @ReportData("resApiDataSecuritySummary")
  public ResApiDataSecuritySummaryVO resApiDataSecuritySummary(ReportQueryDTO reportQueryDTO) {
    ResApiDataSecuritySummaryVO apiDataSecuritySummary = new ResApiDataSecuritySummaryVO();
    // 时间范围
    apiDataSecuritySummary.setStartTime(reportQueryDTO.getStartTimeSeconds());
    apiDataSecuritySummary.setEndTime(reportQueryDTO.getEndTimeSeconds());
    List<CompletableFuture<Void>> futures = new ArrayList<>();
    // 活跃资产统计
    this.fillActiveResourcesNum(apiDataSecuritySummary,reportQueryDTO.getAuthAppIdList(), futures);
    // 活跃风险情况统计
    this.fillActiveRiskInfo(apiDataSecuritySummary,reportQueryDTO.getAuthAppIdList(), futures);

    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

    return apiDataSecuritySummary;
  }

  /**
   * 填充活跃资产统计数量
   *
   * @param summary API数据安全统计VO类
   *
   * @author zhen.li
   * @date 2023/3/14 11:16
   */
  private void fillActiveResourcesNum(ResApiDataSecuritySummaryVO summary,List<String> authAppIdList, List<CompletableFuture<Void>> futures) {
    CompletableFuture<Void> c1 = CompletableFuture.runAsync(() -> {
      // 应用活跃资产
      Long activeAppNum = this.resApiDataSecurityReportQueryMapper.findActiveAppNum(authAppIdList, summary.getStartTime(), summary.getEndTime());
      summary.setActiveAppNum(activeAppNum);
    });
    futures.add(c1);
    CompletableFuture<Void> c3 = CompletableFuture.runAsync(() -> {
      // 账号活跃资产
      Long activeAccountNum = this.resApiDataSecurityReportQueryMapper.findActiveAccountNum(authAppIdList, summary.getStartTime(), summary.getEndTime());
      summary.setActiveAccountNum(activeAccountNum);
    });
    futures.add(c3);
  }

  /**
   * 填充活跃风险情况统计数量
   *
   * @param summary API数据安全统计VO类
   *
   * @author zhen.li
   * @date 2023/3/14 11:18
   */
  private void fillActiveRiskInfo(ResApiDataSecuritySummaryVO summary,List<String> authAppIdList, List<CompletableFuture<Void>> futures) {
    CompletableFuture<Void> c4 = CompletableFuture.runAsync(() -> {
      // 脆弱性风险总数统计
      Long fragilityRiskNum = this.resApiDataSecurityReportQueryMapper.findActiveFragilityRiskNum(authAppIdList, summary.getStartTime(), summary.getEndTime());
      summary.setFragilityRiskNum(fragilityRiskNum);
    });
    futures.add(c4);
    CompletableFuture<Void> c5 = CompletableFuture.runAsync(() -> {
      // 脆弱性风险严重等级数量统计
      List<RiskPolicyDistributionVO> riskFragilityLevels = this.resApiDataSecurityReportQueryMapper.findActiveRiskFragilityLevelList(
              authAppIdList, summary.getStartTime(), summary.getEndTime());
      summary.setFragilityRiskLevels(riskFragilityLevels);
    });
    futures.add(c5);
    CompletableFuture<Void> c6 = CompletableFuture.runAsync(() -> {
      // 行为风险总数统计
      Long behaviorRiskNum = this.resApiDataSecurityReportQueryMapper.findActiveBehaviorRiskNum(authAppIdList, summary.getStartTime(), summary.getEndTime());
      summary.setBehaviorRiskNum(behaviorRiskNum);
    });
    futures.add(c6);
    CompletableFuture<Void> c7 = CompletableFuture.runAsync(() -> {
      // 行为风险严重等级数量统计
      List<RiskPolicyDistributionVO> riskBehaviorLevels = this.resApiDataSecurityReportQueryMapper.findActiveRiskBehaviorLevelList(
              authAppIdList, summary.getStartTime(), summary.getEndTime());
      summary.setBehaviorRiskLevels(riskBehaviorLevels);
    });
    futures.add(c7);
  }

  /**
   * 获取活跃API数量
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/4/3 20:41
   */
  @ReportData("activeApiNum")
  public Long activeApiNum(ReportQueryDTO reportQueryDTO) {
    long startMills = System.currentTimeMillis();
    // 1、从审计日志中查询去重API数量
    Long activeApiNum = this.resApiDataSecurityReportQueryMapper.findActiveApiNum(
            reportQueryDTO.getAuthAppIdList(), reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSeconds());
    log.info("统计API活跃资产数据耗时：{} ms", System.currentTimeMillis() - startMills);
    return activeApiNum;
  }

  /**
   * API访问量走势分析
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/14 13:51
   */
  @ReportData("resApiVisitNumTrend")
  public List<TrendVO> resApiVisitNumTrend(ReportQueryDTO reportQueryDTO) {
    String timeInterval = TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond());
    String intervalXUnit = TrendUtil.generateIntervalXUnit(timeInterval);
    List<TrendVO> trendVOList = this.resApiDataSecurityReportQueryMapper.findResApiVisitNumTrend(
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSeconds(), intervalXUnit,
        reportQueryDTO.getAuthAppIdQueryConditionList());
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), timeInterval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * 敏感特征分析
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/14 14:16
   */
  @ReportData("resApiSensitiveDataAnalysis")
  public List<DataTagNameVO> resApiSensitiveDataAnalysis(ReportQueryDTO reportQueryDTO) {
    // 查询敏感特征分析
    List<DataTagNameVO> dataTagNameVOList = this.resApiDataSecurityReportQueryMapper.findResApiSensitiveDataAnalysis(
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSecond(), null,
        reportQueryDTO.getAuthAppIdQueryConditionList());
    dataTagNameVOList.sort((o1, o2) -> o1.getDataTagNameNum() > o2.getDataTagNameNum() ? -1 : 1);
    return dataTagNameVOList;
  }

  /**
   * 脆弱性风险策略分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 14:27
   */
  @ReportData("riskApiFragilityRiskPolicyDistribution")
  public List<RiskPolicyDistributionVO> riskApiFragilityRiskPolicyDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resApiDataSecurityReportQueryMapper.findRiskApiFragilityRiskPolicyDistribution(
        reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSecond(),
        this.getFragilityRiskNum(reportQueryDTO));
  }

  /**
   * 获取时间范围内脆弱性风险数量
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/20 9:57
   */
  private Long getFragilityRiskNum(ReportQueryDTO reportQueryDTO) {
    // 脆弱性风险总数统计
    return this.resApiDataSecurityReportQueryMapper.findFragilityRiskNum(reportQueryDTO.getAuthAppIdList(), reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSecond());
  }

  /**
   * 脆弱性风险等级分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 14:27
   */
  @ReportData("riskApiFragilityRiskLevelDistribution")
  public List<RiskPolicyDistributionVO> riskApiFragilityRiskLevelDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resApiDataSecurityReportQueryMapper.findRiskApiFragilityRiskLevelDistribution(
        reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSecond(),
        this.getFragilityRiskNum(reportQueryDTO));
  }

  /**
   * 脆弱性风险新增趋势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/14 16:05
   */
  @ReportData("riskApiFragilityRiskIncreasingTrend")
  public List<TrendVO> riskApiFragilityRiskIncreasingTrend(ReportQueryDTO reportQueryDTO) {
    String timeInterval = TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond());
    String intervalXUnit = TrendUtil.generateIntervalXUnit(timeInterval);
    List<TrendVO> trendVOList = this.resApiDataSecurityReportQueryMapper.findRiskApiFragilityRiskIncreasingTrend(
        reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSecond(),
        intervalXUnit, TrendUtil.getTimeFormatSql(timeInterval));
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), timeInterval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * 脆弱性风险新增已修复趋势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/14 16:24
   */
  @ReportData("riskApiFragilityRiskIncreasingRepairedTrend")
  public List<TrendVO> riskApiFragilityRiskIncreasingRepairedTrend(ReportQueryDTO reportQueryDTO) {
    String timeInterval = TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond());
    String intervalXUnit = TrendUtil.generateIntervalXUnit(timeInterval);
    List<TrendVO> trendVOList = this.resApiDataSecurityReportQueryMapper.findRiskApiFragilityRiskIncreasingRepairedTrend(
        reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSecond(),
        intervalXUnit, TrendUtil.getTimeFormatSql(timeInterval));
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), timeInterval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * 脆弱性修复统计
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyRepairedDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 16:54
   */
  @ReportData("riskApiFragilityRiskRepairedSummary")
  public List<RiskPolicyRepairedDistributionVO> riskApiFragilityRiskRepairedSummary(ReportQueryDTO reportQueryDTO) {
    List<RiskPolicyRepairedDistributionVO> riskRepairedSummary = this.resApiDataSecurityReportQueryMapper.findRiskApiFragilityRiskRepairedSummary(
        reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSecond());
    RiskPolicyRepairedDistributionVO summaryVO = new RiskPolicyRepairedDistributionVO()
        .setRiskPolicyLevelRepairedName("总计").setRiskPolicyNum(0L).setRiskPolicyRepairedNum(0L)
        .setRiskPolicyRepairedRate(BigDecimal.ZERO);
    riskRepairedSummary.forEach(vo -> {
      summaryVO.setRiskPolicyNum(summaryVO.getRiskPolicyNum() + vo.getRiskPolicyNum());
      summaryVO.setRiskPolicyRepairedNum(summaryVO.getRiskPolicyRepairedNum() + vo.getRiskPolicyRepairedNum());
      vo.setRiskPolicyLevelRepairedName(vo.getRiskPolicyLevelName().getDesc());
      BigDecimal riskPolicyRepairedRate = BigDecimal.ZERO;
      if (vo.getRiskPolicyNum() != 0) {
        riskPolicyRepairedRate = new BigDecimal(vo.getRiskPolicyRepairedNum() * 100).divide(
            new BigDecimal(vo.getRiskPolicyNum()), 2, RoundingMode.HALF_UP);
      }
      vo.setRiskPolicyRepairedRate(riskPolicyRepairedRate);
    });
    if (summaryVO.getRiskPolicyNum() != 0) {
      BigDecimal decimal = new BigDecimal(summaryVO.getRiskPolicyRepairedNum() * 100).divide(
          new BigDecimal(summaryVO.getRiskPolicyNum()), 2, RoundingMode.HALF_UP);
      summaryVO.setRiskPolicyRepairedRate(decimal);
    }
    riskRepairedSummary.add(summaryVO);
    return riskRepairedSummary;
  }

  /**
   * 脆弱性应用TOP10
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAppDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 17:03
   */
  @ReportData("riskApiFragilityAppTop10")
  public List<RiskFragilityAppDistributionVO> riskApiFragilityAppTop10(ReportQueryDTO reportQueryDTO) {
    return this.resApiDataSecurityReportQueryMapper.findRiskApiFragilityAppTop10(reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSeconds());
  }

  /**
   * 行为风险策略分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 17:19
   */
  @ReportData("riskApiBehaviorRiskPolicyDistribution")
  public List<RiskPolicyDistributionVO> riskApiBehaviorRiskPolicyDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resApiDataSecurityReportQueryMapper.findRiskApiBehaviorRiskPolicyDistribution(
        reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSeconds(),
        this.getBehaviorRiskNum(reportQueryDTO));
  }

  /**
   * 获取时间范围内行为风险数量
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/20 9:52
   */
  private Long getBehaviorRiskNum(ReportQueryDTO reportQueryDTO) {
    // 行为风险总数统计
    return this.resApiDataSecurityReportQueryMapper.findBehaviorRiskNum(reportQueryDTO.getAuthAppIdList(), reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSeconds());
  }

  /**
   * 行为风险等级分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/14 17:22
   */
  @ReportData("resApiBehaviorRiskLevelDistribution")
  public List<RiskPolicyDistributionVO> resApiBehaviorRiskLevelDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resApiDataSecurityReportQueryMapper.findRiskApiBehaviorRiskLevelDistribution(
        reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSeconds(),
        this.getBehaviorRiskNum(reportQueryDTO));
  }

  /**
   * 行为风险新增趋势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/14 17:29
   */
  @ReportData("riskApiBehaviorRiskIncreasingTrend")
  public List<TrendVO> riskApiBehaviorRiskIncreasingTrend(ReportQueryDTO reportQueryDTO) {
    String timeInterval = TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond());
    String intervalXUnit = TrendUtil.generateIntervalXUnit(timeInterval);
    List<TrendVO> trendVOList = this.resApiDataSecurityReportQueryMapper.findRiskApiBehaviorRiskIncreasingTrend(
        reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSeconds(),
        intervalXUnit, TrendUtil.getTimeFormatSql(timeInterval));
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), timeInterval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * 行为风险新增已修复风险数趋势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/14 17:35
   */
  @ReportData("riskApiBehaviorRiskIncreasingConfirmedTrend")
  public List<TrendVO> riskApiBehaviorRiskIncreasingConfirmedTrend(ReportQueryDTO reportQueryDTO) {
    String timeInterval = TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond());
    String intervalXUnit = TrendUtil.generateIntervalXUnit(timeInterval);
    List<TrendVO> trendVOList = this.resApiDataSecurityReportQueryMapper.findRiskApiBehaviorRiskIncreasingConfirmedTrend(
        reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSeconds(),
        intervalXUnit, TrendUtil.getTimeFormatSql(timeInterval));
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), timeInterval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * 风险主体TOP5
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/14 19:11
   */
  @ReportData("riskApiBehaviorRiskBodyInfoTop5")
  public List<ReportChart> riskApiBehaviorRiskBodyInfoTop5(ReportQueryDTO reportQueryDTO) {
    List<ReportChart> reportChartList = new ArrayList<>();
    List<RiskBehaviorBodyInfoBO> riskBodyInfoTop5 = this.resApiDataSecurityReportQueryMapper.findRiskApiBehaviorRiskBodyInfoTop5(
        reportQueryDTO.getAuthAppIdList(),
        reportQueryDTO.getStartTimeSeconds(), reportQueryDTO.getEndTimeSeconds());
    for (RiskBehaviorBodyInfoBO infoBO : riskBodyInfoTop5) {
      ReportChart reportChart = new ReportChart();
      RiskBehaviorBodyClassEnum riskBehaviorBodyClass = infoBO.getRiskBehaviorBodyClass();
      JSONObject behaviorBodyInfo = JSONObject.parseObject(infoBO.getRiskBehaviorBodyInfo());
      if (RiskBehaviorBodyClassEnum.IP.equals(riskBehaviorBodyClass)) {
        String ip = behaviorBodyInfo.getString("ip");
        reportChart.setName(ip);
      }
      if (RiskBehaviorBodyClassEnum.ACCOUNT.equals(riskBehaviorBodyClass)) {
        String accountName = behaviorBodyInfo.getString("accountName");
        reportChart.setName(accountName);
      }
      reportChart.setValue(infoBO.getRiskBehaviorPolicyNum());
      reportChartList.add(reportChart);
    }
    return reportChartList;
  }

  /**
   * 资产风险情况分析-脆弱性清单(API) 分页查询 - DescribeReportResAppApiRiskPolicyList
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.report.query.entity.ReportResAppApiRiskPolicyVO>
   *
   * @author stream.shen
   * @date 2023/3/17 13:55
   */
  public Pages<ReportResAppApiRiskPolicyVO> resAppApiRiskPolicyList(ResAppApiRiskPolicyQuery query) {
    Page<ReportResAppApiRiskPolicyVO> page = this.resAppMapper.resAppApiRiskPolicyList(query.getPages().toMpPage(),
        query);
    return Pages.fromMpPage(page);
  }

  /**
   * 资产基本情况分析-应用清单风险API列表查询(以风险API数量排序) - DescribeReportResAppRiskAppList
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.report.query.entity.ResAppRiskAppVO>
   *
   * @author stream.shen
   * @date 2023/3/17 13:56
   */
  public Pages<ResAppRiskAppVO> resAppRiskAppList(ResAppRiskAppQuery query) {
    Page<ResAppRiskAppVO> page = this.resAppMapper.resAppRiskAppList(query.getPages().toMpPage(), query);
    return Pages.fromMpPage(page);
  }

}
