package com.dbappsecurity.aas.module.report.query.data;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.report.query.annotation.ReportData;
import com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ResAppRiskTop10VO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.report.query.mapper.ResAppAnalyseReportQueryMapper;
import com.dbappsecurity.aas.module.report.query.utils.TrendUtil;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;

import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 应用分析报表
 *
 * @author stream.shen
 * @ClassName AppAnaylze.java
 * @createTime 2023/3/15 13:40:00
 */
@Slf4j
@Service
public class ResAppAnalyseReportQueryService {

  private final ResAppMapper resAppMapper;

  private final ResApiMapper resApiMapper;

  private final ResAppAnalyseReportQueryMapper resAppAnalyseReportQueryMapper;

  public ResAppAnalyseReportQueryService(ResAppMapper resAppMapper, ResApiMapper resApiMapper,
      ResAppAnalyseReportQueryMapper resAppAnalyseReportQueryMapper) {
    this.resAppMapper = resAppMapper;
    this.resApiMapper = resApiMapper;
    this.resAppAnalyseReportQueryMapper = resAppAnalyseReportQueryMapper;
  }

  /**
   * 应用数量
   *
   * @return long
   *
   * @author stream.shen
   * @date 2023/3/16 13:48
   */
  @ReportData("resAppNum")
  public long resAppNum(ReportQueryDTO reportQueryDTO) {
    return this.resAppAnalyseReportQueryMapper.resAppNum(reportQueryDTO.getAuthAppIdList());
  }

  /**
   * 资产基本情况分析-应用状态分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/15 15:23
   */
  @ReportData("resAppStatusDistribution")
  public List<CommandDistributionVO> resAppStatusDistribution(ReportQueryDTO reportQueryDTO) {
    return resAppMapper.resAppStatusNewDistribution(reportQueryDTO);
  }

  /**
   * 资产基本情况分析-应用生命周期分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/15 15:49
   */
  @ReportData("resAppLifeCycleDistribution")
  public List<CommandDistributionVO> resAppLifeCycleDistribution(ReportQueryDTO reportQueryDTO) {
    return resAppMapper.resAppLifeCycleNewDistribution(reportQueryDTO);
  }

  /**
   * 资产暴露面分析-应用访问域分布(API)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/15 15:51
   */
  @ReportData("resAppSrcDomainApiDistribution")
  public List<CommandDistributionVO> resAppSrcDomainApiDistribution(ReportQueryDTO reportQueryDTO) {
    return resApiMapper.resAppSrcDomainApiDistribution(reportQueryDTO.getAppId());
  }

  /**
   * 资产暴露面分析-应用访问与分布(APP)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 13:54
   */
  @ReportData("resAppDestDomainAppDistribution")
  public List<CommandDistributionVO> resAppDestDomainAppDistribution(ReportQueryDTO reportQueryDTO) {
    return resAppMapper.resAppDestDomainAppDistribution(reportQueryDTO);
  }

  /**
   * 资产暴露面分析-应用访问量趋势(入参为应用主键ID)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author stream.shen
   * @date 2023/3/16 14:11
   */
  @ReportData("resAppVisitNumTrend")
  public List<TrendVO> resAppVisitNumTrend(ReportQueryDTO reportQueryDTO) {
    String interval = TrendUtil.getTimeInterval(reportQueryDTO.getTimeDifferenceSecond());
    List<TrendVO> trendVOList = resAppAnalyseReportQueryMapper.resAppVisitNumTrend(reportQueryDTO.getStartTimeMicros(),
        reportQueryDTO.getEndTimeMicros(), reportQueryDTO.getAppId(),reportQueryDTO.getAuthAppIdListInCk(),
        TrendUtil.generateIntervalXUnit(interval));
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), interval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * 资产风险情况分析-风险应用等级分布(APP)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 15:14
   */
  @ReportData("resAppRiskLevelAppDistribution")
  public List<CommandDistributionVO> resAppRiskLevelAppDistribution(ReportQueryDTO reportQueryDTO) {
    return resAppMapper.resAppRiskLevelAppDistribution(reportQueryDTO);
  }

  /**
   * 资产风险情况分析-风险应用等级分布(API)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 15:35
   */
  @ReportData("resAppRiskLevelApiDistribution")
  public List<CommandDistributionVO> resAppRiskLevelApiDistribution(ReportQueryDTO reportQueryDTO) {
    if (CharSequenceUtil.isNotBlank(reportQueryDTO.getAppId())) {
      return resApiMapper.resAppRiskLevelApiDistribution(reportQueryDTO.getAppId());
    } else {
      return CollectionUtil.empty(List.class);
    }
  }

  /**
   * 资产风险情况分析-风险应用策略分布(APP)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 16:08
   */
  @ReportData("resAppRiskPolicyAppDistribution")
  public List<CommandDistributionVO> resAppRiskPolicyAppDistribution(ReportQueryDTO reportQueryDTO) {
    return resAppMapper.resAppRiskPolicyAppDistribution(reportQueryDTO);
  }

  /**
   * 资产风险情况风险-风险应用策略分布(API)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 17:02
   */
  @ReportData("resAppRiskPolicyApiDistribution")
  public List<CommandDistributionVO> resAppRiskPolicyApiDistribution(ReportQueryDTO reportQueryDTO) {
    return resApiMapper.resAppRiskPolicyApiDistribution(reportQueryDTO.getAppId());
  }

  /**
   * 资产风险情况风险-脆弱性应用TOP10(APP)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ResAppRiskTop10VO>
   *
   * @author stream.shen
   * @date 2023/3/16 17:24
   */
  @ReportData("resAppRiskTop10")
  public List<ResAppRiskTop10VO> resAppRiskTop10(ReportQueryDTO reportQueryDTO) {
    return resAppMapper.resAppRiskTop10(reportQueryDTO);
  }
}
