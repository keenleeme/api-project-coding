package com.dbappsecurity.aas.module.report.query.data;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.report.query.annotation.ReportData;
import com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ResLifeCycleVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyRepairedDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.report.query.mapper.ResApiOverallReportQueryMapper;
import com.dbappsecurity.aas.module.report.query.utils.ReportDataUtil;
import com.dbappsecurity.aas.module.report.query.utils.TrendUtil;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import io.netty.util.concurrent.DefaultThreadFactory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;

/**
 * API资产综合统计分析报表查询
 *
 * @author zhen.li
 * @ClassName ResApiOverallReportQueryService.java
 * @createTime 2023/3/15 9:57:00
 */
@Slf4j
@Service
public class ResApiOverallReportQueryService {

  private final ResApiOverallReportQueryMapper resApiOverallReportQueryMapper;
  private final ResApiDataSecurityReportQueryService resApiDataSecurityReportQueryService;

  public ResApiOverallReportQueryService(ResApiOverallReportQueryMapper resApiOverallReportQueryMapper,
      ResApiDataSecurityReportQueryService resApiDataSecurityReportQueryService) {
    this.resApiOverallReportQueryMapper = resApiOverallReportQueryMapper;
    this.resApiDataSecurityReportQueryService = resApiDataSecurityReportQueryService;
  }

  /**
   * API数量
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/15 10:03
   */
  @ReportData("resApiNum")
  public Long resApiNum(ReportQueryDTO reportQueryDTO) {
    return this.resApiOverallReportQueryMapper.findResApiNum(reportQueryDTO);
  }

  /**
   * 判断API资源是否为空，若为空，相关统计都直接返回空; 提高响应速度，当然也可以防止SQL执行过程 求百分比时 除以0 报错
   *
   * @return boolean
   *
   * @author zhen.li
   * @date 2023/3/15 10:24
   */
  private boolean checkApiNull(ReportQueryDTO reportQueryDTO) {
    return this.resApiNum(reportQueryDTO) == 0L;
  }

  /**
   * API生命周期分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ResLifeCycleVO>
   *
   * @author zhen.li
   * @date 2023/3/15 10:26
   */
  @ReportData("resApiLifeCycleDistribution")
  public List<ResLifeCycleVO> resApiLifeCycleDistribution(ReportQueryDTO reportQueryDTO) {
    // 判空
    if (checkApiNull(reportQueryDTO)) {
      return new ArrayList<>();
    }
    return this.resApiOverallReportQueryMapper.findResApiLifeCycleDistribution(reportQueryDTO);
  }

  /**
   * API返回类型分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/15 11:10
   */
  @ReportData("resApiContentTypeDistribution")
  public List<ReportChart> resApiContentTypeDistribution(ReportQueryDTO reportQueryDTO) {
    // 判空
    if (checkApiNull(reportQueryDTO)) {
      return new ArrayList<>();
    }
    return this.resApiOverallReportQueryMapper.findResApiContentTypeDistribution(reportQueryDTO);
  }

  /**
   * API暴露数据标签分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/15 11:36
   */
  @ReportData("resApiExposedDataTagDistribution")
  public List<DataTagNameVO> resApiExposedDataTagDistribution(ReportQueryDTO reportQueryDTO) {
    Pair<LocalDateTime, LocalDateTime> dateTimePair = ReportDataUtil.getStartAndEndTimeForBefore7Days();
    return this.resApiOverallReportQueryMapper.findResApiExposedDataTagDistribution(reportQueryDTO,dateTimePair.getLeft(), dateTimePair.getRight());
  }

  /**
   * API暴露数据量走势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/15 11:50
   */
  @ReportData("resApiExposedDataTagNumTrend")
  public List<TrendVO> resApiExposedDataTagNumTrend(ReportQueryDTO reportQueryDTO) {
    return this.handleDataTagNumTrendBySegments(reportQueryDTO);
  }

