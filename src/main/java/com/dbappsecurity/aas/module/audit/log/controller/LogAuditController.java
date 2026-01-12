package com.dbappsecurity.aas.module.audit.log.controller;

import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.audit.log.entity.AppVisitNumQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditAggConfig;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditApiSampleVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditDistributionQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditSankeyVo;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogSummaryVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogTrendQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogTrendVO;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditAggService;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditApiSampleService;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditService;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 审计日志前端控制器
 *
 * @author stream.shen
 * @createTime 2022/04/28 09:39:00
 */
@RestController
@RequestMapping("/api/auditLog")
public class LogAuditController {

  /**
   * 服务
   */
  private final LogAuditService logAuditService;
  private final LogAuditAggService logAuditAggService;
  private final LogAuditApiSampleService logAuditApiSampleService;

  public LogAuditController(LogAuditService logAuditService, LogAuditAggService logAuditAggService,
      LogAuditApiSampleService logAuditApiSampleService) {
    this.logAuditService = logAuditService;
    this.logAuditAggService = logAuditAggService;
    this.logAuditApiSampleService = logAuditApiSampleService;
  }

  /**
   * 审计日志分页查询
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < * * com.dbappsecurity.aas.module.audit.log.entity.LogAuditVO>>
   *
   * @author stream.shen
   * @date 2022/4/28 11:51
   */
  @ApiLog("审计日志查询")
  @PostMapping("/query")
  public ApiResponse<Pages<LogAuditVO>> getAuditLogs(@RequestBody @Validated LogAuditQuery logAuditQuery) {
    return ApiResponse.success(logAuditService.getAuditLogs(logAuditQuery));
  }

  /**
   * API审计日志样例查询
   *
   * @param apiId API资源ID
   *
   * @author stream.shen
   * @date 2022/4/28 11:51
   */
  @ApiLog("API审计日志样例查询")
  @GetMapping("/queryApiSample/{apiId}")
  public ApiResponse<LogAuditApiSampleVO> getAuditLogApiSample(@PathVariable String apiId) {
    return ApiResponse.success(logAuditApiSampleService.getAuditLogApiSample(apiId));
  }

  /**
   * 导出审计日志
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   * @throws
   * @author stream.shen
   * @date 2024/10/18 14:07
   */
  @ApiLog("导出审计日志文件")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportAuditLogs(@RequestBody LogAuditQuery logAuditQuery){
    return ApiResponse.success(logAuditService.exportAuditLogs(logAuditQuery));
  }

  /**
   * 审计日志桑基图查询
   *
   * @param logAuditQuery 查询参数传输对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < * * com.dbappsecurity.aas.module.audit.log.entity.SankeyVo>>
   *
   * @author stream.shen
   * @date 2022/9/24 15:06
   */
  @ApiLog("审计日志桑基图查询")
  @PostMapping("/sankey")
  public ApiResponse<Pages<LogAuditSankeyVo>> getAuditSankey(@RequestBody LogAuditQuery logAuditQuery) {
    return ApiResponse.success(logAuditService.getAuditSankey(logAuditQuery));
  }

  /**
   * 访问数量趋势图
   *
   * @param appVisitNumQuery
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.report.query.entity.TrendVO>>
   * @throws
   * @author stream.shen
   * @date 2022/11/22 17:06
   */
  @ApiLog("访问数量趋势图")
  @PostMapping("/visitNumTrend")
  public ApiResponse<ArrayList<TrendVO>> visitNumTrend(@RequestBody AppVisitNumQuery appVisitNumQuery){
    return ApiResponse.success(logAuditService.visitNumTrend(appVisitNumQuery));
  }

  /**
   * 访问日志总量
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.audit.log.entity.LogSummaryVO>
   * @author stream.shen
   * @date 2023/9/20 9:45
  */
  @ApiLog("访问日志总量")
  @GetMapping("/summaryData")
  public ApiResponse<LogSummaryVO> summaryData(){
    return ApiResponse.success(logAuditService.summaryData());
  }

  /**
   * 访问日志趋势图
   *
   * @param logTrendQuery	日志趋势查询查询实体类
   * @return com.dbappsecurity.aas.common.ApiResponse<LogTrendVO>
   * @throws
   * @author stream.shen
   * @date 2023/9/20 9:56
  */
  @ApiLog("访问日志趋势图")
  @PostMapping("/logsTrend")
  public ApiResponse<LogTrendVO> logsTrends(@Validated @RequestBody LogTrendQuery logTrendQuery){
    return ApiResponse.success(logAuditService.logsTrends(logTrendQuery));
  }

  @ApiLog("升级前初始化API审计日志聚合聚合")
  @PostMapping("/initAuditAggLog")
  public ApiResponse initAuditAggLog() {
    logAuditAggService.initAuditAggLog();
    return ApiResponse.success("初始化成功");
  }

  @ApiLog("获取审计日志聚合数据配置")
  @GetMapping("/auditAggLogConfig")
  public ApiResponse<LogAuditAggConfig> getAuditAggLogConfig() {
    return ApiResponse.success(logAuditAggService.getLogAuditAggConfig());
  }

  /**
   * 查询审计日志应用层协议分布
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>>
   * @throws
   * @author stream.shen
   * @date 2025/7/23 16:32
  */
  @ApiLog("应用协议分布")
  @PostMapping("/protoAppDistribution")
  public ApiResponse<ArrayList<ResAppChart>> resAppProtoAppDistribution(@RequestBody @Validated LogAuditDistributionQuery logAuditQuery){
    return ApiResponse.success(logAuditService.resAppProtoAppDistribution(logAuditQuery));
  }

}

