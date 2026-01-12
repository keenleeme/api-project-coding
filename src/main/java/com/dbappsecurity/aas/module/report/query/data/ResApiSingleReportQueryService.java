package com.dbappsecurity.aas.module.report.query.data;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.report.query.annotation.ReportData;
import com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ResApiRiskPolicyQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResApiRiskPolicyVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.report.query.mapper.ResApiSingleReportQueryMapper;
import com.dbappsecurity.aas.module.report.query.utils.ReportDataUtil;
import com.dbappsecurity.aas.module.report.query.utils.TrendUtil;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorService;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleInfoAggregationVO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;

/**
 * API资产单个统计分析报表查询
 *
 * @author zhen.li
 * @ClassName ResApiSingleReportQueryService.java
 * @createTime 2023/3/16 9:31:00
 */
@Service
public class ResApiSingleReportQueryService {

  private final ResApiSingleReportQueryMapper resApiSingleReportQueryMapper;
  private final RiskBehaviorService riskBehaviorService;

  public ResApiSingleReportQueryService(ResApiSingleReportQueryMapper resApiSingleReportQueryMapper,
      RiskBehaviorService riskBehaviorService) {
    this.resApiSingleReportQueryMapper = resApiSingleReportQueryMapper;
    this.riskBehaviorService = riskBehaviorService;
  }

  /**
   * API暴露数据标签分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/20 10:58
   */
  @ReportData("singleResApiExposedDataTagDistribution")
  public List<DataTagNameVO> singleResApiExposedDataTagDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resApiSingleReportQueryMapper.findSingleResApiExposedDataTagDistribution(reportQueryDTO);
  }

  /**
   * 获取数据标签分布
   *
   * @param dataTagHitDetails 数据标签命中详情
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/22 9:23
   */
  public List<DataTagNameVO> getDataTagDistribution(List<String> dataTagHitDetails) {
    List<DataTagNameVO> dataTagNameVOList = new ArrayList<>();
    Map<String, Set<String>> dataTagNameMap = new HashMap<>();
    for (String dataTagHitDetail : dataTagHitDetails) {
      JSONObject json = JSONObject.parseObject(dataTagHitDetail);
      for (Entry<String, Object> entry : json.entrySet()) {
        if (dataTagNameMap.containsKey(entry.getKey())) {
          Set<String> dtnSet = dataTagNameMap.get(entry.getKey());
          List<String> dtnList = JSONObject.parseObject(JSONObject.toJSONBytes(entry.getValue()), List.class);
          dtnSet.addAll(CollUtil.newHashSet(dtnList));
          dataTagNameMap.put(entry.getKey(), dtnSet);
        } else {
          List<String> dtnList = JSONObject.parseObject(JSONObject.toJSONBytes(entry.getValue()), List.class);
          dataTagNameMap.put(entry.getKey(), CollUtil.newHashSet(dtnList));
        }
      }
    }

    // 整合API暴露数据标签分布
    // 计算所有数据标签内容的总数
    AtomicLong summaryDtnCount = new AtomicLong(0L);
    dataTagNameMap.values().forEach(v -> summaryDtnCount.addAndGet(v.size()));
    BigDecimal totalNumDecimal = BigDecimal.valueOf(summaryDtnCount.get());

    for (Entry<String, Set<String>> entry : dataTagNameMap.entrySet()) {
      DataTagNameVO vo = new DataTagNameVO();
      vo.setDataTagName(entry.getKey());
      long dtnNum = entry.getValue().size();
      vo.setDataTagNameNum(dtnNum);
      BigDecimal dtnRate = BigDecimal.valueOf(dtnNum * 100.0).divide(totalNumDecimal, 2, RoundingMode.HALF_UP);
      vo.setDataTagNameRate(dtnRate);
      dataTagNameVOList.add(vo);
    }
    return dataTagNameVOList;
  }

  /**
   * API暴露数据量走势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/20 11:32
   */
  @ReportData("singleResApiExposedDataTagNumTrend")
  public List<TrendVO> singleResApiExposedDataTagNumTrend(ReportQueryDTO reportQueryDTO) {
    List<AlarmLog> alarmLogList = this.resApiSingleReportQueryMapper.findSingleResApiExposedDataTagNumTrend(
        reportQueryDTO.getStartTimeMicros(), reportQueryDTO.getEndTimeMicros(), reportQueryDTO);
    return this.riskBehaviorService.riskBehaviorUserPortraitDataTagNumTrendListWithMap(alarmLogList,
        reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(),
        TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond()));
  }

  /**
   * 单个API访问量走势
   *
   * @param reportQueryDTO	查询条件对象
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2024/5/30 19:45
   */
  @ReportData("singleResApiVisitNumTrend")
  public List<TrendVO> singleResApiVisitNumTrend(ReportQueryDTO reportQueryDTO) {
    String timeInterval = TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond());
    String intervalXUnit = TrendUtil.generateIntervalXUnit(timeInterval);
    List<TrendVO> trendVOList = this.resApiSingleReportQueryMapper.findSingleResApiVisitNumTrend(
        reportQueryDTO.getStartTimeMicros(), reportQueryDTO.getEndTimeMicros(), intervalXUnit, reportQueryDTO);
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), timeInterval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * API风险等级分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/20 11:47
   */
  @ReportData("singleRiskApiLevelDistribution")
  public List<RiskPolicyDistributionVO> singleRiskApiLevelDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resApiSingleReportQueryMapper.findSingleRiskApiLevelDistribution(reportQueryDTO);
  }

  /**
   * API风险状态分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleInfoAggregationVO>
   *
   * @author zhen.li
   * @date 2023/3/20 14:01
   */
  @ReportData("singleRiskApiHandleStatusDistribution")
  public List<RiskFragilityHandleInfoAggregationVO> singleRiskApiHandleStatusDistribution(
      ReportQueryDTO reportQueryDTO) {
    return this.resApiSingleReportQueryMapper.findSingleRiskApiHandleStatusDistribution(reportQueryDTO);
  }

  /**
   * API脆弱性清单
   *
   * @param query 查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<ResApiRiskPolicyVO>
   *
   * @author zhen.li
   * @date 2023/3/20 14:30
   */
  public Pages<ResApiRiskPolicyVO> getResApiRiskFragilityList(ResApiRiskPolicyQuery query) {
    Page<ResApiRiskPolicyVO> page = this.resApiSingleReportQueryMapper.findResApiRiskFragilityList(
        query.getPages().toMpPage(), query);
    return Pages.fromMpPage(page);
  }

}