  /**
   * API访问量走势
   *
   * @param reportQueryDTO	查询条件对象
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2024/6/6 14:04
   */
  @ReportData("overallResApiVisitNumTrend")
  public List<TrendVO> resApiVisitNumTrend(ReportQueryDTO reportQueryDTO) {
    String timeInterval = TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond());
    String intervalXUnit = TrendUtil.generateIntervalXUnit(timeInterval);
    List<TrendVO> trendVOList = this.resApiOverallReportQueryMapper.findResApiVisitNumTrend(
        reportQueryDTO.getAuthAppIdQueryConditionList(), reportQueryDTO.getStartTimeMicros(), reportQueryDTO.getEndTimeMicros(),
        intervalXUnit);
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), timeInterval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * 获取分段数
   *
   * @param size 数组大小
   * @return int
   *
   * @author zhen.li
   * @date 2023/4/20 19:35
  */
  private int getSegments(Long size) {
    int segments = 1;
    int segmentThreshold = 50000;
    if (size < segmentThreshold) {
      return segments;
    }
    segments = size.intValue() / segmentThreshold;
    if (size % segmentThreshold != 0) {
      segments++;
    }
    return segments;
  }

  /**
   * 根据分段数处理数据量趋势
   *
   * @param reportQueryDTO 条件查询对象
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/4/20 19:35
   */
  private List<TrendVO> handleDataTagNumTrendBySegments(ReportQueryDTO reportQueryDTO) {
    List<TrendVO> trendVOList = new ArrayList<>();
    Map<Long, List<ReportQueryDTO>> segmentsRangeMap = ReportDataUtil.getDateTimeSegmentsRange(
        reportQueryDTO.getStartTime(), reportQueryDTO.getEndTime(), 1);
    ThreadPoolExecutor executor = new ThreadPoolExecutor(10, 10, 0L, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(), new DefaultThreadFactory("dataTagNum-thread-pool-"));
    try {
      for (Entry<Long, List<ReportQueryDTO>> entry : segmentsRangeMap.entrySet()) {
        TrendVO trendVO = new TrendVO();
        Long trendTime = entry.getKey();
        trendVO.setTrendTime(trendTime / 1000);
        ReportQueryDTO reportDto = entry.getValue().get(0);
        // 计算该时间段内的带有数据标签的审计日志数量
        Long dataTagNumCount = this.resApiOverallReportQueryMapper.findResApiExposedDataTagNumCount(
            reportDto.getStartTimeMicros(), reportDto.getEndTimeMicros());
        int segments = getSegments(dataTagNumCount);
        List<ReportQueryDTO> dtoList = ReportDataUtil.getDateTimeRange(reportDto.getStartTime(),
            reportDto.getEndTime(), segments);
        CountDownLatch countDownLatch = new CountDownLatch(dtoList.size());
        Map<String, Set<String>> dataTagNameMap = new ConcurrentHashMap<>();
        try {
          for (ReportQueryDTO dto : dtoList) {
            executor.submit(() -> {
              try {
                List<AlarmLog> alarmLogList = this.resApiOverallReportQueryMapper.findResApiExposedDataTagNumTrend(
                    dto.getStartTimeMicros(), dto.getEndTimeMicros());
                for (AlarmLog alarmLog : alarmLogList) {
                  Map<String, List<String>> map1 = JSONObject.parseObject(alarmLog.getExt7(), Map.class);
                  for (Entry<String, List<String>> extEntry : map1.entrySet()) {
                    Set<String> dataTagNameSet = dataTagNameMap.get(extEntry.getKey());
                    Set<String> valueSet = new LinkedHashSet<>(extEntry.getValue());
                    if (CollUtil.isEmpty(dataTagNameSet)) {
                      dataTagNameSet = valueSet;
                    } else {
                      dataTagNameSet.addAll(valueSet);
                    }
                    dataTagNameMap.put(extEntry.getKey(), dataTagNameSet);
                  }
                }
              } catch (Exception e) {
                log.error("计算API去重数据量趋势异常：", e);
              } finally {
                countDownLatch.countDown();
              }
            });
          }
          countDownLatch.await();
        } catch (Exception e) {
          log.warn("多线程计算API去重数据量趋势异常：", e);
        }
        AtomicLong trendValue = new AtomicLong(0L);
        dataTagNameMap.forEach((key, value) -> trendValue.addAndGet(value.size()));
        trendVO.setTrendValue(trendValue.get());
        trendVOList.add(trendVO);
      }
    }  finally {
      if (executor != null) {
        executor.shutdown();
      }
    }
    return trendVOList;
  }

  /**
   * 风险API等级分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/15 16:10
   */
  @ReportData("riskApiLevelDistribution")
  public List<RiskPolicyDistributionVO> riskApiLevelDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resApiOverallReportQueryMapper.findRiskApiLevelDistribution(reportQueryDTO);
  }

  /**
   * API新增风险趋势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/15 16:13
   */
  @ReportData("resApiIncreasingRiskTrend")
  public List<TrendVO> resApiIncreasingRiskTrend(ReportQueryDTO reportQueryDTO) {
    return this.resApiDataSecurityReportQueryService.riskApiFragilityRiskIncreasingTrend(reportQueryDTO);
  }

  /**
   * 风险API策略分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/15 16:10
   */
  @ReportData("riskApiPolicyDistribution")
  public List<RiskPolicyDistributionVO> riskApiPolicyDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resApiOverallReportQueryMapper.findRiskApiPolicyDistribution(reportQueryDTO);
  }

  /**
   * API脆弱性修复统计
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyRepairedDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/15 16:25
   */
  @ReportData("resApiFragilityRepairedSummary")
  public List<RiskPolicyRepairedDistributionVO> resApiFragilityRepairedSummary(ReportQueryDTO reportQueryDTO) {
    List<RiskPolicyRepairedDistributionVO> riskRepairedSummary = this.resApiOverallReportQueryMapper.findResApiFragilityRepairedSummary(reportQueryDTO);
    RiskPolicyRepairedDistributionVO summaryVO = new RiskPolicyRepairedDistributionVO()
        .setRiskPolicyLevelRepairedName("总计").setRiskPolicyHandledNum(0L).setRiskPolicyRepairedNum(0L)
        .setRiskPolicyRepairedRate(BigDecimal.ZERO);
    riskRepairedSummary.forEach(vo -> {
      summaryVO.setRiskPolicyHandledNum(summaryVO.getRiskPolicyHandledNum() + vo.getRiskPolicyHandledNum());
      summaryVO.setRiskPolicyRepairedNum(summaryVO.getRiskPolicyRepairedNum() + vo.getRiskPolicyRepairedNum());
      vo.setRiskPolicyLevelRepairedName(vo.getRiskPolicyLevelName().getDesc());
      BigDecimal riskPolicyRepairedRate = BigDecimal.ZERO;
      if (vo.getRiskPolicyHandledNum() != 0) {
        riskPolicyRepairedRate = new BigDecimal(vo.getRiskPolicyRepairedNum() * 100).divide(
            new BigDecimal(vo.getRiskPolicyHandledNum()), 2, RoundingMode.HALF_UP);
      }
      vo.setRiskPolicyRepairedRate(riskPolicyRepairedRate);
    });
    if (summaryVO.getRiskPolicyHandledNum() != 0) {
      BigDecimal decimal = new BigDecimal(summaryVO.getRiskPolicyRepairedNum() * 100).divide(
          new BigDecimal(summaryVO.getRiskPolicyHandledNum()), 2, RoundingMode.HALF_UP);
      summaryVO.setRiskPolicyRepairedRate(decimal);
    }
    riskRepairedSummary.add(summaryVO);
    return riskRepairedSummary;
  }

}
