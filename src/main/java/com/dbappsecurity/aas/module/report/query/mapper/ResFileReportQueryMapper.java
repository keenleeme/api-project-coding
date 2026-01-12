package com.dbappsecurity.aas.module.report.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ResFileTransferAppVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.resources.entity.ResFileVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 文件资产综合分析报表mapper
 *
 * @author zhen.li
 * @ClassName ResFileReportQueryMapper.java
 * @createTime 2023/3/22 15:45:00
 */
@Mapper
public interface ResFileReportQueryMapper {

  /**
   * 文件数量
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/22 15:49
   */
  Long findResFileNum(@Param("query")ReportQueryDTO reportQueryDTO);

  /**
   * 文件类型分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2023/3/22 16:19
   */
  List<ReportChart> findResFileTypeDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 文件传输应用分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ResFileTransferAppVO>
   *
   * @author zhen.li
   * @date 2023/3/22 16:19
   */
  @DS("clickhouse")
  List<ResFileTransferAppVO> findResFileAppTransferDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 单个文件传输应用分布
   *
   * @param resFileVO 查询参数
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ResFileTransferAppVO>
   *
   * @author zhen.li
   * @date 2023/4/12 17:00
   */
  @DS("clickhouse")
  List<ResFileTransferAppVO> findSingleResFileAppTransferDistribution(@Param("file") ResFileVO resFileVO);

  /**
   * 文件暴露数量传输走势
   *
   * @param startTime     开始时间
   * @param endTime       结束时间
   * @param apiType       操作类型
   * @param intervalXUnit 用于实现趋势图时间间隔的sql片段
   * @param resFileVO     文件信息*
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   *
   * @author zhen.li
   * @date 2023/3/22 16:19
   */
  @DS("clickhouse")
  List<TrendVO> findResFileTransferTrend(@Param("startTime") Long startTime, @Param("endTime") Long endTime,
      @Param("apiType") String apiType, @Param("intervalXUnit") String intervalXUnit,
      @Param("file") ResFileVO resFileVO,@Param("appIdQueryConditionList") List<AppIdQueryCondition> appIdQueryConditionList);

  /**
   * 获取文件信息
   *
   * @param fileId 文件ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResFileVO
   *
   * @author zhen.li
   * @date 2023/3/22 16:21
   */
  ResFileVO findResFile(@Param("fileId") String fileId);

  /**
   * 文件暴露数据标签分布
   *
   * @param dataTagName 数据标签名称
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.DataTagNameVO>
   *
   * @author zhen.li
   * @date 2023/3/22 16:21
   */
  List<DataTagNameVO> findResFileExposedDataTagDistribution(@Param("authAppIdList") List<String> authAppIdList, @Param("dataTagName") String dataTagName);

  /**
   * 单个文件数据标签分布
   *
   * @param resFileVO 文件信息
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/3/22 16:49
   */
  @DS("clickhouse")
  List<String> findSingleResFileDataTagDistribution(@Param("file") ResFileVO resFileVO);

}
