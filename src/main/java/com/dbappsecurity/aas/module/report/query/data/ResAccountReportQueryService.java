package com.dbappsecurity.aas.module.report.query.data;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.module.report.query.annotation.ReportData;
import com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskBehaviorQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskBehaviorVO;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskVO;
import com.dbappsecurity.aas.module.report.query.entity.ResLifeCycleVO;
import com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.report.query.mapper.ResAccountReportQueryMapper;
import com.dbappsecurity.aas.module.report.query.utils.ReportDataUtil;
import com.dbappsecurity.aas.module.report.query.utils.TrendUtil;
import com.dbappsecurity.aas.module.resources.entity.ResAccountVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiTypeEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;

/**
 * 账号资产综合分析报表
 *
 * @author zhen.li
 * @ClassName ResAccountOverallReportQueryService.java
 * @createTime 2023/3/21 11:24:00
 */
@Service
public class ResAccountReportQueryService {

  private final ResAccountReportQueryMapper resAccountReportQueryMapper;
  private final ResApiSingleReportQueryService resApiSingleReportQueryService;

  public ResAccountReportQueryService(ResAccountReportQueryMapper resAccountReportQueryMapper,
      ResApiSingleReportQueryService resApiSingleReportQueryService) {
    this.resAccountReportQueryMapper = resAccountReportQueryMapper;
    this.resApiSingleReportQueryService = resApiSingleReportQueryService;
  }

  /**
   * 账号数量
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/21 11:27
   */
  @ReportData("resAccountNum")
  public Long resAccountNum(ReportQueryDTO reportQueryDTO) {
    return this.resAccountReportQueryMapper.findResAccountNum(reportQueryDTO);
  }

  /**
   * 获取单个账号基本信息
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccountVO
   *
   * @author zhen.li
   * @date 2023/4/3 20:35
   */
  @ReportData("accountBaseInfo")
  public ResAccountVO accountBaseInfo(ReportQueryDTO reportQueryDTO) {
    return getResAccount(reportQueryDTO.getAccountId());
  }

