package com.dbappsecurity.aas.module.report.query.data;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.report.query.annotation.ReportData;
import com.dbappsecurity.aas.module.report.query.entity.AccessFlowDirectionVO;
import com.dbappsecurity.aas.module.report.query.entity.AlarmDistributionSummaryVO;
import com.dbappsecurity.aas.module.report.query.entity.AlarmDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.LifeCycleDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.MaxAlarmNumSipVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.RiskTrendStatisticsVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskTrendVO;
import com.dbappsecurity.aas.module.report.query.entity.SensitiveDataDistributionVO;
import com.dbappsecurity.aas.module.report.query.mapper.FrontPageQueryMapper;
import com.dbappsecurity.aas.module.report.query.utils.TrendUtil;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityMapper;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author stream.shen
 * @ClassName FrontPageQuerService.java
 * @createTime 2023/4/14 16:18:00
 */
@Slf4j
@Service
public class FrontPageQueryService {

  public static final String FRONT_PAGE_CACHE_NAME = "frontPage";
  private final RiskFragilityMapper riskFragilityMapper;

  private final FrontPageQueryMapper frontPageQueryMapper;

  public FrontPageQueryService(RiskFragilityMapper riskFragilityMapper, FrontPageQueryMapper frontPageQueryMapper) {
    this.riskFragilityMapper = riskFragilityMapper;
    this.frontPageQueryMapper = frontPageQueryMapper;
  }

  /**
   * 查询API总数
   *
   * @param reportQueryDTO 报表统一查询条件
   *
   * @return java.lang.String API总数
   *
   * @author stream.shen
   * @date 2022/6/22 17:47
   */
  @ReportData("apiTotalCount")
  public String apiTotalCount(ReportQueryDTO reportQueryDTO) {
    return this.frontPageQueryMapper.apiTotalCount().toString();
  }

  /**
   * 查询账号总数
   *
   * @param reportQueryDTO 报表统一查询条件
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2022/11/25 11:49
   */
  @ReportData("accountTotalCount")
  public String accountTotalCount(ReportQueryDTO reportQueryDTO) {
    return this.frontPageQueryMapper.accountTotalCount().toString();
  }

  /**
   * 查询应用系统的总数
   *
   * @param reportQueryDTO 报表统一查询条件
   *
   * @return java.lang.String 应用系统的总数
   *
   * @author stream.shen
   * @date 2022/6/22 17:16
   */
  @ReportData("appTotalCount")
  public String appTotalCount(ReportQueryDTO reportQueryDTO) {
    return this.frontPageQueryMapper.appTotalCount().toString();

  }

  /**
   * 查询文件类型总数
   *
   * @param reportQueryDTO 报表统一查询条件
   *
   * @return java.lang.String 文件类型总数
   *
   * @author stream.shen
   * @date 2022/6/22 17:17
   */
  @ReportData("fileTotalCount")
  public String fileTotalCount(ReportQueryDTO reportQueryDTO) {
    return this.frontPageQueryMapper.fileTotalCount().toString();
  }

  /**
   * 新增风险趋势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return com.dbappsecurity.aas.module.report.query.entity.RiskTrendVO
   *
   * @author zhen.li
   * @date 2023/2/6 14:16
   */
  @ReportData("riskTrend")
  public RiskTrendVO riskTrend(ReportQueryDTO reportQueryDTO) {
    RiskTrendVO riskTrendVO = new RiskTrendVO();
    List<RiskTrendStatisticsVO> riskFragilityTrendList = this.frontPageQueryMapper.findNewRiskFragilityTrend();
    riskTrendVO.setRiskFragilityTrend(riskFragilityTrendList);
    List<RiskTrendStatisticsVO> riskBehaviorTrendList = this.frontPageQueryMapper.findNewRiskBehaviorTrend();
    riskTrendVO.setRiskBehaviorTrend(riskBehaviorTrendList);
    return riskTrendVO;
  }

  /**
   * 生命周期分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return com.dbappsecurity.aas.module.report.query.entity.LifeCycleDistributionVO
   *
   * @author zhen.li
   * @date 2022/11/24 17:16
   */
  @ReportData("lifeCycleDistribution")
  public LifeCycleDistributionVO lifeCycleDistribution(ReportQueryDTO reportQueryDTO) {
    LifeCycleDistributionVO lifeCycleDistribution = new LifeCycleDistributionVO();
    ArrayList<ReportChart> resApiLifeCycleDistribution = this.frontPageQueryMapper.findResApiLifeCycleDistribution();
    ArrayList<ReportChart> resAppLifeCycleDistribution = this.frontPageQueryMapper.findResAppLifeCycleDistribution();
    lifeCycleDistribution.setApiLifeCycleDistribution(resApiLifeCycleDistribution);
    lifeCycleDistribution.setAppLifeCycleDistribution(resAppLifeCycleDistribution);
    return lifeCycleDistribution;
  }

