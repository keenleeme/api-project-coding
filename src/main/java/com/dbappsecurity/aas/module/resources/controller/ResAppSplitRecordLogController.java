package com.dbappsecurity.aas.module.resources.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRecordLogQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRecordLogVO;
import com.dbappsecurity.aas.module.resources.service.ResAppSplitRecordLogService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 应用拆分记录 前端控制器
 *
 * @author yunke.cao
 * @ClassName ResAppSplitRecordLogController.java
 * @createTime 2025/07/04 14:07:00
 */
@RestController
@RequestMapping("/api/resAppSplitRecordLog")
public class ResAppSplitRecordLogController {

  /**
   * 应用拆分记录 服务
   */
  private final ResAppSplitRecordLogService resAppSplitRecordLogService;

  public ResAppSplitRecordLogController(ResAppSplitRecordLogService resAppSplitRecordLogService) {
    this.resAppSplitRecordLogService = resAppSplitRecordLogService;
  }

  /**
   * 获取应用拆分记录列表
   *
   * @param query 应用拆分记录查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages < ResAppSplitRecordLogVO>>
   * @author yunke.cao
   * @date 2025/7/4 14:37
   */
  @ApiLog("获取应用拆分记录列表")
  @PostMapping("/query")
  public ApiResponse<Pages<ResAppSplitRecordLogVO>> getResAppSplitRecordLogList(@RequestBody @Validated ResAppSplitRecordLogQuery query) {
    return ApiResponse.success(resAppSplitRecordLogService.getResAppSplitRecordLogList(query));
  }

}

