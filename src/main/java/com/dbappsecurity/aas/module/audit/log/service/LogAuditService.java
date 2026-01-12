package com.dbappsecurity.aas.module.audit.log.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.audit.log.entity.AppVisitNumQuery;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLog;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditDistributionQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditExportVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditSankeyVo;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogSummaryVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogTrendQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogTrendVO;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditMapper;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.report.query.utils.TrendUtil;
import com.dbappsecurity.aas.module.resources.entity.ResApiStatisticsAggBO;
import com.dbappsecurity.aas.module.resources.entity.ResAppStatisticsAggBO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlStatisticsAggBO;
import com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart;
import com.dbappsecurity.aas.module.sensitive.shield.service.SensitiveShieldService;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 服务类
 *
 * @author stream.shen
 * @createTime 2022/04/28 09:39:00
 */
@Slf4j
@Service
public class LogAuditService extends ServiceImpl<LogAuditMapper, AuditLog> {

  private final LogAlarmService logAlarmService;

  private final SensitiveShieldService sensitiveShieldService;

  private final AppConfig appConfig;

  public LogAuditService(LogAlarmService logAlarmService, SensitiveShieldService sensitiveShieldService,
      AppConfig appConfig) {
    this.logAlarmService = logAlarmService;
    this.sensitiveShieldService = sensitiveShieldService;
    this.appConfig = appConfig;
  }

  /**
   * 审计日志查询
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.audit.log.entity.LogAuditVO>
   *
   * @author stream.shen
   * @date 2022/4/28 11:51Vis
   */
  public Pages<LogAuditVO> getAuditLogs(LogAuditQuery query) {
    // 针对分布式查询做特殊处理
    if (query.getAppIdQueryConditionList() != null && query.getAppIdQueryConditionList().size() == 1
        && CollectionUtil.isEmpty(query.getAppIdQueryConditionList().get(0).getAppIds())) {
      return Pages.fromMpPage(new Page<>(query.getPages().getCurrentPage(), query.getPages().getPageSize(), 0));
    }
    if (query.getApiPathQueryConditionList() != null && query.getApiPathQueryConditionList().size() == 1
        && StrUtil.isBlank(query.getApiPathQueryConditionList().get(0).getApiPathSegments())) {
      return Pages.fromMpPage(new Page<>(query.getPages().getCurrentPage(), query.getPages().getPageSize(), 0));
    }
    Page<LogAuditVO> logAuditPage = this.getBaseMapper()
        .findLogAuditPage(query.getPages().toMpPage(AuditLog.class), query);
    //脱敏处理
    sensitiveShieldService.doMaskAuditLog(logAuditPage.getRecords());
    return Pages.fromMpPage(logAuditPage);
  }