  /**
   * 统计请求敏感数据特征分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return com.dbappsecurity.aas.module.report.query.entity.SensitiveDataDistributionVO
   *
   * @author stream.shen
   * @date 2023/6/2 10:39
   */
  @ReportData("sensitiveReqDataDistribution")
  public SensitiveDataDistributionVO sensitiveReqDataDistribution(ReportQueryDTO reportQueryDTO) {
    List<ReportChart> reportCharts = this.frontPageQueryMapper.findResApiReqSensitiveDataDistribution();
    return new SensitiveDataDistributionVO()
        .setApiSensitiveDataDistribution(CollectionUtil.size(reportCharts)==1?CollectionUtil.empty(List.class):reportCharts);
  }

  /**
   * 统计返回敏感数据特征分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return com.dbappsecurity.aas.module.report.query.entity.SensitiveDataDistributionVO
   *
   * @author stream.shen
   * @date 2023/6/2 10:39
   */
  @ReportData("sensitiveRspDataDistribution")
  public SensitiveDataDistributionVO sensitiveDataDistribution(ReportQueryDTO reportQueryDTO) {
    List<ReportChart> reportCharts = this.frontPageQueryMapper.findResApiRspSensitiveDataDistribution();
    return new SensitiveDataDistributionVO()
        .setApiSensitiveDataDistribution(CollectionUtil.size(reportCharts)==1?CollectionUtil.empty(List.class):reportCharts);
  }

  /**
   * 最大风险数IP TOP20
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.MaxAlarmNumSipVO>
   *
   * @author zhen.li
   * @date 2022/11/24 17:19
   */
  @ReportData("maxAlarmNumSipTop20")
  public List<MaxAlarmNumSipVO> maxAlarmNumSipTop20(ReportQueryDTO reportQueryDTO) {
    return frontPageQueryMapper.maxAlarmNumSipTop20(reportQueryDTO.getSip(), reportQueryDTO.getStartTimeMicros(),
        reportQueryDTO.getEndTimeMicros());
  }

  /**
   * 访问流向梳理
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.AccessFlowDirectionVO>
   *
   * @author zhen.li
   * @date 2023/8/1 20:07
   */
  @ReportData("accessFlowDirection")
  public List<AccessFlowDirectionVO> accessFlowDirection(ReportQueryDTO reportQueryDTO) {
    List<AccessFlowDirectionVO> accessFlowDirectionList = new ArrayList<>();
    // 参数校验
    if (StrUtil.isBlank(reportQueryDTO.getSip())) {
      log.debug("访问流向梳理，sip不能为空");
      return accessFlowDirectionList;
    }
    return frontPageQueryMapper.findAccessFlowDirection(reportQueryDTO.getSip(),
        reportQueryDTO.getStartTimeMicros(), reportQueryDTO.getEndTimeMicros());
  }

  /**
   * 告警分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.AlarmDistributionVO>
   *
   * @author zhen.li
   * @date 2022/11/24 17:16
   */
  @ReportData("alarmDistribution")
  public AlarmDistributionSummaryVO alarmDistribution(ReportQueryDTO reportQueryDTO) {
    AlarmDistributionSummaryVO alarmDistributionSummaryVO = new AlarmDistributionSummaryVO();
    List<AlarmDistributionVO> riskFragilityDistribution = this.frontPageQueryMapper.riskFragilityDistribution(reportQueryDTO);
    alarmDistributionSummaryVO.setRiskFragilityDistribution(riskFragilityDistribution);
    List<AlarmDistributionVO> riskBehaviorDistribution = this.frontPageQueryMapper.riskBehaviorDistribution(reportQueryDTO);
    alarmDistributionSummaryVO.setRiskBehaviorDistribution(riskBehaviorDistribution);
    return alarmDistributionSummaryVO;
  }

  /**
   * 统计风险趋势与日期集合比较填充方法
   *
   * @param trendList 风险趋势统计集合
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskTrendStatisticsVO>
   *
   * @author zhen.li
   * @date 2023/2/6 14:17
   */
  private List<RiskTrendStatisticsVO> compareAndFill(List<RiskTrendStatisticsVO> trendList) {
    List<RiskTrendStatisticsVO> riskTrendStatisticsList = new ArrayList<>();
    // 最近一个月的日期范围集合
    List<String> dateRangeList = TrendUtil.buildLatestMonthDateList();
    for (String date : dateRangeList) {
      RiskTrendStatisticsVO riskTrendStatistics = new RiskTrendStatisticsVO();
      riskTrendStatistics.setRiskDate(date);
      LocalDateTime startTime = LocalDateTime.parse(date + " 00:00:00",
          DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
      LocalDateTime endTime = LocalDateTime.parse(date + " 23:59:59",
          DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
      riskTrendStatistics.setStartTimeLong(startTime.toInstant(ZoneOffset.of("+8")).toEpochMilli() * 1000);
      riskTrendStatistics.setEndTimeLong(endTime.toInstant(ZoneOffset.of("+8")).toEpochMilli() * 1000);
      riskTrendStatistics.setRiskNum(0L);
      trendList.stream().filter(v -> date.equals(v.getRiskDate()))
          .forEach(vo -> riskTrendStatistics.setRiskNum(vo.getRiskNum()));
      riskTrendStatisticsList.add(riskTrendStatistics);
    }
    return riskTrendStatisticsList;
  }

}
