package com.dbappsecurity.aas.module.audit.log.controller;

import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLogProcessBO;
import com.dbappsecurity.aas.module.audit.log.entity.LogAlarmQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAlarmVO;
import com.dbappsecurity.aas.module.audit.log.service.LogAlarmService;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 告警日志前端控制器
 *
 * @author stream.shen
 * @ClassName LogAlarmController.java
 * @createTime 2022/4/29 15:39:00
 */
@RestController
@RequestMapping("/api/alarmLog/")
public class LogAlarmController {

  private final LogAlarmService logAlarmService;

  public LogAlarmController(LogAlarmService logAlarmService) {
    this.logAlarmService = logAlarmService;
  }

  /**
   * 告警日志查询
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < * * * com.dbappsecurity.aas.module.audit.log.entity.LogAlarmVO>>
   *
   * @author stream.shen
   * @date 2022/5/5 14:25
   */
  @ApiLog("告警日志查询")
  @PostMapping("/query")
  public ApiResponse<Pages<LogAlarmVO>> getAlarmLogs(@RequestBody @Validated LogAlarmQuery logAlarmQuery) {
    return ApiResponse.success(logAlarmService.getAlarmLogs(logAlarmQuery));
  }

  /**
   * 导出告警日志
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   * @throws
   * @author stream.shen
   * @date 2024/10/18 14:07
  */
  @ApiLog("导出告警日志文件")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportAlarmLogs(@RequestBody LogAlarmQuery logAlarmQuery){
    return ApiResponse.success(logAlarmService.exportAlarmLogs(logAlarmQuery));
  }

  /**
   * 告警名称选择下拉查询
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2024/10/21 13:15
  */
  @ApiLog("告警名称选择下拉")
  @PostMapping("/alarmName/select")
  public ApiResponse<ArrayList<String>> alarmNameSelect(@RequestBody LogAlarmQuery logAlarmQuery){
    return ApiResponse.success(logAlarmService.alarmNameSelect(logAlarmQuery));
  }

  /**
   * 告警日志处理
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.audit.log.entity.AlarmLogProcessBO>
   *
   * @author stream.shen
   * @date 2022/5/5 15:49
   */
  @ApiLog("告警日志处理")
  @PostMapping("/process")
  public ApiResponse<AlarmLogProcessBO> alarmLogProcess(@RequestBody @Validated AlarmLogProcessBO alarmLogProcessBo) {
    return ApiResponse.success(logAlarmService.alarmLogProcess(alarmLogProcessBo));
  }

}