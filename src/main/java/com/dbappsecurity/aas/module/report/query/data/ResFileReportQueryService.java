package com.dbappsecurity.aas.module.report.query.data;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.dbappsecurity.aas.module.report.query.annotation.ReportData;
import com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ResFileTransferAppVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.report.query.mapper.ResFileReportQueryMapper;
import com.dbappsecurity.aas.module.report.query.utils.TrendUtil;
import com.dbappsecurity.aas.module.resources.entity.ResFileVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiTypeEnum;
import java.util.List;

import org.springframework.stereotype.Service;

/**
 * 文件资产综合分析报表
 *
 * @author zhen.li
 * @ClassName ResFileReportQueryService.java
 * @createTime 2023/3/22 15:44:00
 */
@Service
public class ResFileReportQueryService {

  private final ResFileReportQueryMapper resFileReportQueryMapper;
  private final ResApiSingleReportQueryService resApiSingleReportQueryService;

  public ResFileReportQueryService(ResFileReportQueryMapper resFileReportQueryMapper,
      ResApiSingleReportQueryService resApiSingleReportQueryService) {
    this.resFileReportQueryMapper = resFileReportQueryMapper;
    this.resApiSingleReportQueryService = resApiSingleReportQueryService;
  }

  /**
   * 文件数量
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/22 15:55
   */
  @ReportData("resFileNum")
  public Long resFileNum(ReportQueryDTO reportQueryDTO) {
    return resFileReportQueryMapper.findResFileNum(reportQueryDTO);
  }

  /**
   * 文件类型分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/22 15:56
   */
  @ReportData("resFileTypeDistribution")
  public List<ReportChart> resFileTypeDistribution(ReportQueryDTO reportQueryDTO) {
    return resFileReportQueryMapper.findResFileTypeDistribution(reportQueryDTO);
  }

  /**
   * 文件传输应用分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/22 16:16
   */
  @ReportData("resFileAppTransferDistribution")
  public List<ResFileTransferAppVO> resFileAppTransferDistribution(ReportQueryDTO reportQueryDTO) {
    ResFileVO resFile = this.getResFile(reportQueryDTO.getFileResId());
    if (StrUtil.isBlank(resFile.getFileResId())) {
      return resFileReportQueryMapper.findResFileAppTransferDistribution(reportQueryDTO);
    }
    return resFileReportQueryMapper.findSingleResFileAppTransferDistribution(resFile);
  }

  /**
   * 文件暴露下载数据量走势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/22 16:16
   */
  @ReportData("resFileExposedDownloadNumTrend")
  public List<TrendVO> resFileExposedDownloadNumTrend(ReportQueryDTO reportQueryDTO) {
    return this.transferTrend(reportQueryDTO, ApiTypeEnum.DOWNLOAD);
  }

  /**
   * 文件暴露上传数据量走势
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/22 16:16
   */
  @ReportData("resFileExposedUploadNumTrend")
  public List<TrendVO> resFileExposedUploadNumTrend(ReportQueryDTO reportQueryDTO) {
    return this.transferTrend(reportQueryDTO, ApiTypeEnum.UPLOAD);
  }

  /**
   * 文件传输趋势
   *
   * @param reportQueryDTO 查询条件对象
   * @param apiTypeEnum    操作类型枚举
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/22 16:16
   */
  public List<TrendVO> transferTrend(ReportQueryDTO reportQueryDTO, ApiTypeEnum apiTypeEnum) {
    ResFileVO resFile = this.getResFile(reportQueryDTO.getFileResId());
    String timeInterval = TrendUtil.getDayInterval(reportQueryDTO.getTimeDifferenceSecond());
    String intervalXUnit = TrendUtil.generateIntervalXUnit(timeInterval);
    List<TrendVO> trendVOList = this.resFileReportQueryMapper.findResFileTransferTrend(
        reportQueryDTO.getStartTimeMicros(), reportQueryDTO.getEndTimeMicros(), apiTypeEnum.getValue(),
        intervalXUnit, resFile,reportQueryDTO.getAuthAppIdQueryConditionList());
    return TrendUtil.buildTrend(reportQueryDTO.getStartTimeSecond(), reportQueryDTO.getEndTimeSecond(), timeInterval,
        trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue);
  }

  /**
   * 获取文件信息
   *
   * @param fileId 文件ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResFileVO
   *
   * @author zhen.li
   * @date 2023/3/22 16:17
   */
  private ResFileVO getResFile(String fileId) {
    if (StrUtil.isBlank(fileId)) {
      return new ResFileVO();
    }
    ResFileVO resFile = resFileReportQueryMapper.findResFile(fileId);
    if (ObjectUtil.isNull(resFile)) {
      return new ResFileVO();
    }
    return resFile;
  }

  /**
   * 文件暴露数据标签分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/22 16:17
   */
  @ReportData("resFileExposedDataTagDistribution")
  public List<DataTagNameVO> resFileExposedDataTagDistribution(ReportQueryDTO reportQueryDTO) {
    return this.resFileReportQueryMapper.findResFileExposedDataTagDistribution(reportQueryDTO.getAuthAppIdList(),
        null);
  }

  /**
   * 单个文件数据标签分布
   *
   * @param reportQueryDTO 查询条件对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/22 16:49
   */
  @ReportData("singleResFileDataTagDistribution")
  public List<DataTagNameVO> singleResFileDataTagDistribution(ReportQueryDTO reportQueryDTO) {
    ResFileVO resFile = this.getResFile(reportQueryDTO.getFileResId());
    List<String> dataTagHitDetails = this.resFileReportQueryMapper.findSingleResFileDataTagDistribution(
        resFile);
    return this.resApiSingleReportQueryService.getDataTagDistribution(dataTagHitDetails);
  }

}