  /**
   * 导出审计日志
   *
   * @return com.alibaba.fastjson.JSONObject
   * @throws
   * @author stream.shen
   * @date 2024/10/18 14:07
   */
  public JSONObject exportAuditLogs(LogAuditQuery logAuditQuery){
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateAuditLogName();
      exportResultPath =
          appConfig.getExcelExportDir() + "审计日志清单" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS") + ".xlsx";
      //输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出审计日志的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出审计日志的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      //查询数据库数据
      logAuditQuery.getPages().setCurrentPage(-1L).setPageSize(-1L);
      Page<LogAuditExportVO> logAuditVOPages = this.getBaseMapper().exportAuditLogPages(logAuditQuery.getPages().toMpPage(), logAuditQuery);
      EasyExcel.write(exportResultPath).withTemplate(exportTemplatePath).sheet(0, "审计日志清单")
          .doFill(logAuditVOPages.getRecords());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出审计日志Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

  public Pages<LogAuditSankeyVo> getAuditSankey(LogAuditQuery logAuditQuery) {
    Page<LogAuditSankeyVo> page = this.getBaseMapper().getAuditSankey(logAuditQuery.getPages().toMpPage(), logAuditQuery);
    return new Pages<LogAuditSankeyVo>().setData(page.getRecords()).setCurrentPage(1L)
        .setPageSize((long) CollectionUtil.size(page.getRecords())).setTotalCount((long) CollectionUtil.size(page.getRecords()));
  }

  /**
   * 访问数量趋势图
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.report.query.entity.TrendVO>>
   *
   * @author stream.shen
   * @date 2022/11/22 20:04
   */
  public ArrayList<TrendVO> visitNumTrend(AppVisitNumQuery appVisitNumQuery) {
    long timeStartSecond = Long.parseLong(appVisitNumQuery.getStartTime()) / 1000000L;
    long timeEndSecond = Long.parseLong(appVisitNumQuery.getEndTime()) / 1000000L;
    long timeDifferenceSecond = timeEndSecond - timeStartSecond;
    String interval = TrendUtil.getTimeInterval(timeDifferenceSecond);
    List<TrendVO> trendVOList = this.getBaseMapper()
        .visitNumTrend(TrendUtil.generateIntervalXUnit(interval), appVisitNumQuery);
    return CollectionUtil.newArrayList(TrendUtil.buildTrend(timeStartSecond, timeEndSecond,
        interval, trendVOList, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue));
  }

  /**
   * 访问日志总量
   *
   * @return com.dbappsecurity.aas.module.audit.log.entity.LogSummaryVO
   * @author stream.shen
   * @date 2023/9/20 9:46
  */
  public LogSummaryVO summaryData() {
    LogSummaryVO summaryVO = new LogSummaryVO();

    Calendar calendar = Calendar.getInstance();
    calendar.set(Calendar.HOUR,0);
    calendar.set(Calendar.MINUTE,0);
    calendar.set(Calendar.SECOND,0);
    Long todayStartTime = calendar.getTimeInMillis()*1000;

    //审计日志总量
    summaryVO.setAuditLogNum(this.count());
    //审计日志本日新增
    Wrapper<AuditLog> auditLogWrapper = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .ge(AuditLog::getEventTime,todayStartTime)
            .getWrapper();
    summaryVO.setAuditLogTodayNum(this.count(auditLogWrapper));
    //告警日志总量
    summaryVO.setAlarmLogNum(this.logAlarmService.count());
    //告警日志本日新增
    Wrapper<AlarmLog> alarmLogWrapper = new LambdaQueryChainWrapper<>(this.logAlarmService.getBaseMapper())
        .ge(AlarmLog::getEventTime,todayStartTime)
            .getWrapper();
    summaryVO.setAlarmLogTodayNum(this.logAlarmService.count(alarmLogWrapper));

    return summaryVO;
  }

  /**
   * 访问日志趋势图
   *
   * @param logTrendQuery	日志趋势查询查询实体类
   * @return com.dbappsecurity.aas.module.audit.log.entity.LogTrendVO
   * @author stream.shen
   * @date 2023/9/20 9:57
  */
  public LogTrendVO logsTrends(LogTrendQuery logTrendQuery){
    LogTrendVO logTrendVO = new LogTrendVO();
    long timeStartSecond = Long.parseLong(logTrendQuery.getStartTime()) / 1000000L;
    long timeEndSecond = Long.parseLong(logTrendQuery.getEndTime()) / 1000000L;
    String sqlInterval =  TrendUtil.generateIntervalXUnit(logTrendQuery.getInterval());
    List<TrendVO> auditLogTrends = this.getBaseMapper().auditLogTrends(sqlInterval,Long.parseLong(logTrendQuery.getStartTime()),Long.parseLong(logTrendQuery.getEndTime()));
    List<TrendVO> alarmLogTrends = this.logAlarmService.getBaseMapper().alarmLogTrends(sqlInterval,Long.parseLong(logTrendQuery.getStartTime()),Long.parseLong(logTrendQuery.getEndTime()));
    logTrendVO.setAuditLogTrends(TrendUtil.buildTrend(timeStartSecond, timeEndSecond,
        logTrendQuery.getInterval(), auditLogTrends, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue));
    logTrendVO.setAlarmLogTrends(TrendUtil.buildTrend(timeStartSecond, timeEndSecond,
        logTrendQuery.getInterval(), alarmLogTrends, TrendVO::new, TrendVO::getTrendTime, TrendVO::getTrendValue));
    return logTrendVO;
  }

  /**
   * 流式查询API资源聚合数据
   *
   * @param startCursor	查询开始时间游标，包含该时间点
   * @param endCursor	查询结束时间游标，不包含该时间点
   * @param consumer	流式处理结果集消费者
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/7 19:27
  */
  public void execResApiStatisticsStreamingAggByCursorRange(String startCursor, String endCursor,
      Consumer<ResApiStatisticsAggBO> consumer){
    this.getBaseMapper().execResApiStatisticsStreamingAggByCursorRange(startCursor,endCursor,
        resultContext -> consumer.accept(resultContext.getResultObject()));
  }

  /**
   * 流式查询URL资源聚合数据
   *
   * @param startCursor	查询开始时间游标，包含该时间点
   * @param endCursor	查询结束时间游标，不包含该时间点
   * @param consumer	流式处理结果集消费者
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/12 15:50
  */
  public void execResUrlStatisticsStreamingAggByCursorRange(String startCursor, String endCursor,
      Consumer<ResUrlStatisticsAggBO> consumer){
    this.getBaseMapper().execResUrlStatisticsStreamingAggByCursorRange(startCursor,endCursor,
        resultContext -> consumer.accept(resultContext.getResultObject()));
  }

  /**
   * 流式查询APP资源聚合数据
   *
   * @param startCursor	查询开始时间游标，包含该时间点
   * @param endCursor	查询结束时间游标，不包含该时间点
   * @param consumer	流式处理结果集消费者
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/11 20:58
  */
  public void execResAppStatisticsStreamingAggByCursorRange(String startCursor, String endCursor,
      Consumer<ResAppStatisticsAggBO> consumer) {
    this.getBaseMapper().execResAppStatisticsStreamingAggByCursorRange(startCursor,endCursor,
        resultContext -> consumer.accept(resultContext.getResultObject()));
  }

  /**
   * 查询审计日志应用层协议分布
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   * @throws
   * @author stream.shen
   * @date 2025/7/23 16:31
  */
  public ArrayList<ResAppChart> resAppProtoAppDistribution(LogAuditDistributionQuery logAuditQuery){
    return   this.getBaseMapper().resAppProtoAppDistribution(logAuditQuery);
  }

}
