package com.dbappsecurity.aas.module.audit.log.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.audit.log.entity.LogFileQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogFileVO;
import com.dbappsecurity.aas.module.audit.log.service.LogFileService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 文件日志前端控制器
 *
 * @author stream.shen
 * @createTime 2022/07/08 11:06:00
 */
@RestController
@RequestMapping("/api/fileLog")
public class LogFileController {

  /**
   * 服务
   */
  private final LogFileService logFileService;

  public LogFileController(LogFileService logFileService) {
    this.logFileService = logFileService;
  }

  /**
   * 文件日志查询列表
   *
   * @param logFile 查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.audit.log.entity.LogFileVO>>
   *
   * @author stream.shen
   * @date 2022/07/08 11:06:00
   */
  @ApiLog("文件日志查询列表")
  @PostMapping("/query")
  public ApiResponse<Pages<LogFileVO>> getLogFilePages(@RequestBody @Validated LogFileQuery logFile) {
    return ApiResponse.success(logFileService.getLogFilePages(logFile));
  }

}