  /**
   * 账号生命周期分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ResLifeCycleVO>
   *
   * @author zhen.li
   * @date 2023/3/21 11:32
   */
  @ReportData("resAccountLifeCycleDistribution")
  public List<ResLifeCycleVO> resAccountLifeCycleDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resAccountReportQueryMapper.findResAccountLifeCycleDistribution(reportQueryDTO);
  }

  /**
   * 账号组织架构分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/21 11:35
   */
  @ReportData("resAccountDepartmentDistribution")
  public List<ReportChart> resAccountDepartmentDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resAccountReportQueryMapper.findResAccountDepartmentDistribution(reportQueryDTO);
  }

  /**
   * 账号访问应用分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/21 11:38
   */
  @ReportData("resAccountAccessAppDistribution")
  public List<ReportChart> resAccountAccessAppDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resAccountReportQueryMapper.findResAccountAccessAppDistribution(reportQueryDTO);
  }

  /**
   * 账号访问量走势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/21 11:44
   */
  @ReportData("resAccountVisitNumTrend")
  public List<TrendVO> resAccountVisitNumTrend(ReportQueryDTO reportQueryDTO) {
    List<ResAccountVO> resAccount = this.getResAccountList(reportQueryDTO.getAccountId());
    String timeInterval = TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond());
    String intervalXUnit = TrendUtil.generateIntervalXUnit(timeInterval);
    List<TrendVO> trendVOList = this.resAccountReportQueryMapper.findResAccountVisitNumTrend(
        reportQueryDTO.getStartTimeMicros(), reportQueryDTO.getEndTimeMicros(), intervalXUnit, resAccount,
        reportQueryDTO.getAuthAppIdQueryConditionList());
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), timeInterval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * 账号传输下载文件走势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/21 14:19
   */
  @ReportData("resAccountFileDownloadTransferTrend")
  public List<TrendVO> resAccountFileDownloadTransferTrend(ReportQueryDTO reportQueryDTO) {
    return this.transferTrend(reportQueryDTO, ApiTypeEnum.DOWNLOAD);
  }

  /**
   * 账号传输上传文件走势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/21 14:19
   */
  @ReportData("resAccountFileUploadTransferTrend")
  public List<TrendVO> resAccountFileUploadTransferTrend(ReportQueryDTO reportQueryDTO) {
    return this.transferTrend(reportQueryDTO, ApiTypeEnum.UPLOAD);
  }

  /**
   * 账号传输文件走势
   *
   * @param reportQueryDTO 查询条件对象
   * @param apiTypeEnum    API操作类型枚举
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/21 14:23
   */
  public List<TrendVO> transferTrend(ReportQueryDTO reportQueryDTO, ApiTypeEnum apiTypeEnum) {
    List<ResAccountVO> resAccount = this.getResAccountList(reportQueryDTO.getAccountId());
    String timeInterval = TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond());
    String intervalXUnit = TrendUtil.generateIntervalXUnit(timeInterval);
    List<TrendVO> trendVOList = this.resAccountReportQueryMapper.findResAccountFileTransferTrend(
        reportQueryDTO.getStartTimeMicros(), reportQueryDTO.getEndTimeMicros(), apiTypeEnum.getValue(),
        intervalXUnit, resAccount,reportQueryDTO.getAuthAppIdQueryConditionList());
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), timeInterval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * 账号访问数据标签分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/21 15:10
   */
  @ReportData("resAccountAccessDataTagDistribution")
  public List<DataTagNameVO> resAccountAccessDataTagDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resAccountReportQueryMapper.findResAccountAccessDataTagDistribution(reportQueryDTO);
  }

  /**
   * 单个账号访问数据标签分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/22 9:26
   */
  @ReportData("singleAccountAccessDataTagDistribution")
  public List<DataTagNameVO> singleAccountAccessDataTagDistribution(ReportQueryDTO reportQueryDTO) {
    List<ResAccountVO> resAccount = this.getResAccountList(reportQueryDTO.getAccountId());
    Pair<Long, Long> longPair = ReportDataUtil.getStartAndEndTimeLongForBefore7Days();
    List<String> dataTagHitDetails = this.resAccountReportQueryMapper.findSingleAccountAccessDataTagDistribution(
        longPair.getLeft(), longPair.getRight(), resAccount);
    return this.resApiSingleReportQueryService.getDataTagDistribution(dataTagHitDetails);
  }

  /**
   * 风险账号等级分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/21 15:27
   */
  @ReportData("riskResAccountLevelDistribution")
  public List<RiskPolicyDistributionVO> riskResAccountLevelDistribution(ReportQueryDTO reportQueryDTO) {
    // 获取账号风险等级分布
    List<RiskPolicyDistributionVO> distributionVOList = this.resAccountReportQueryMapper.findRiskResAccountLevelDistribution(reportQueryDTO);
    // 统计所有账号数
    Long resAccountNum = this.resAccountReportQueryMapper.findResAccountNum(reportQueryDTO);
    // 统计有风险账号数
    Long riskResAccountNum = this.resAccountReportQueryMapper.findRiskResAccountNum(reportQueryDTO);
    // 无风险账号数
    long noRiskResAccountNum = resAccountNum - riskResAccountNum;
    RiskPolicyDistributionVO distributionVO = new RiskPolicyDistributionVO().setRiskPolicyLevelName(
            RiskPolicyLevelEnum.NONE)
        .setRiskPolicyNum(noRiskResAccountNum).setRiskPolicyRate(BigDecimal.ZERO);
    if (resAccountNum > 0) {
      distributionVO.setRiskPolicyRate(BigDecimal.valueOf(noRiskResAccountNum * 100.0)
          .divide(BigDecimal.valueOf(resAccountNum), 2, RoundingMode.HALF_UP));
    }
    distributionVOList.add(distributionVO);
    return distributionVOList;
  }

  /**
   * 单个账号风险等级分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.RiskPolicyDistributionVO>
   *
   * @author zhen.li
   * @date 2023/3/22 10:15
   */
  @ReportData("singleRiskResAccountLevelDistribution")
  public List<RiskPolicyDistributionVO> singleRiskResAccountRiskLevelDistribution(ReportQueryDTO reportQueryDTO) {
    List<RiskPolicyDistributionVO> distributionVOList = new ArrayList<>();
    List<ResAccountVO> resAccount = this.getResAccountList(reportQueryDTO.getAccountId());
    // 获取当前账号行为风险数量
    Long singleRiskResAccountNum = this.resAccountReportQueryMapper.findSingleRiskResAccountNum(resAccount);
    if (singleRiskResAccountNum > 0) {
      return this.resAccountReportQueryMapper.findSingleRiskResAccountRiskLevelDistribution(resAccount,
          singleRiskResAccountNum);
    }
    return distributionVOList;
  }

  /**
   * 单个账号行为风险状态分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/22 10:16
   */
  @ReportData("singleResAccountRiskHandleStatusDistribution")
  public List<ReportChart> singleResAccountRiskHandleStatusDistribution(ReportQueryDTO reportQueryDTO) {
    List<ReportChart> reportChartList = new ArrayList<>();
    List<ResAccountVO> resAccount = this.getResAccountList(reportQueryDTO.getAccountId());
    // 获取当前账号行为风险数量
    Long singleRiskResAccountNum = this.resAccountReportQueryMapper.findSingleRiskResAccountNum(resAccount);
    if (singleRiskResAccountNum > 0) {
      List<ReportChart> reportCharts = this.resAccountReportQueryMapper.findSingleResAccountRiskHandleStatusDistribution(resAccount,
          singleRiskResAccountNum);
      for (ReportChart reportChart : reportCharts) {
        reportChart.setName(RiskBehaviorHandleStatusEnum.valueOf(reportChart.getName().toUpperCase(Locale.ROOT)).getDesc());
      }
      return reportCharts;
    }
    return reportChartList;
  }

  /**
   * 风险账号策略分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/21 15:30
   */
  @ReportData("riskResAccountPolicyDistribution")
  public List<RiskPolicyDistributionVO> riskResAccountPolicyDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resAccountReportQueryMapper.findRiskResAccountPolicyDistribution(reportQueryDTO);
  }

  /**
   * 获取账号信息
   *
   * @param accountId 账号资源ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccountVO
   *
   * @author zhen.li
   * @date 2023/3/21 17:57
   */
  private ResAccountVO getResAccount(String accountId) {
    if (StrUtil.isBlank(accountId)) {
      return new ResAccountVO();
    }
    // 获取账号关联的信息
    ResAccountVO resAccount = this.resAccountReportQueryMapper.findResAccount(accountId);
    if (ObjectUtil.isNull(resAccount)) {
      return new ResAccountVO();
    }
    return resAccount;
  }
  private List<ResAccountVO> getResAccountList(String accountId) {
    if (StrUtil.isBlank(accountId)) {
      return new ArrayList<>();
    }
    // 获取账号关联的信息
    List<ResAccountVO> resAccount = this.resAccountReportQueryMapper.findResAccountList(accountId);
    if (ObjectUtil.isNull(resAccount)) {
      return new ArrayList<>();
    }
    return resAccount;
  }
  /**
   * 账号访问IP分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/21 17:30
   */
  @ReportData("singleResAccountAccessIpDistribution")
  public List<ReportChart> singleResAccountAccessIpDistribution(ReportQueryDTO reportQueryDTO) {
    List<ResAccountVO> resAccount = this.getResAccountList(reportQueryDTO.getAccountId());
    List<ReportChart> singleResAccountAccessIpDistribution = this.resAccountReportQueryMapper.findSingleResAccountAccessIpDistribution(resAccount);
    // 账号访问IP分布
    long totalCount = singleResAccountAccessIpDistribution.stream().map(ReportChart::getValue).mapToLong(Long::longValue)
        .sum();
    for (ReportChart reportChart : singleResAccountAccessIpDistribution) {
      reportChart.setRate(BigDecimal.valueOf(reportChart.getValue() * 100).divide(BigDecimal.valueOf(totalCount), 2, RoundingMode.HALF_UP));
    }
    return singleResAccountAccessIpDistribution;
  }

  /**
   * 账号清单
   *
   * @param query 查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskVO>
   *
   * @author zhen.li
   * @date 2023/3/21 16:38
   */
  public Pages<ResAccountRiskVO> getResAccountRiskList(ResAccountRiskQuery query) {
    Page<ResAccountRiskVO> page = this.resAccountReportQueryMapper.findResAccountRiskList(
        query.getPages().toMpPage(), query);
    for (ResAccountRiskVO record : page.getRecords()) {
      String accountId = record.getAccountId();
      String departmentName = this.resAccountReportQueryMapper.findResAccountDepartmentName(accountId);
      record.setDepartmentName(departmentName);
    }
    return Pages.fromMpPage(page);
  }

  /**
   * 行为清单
   *
   * @param query 查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskBehaviorVO>
   *
   * @author zhen.li
   * @date 2023/3/22 10:31
   */
  public Pages<ResAccountRiskBehaviorVO> getResAccountRiskBehaviorList(ResAccountRiskBehaviorQuery query) {
    if (StrUtil.isNotBlank(query.getAccountId())) {
      List<ResAccountVO> resAccount = getResAccountList(query.getAccountId());
      if (resAccount != null && resAccount.size()>0) {
        Page<ResAccountRiskBehaviorVO> page = this.resAccountReportQueryMapper.findResAccountRiskBehaviorList(
            query.getPages().toMpPage(), resAccount);
        return Pages.fromMpPage(page);
      }
    }
    return Pages.fromMpPage(null);
  }

}
