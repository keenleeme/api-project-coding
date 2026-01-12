package com.dbappsecurity.aas.module.terminate.query.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.terminate.query.entity.TerminateQueryBO;
import com.dbappsecurity.aas.module.terminate.query.entity.TerminateQueryVO;
import com.dbappsecurity.aas.module.terminate.query.service.TerminateQueryService;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 查询性能提升 终止查询控制器
 *
 * @author zhen.li
 * @ClassName TerminateQueryController.java
 * @createTime 2023/8/9 14:11:00
 */
@RestController
@RequestMapping("/api/performance")
public class TerminateQueryController {

  private final TerminateQueryService terminateQueryService;

  public TerminateQueryController(TerminateQueryService terminateQueryService) {
    this.terminateQueryService = terminateQueryService;
  }

  /**
   * 终止查询操作接口
   *
   * @param terminateQueryBO 终止查询业务类
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < TerminateQueryVO>>
   *
   * @author zhen.li
   * @date 2023/8/10 9:31
   */
  @ApiLog("终止查询操作接口")
  @PostMapping("/terminateQuery")
  public ApiResponse<ArrayList<TerminateQueryVO>> terminateQuery(
      @RequestBody @Validated TerminateQueryBO terminateQueryBO) {
    return ApiResponse.success(terminateQueryService.terminateQuery(terminateQueryBO));
  }

}
