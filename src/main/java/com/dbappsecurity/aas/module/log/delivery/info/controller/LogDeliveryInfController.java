package com.dbappsecurity.aas.module.log.delivery.info.controller;


import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfDelDTO;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.Pages;

import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfQuery;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfVO;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfBO;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.log.delivery.info.service.LogDeliveryInfService;

import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.common.ApiResponse;


/**
 * 日志外送接口 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/05/26 20:13:00
 */
@RestController
@RequestMapping("/api/logDelivery/inf")
public class LogDeliveryInfController {

  /**
   * 日志外送接口 服务
   */
  private final LogDeliveryInfService logDeliveryInfService;

  public LogDeliveryInfController(LogDeliveryInfService logDeliveryInfService) {
    this.logDeliveryInfService = logDeliveryInfService;
  }

  /**
   * 新增日志外送接口
   *
   * @param logDeliveryInf 新增日志外送接口实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("新增日志外送接口")
  @PostMapping
  public ApiResponse<LogDeliveryInfBO> addLogDeliveryInf(
      @RequestBody @Validated(CreateGroup.class) LogDeliveryInfBO logDeliveryInf) {
    return ApiResponse.success(logDeliveryInfService.addLogDeliveryInf(logDeliveryInf));
  }

  /**
   * 修改日志外送接口
   *
   * @param logDeliveryInf 修改日志外送接口实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("修改日志外送接口")
  @PutMapping
  public ApiResponse<LogDeliveryInfBO> updateLogDeliveryInf(
      @RequestBody @Validated(UpdateGroup.class) LogDeliveryInfBO logDeliveryInf) {
    return ApiResponse.success(logDeliveryInfService.updateLogDeliveryInf(logDeliveryInf));
  }

  /**
   * 查询日志外送接口列表
   *
   * @param logDeliveryInf 日志外送接口查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages <
      * com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfVO>>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("查询日志外送接口列表")
  @PostMapping("/query")
  public ApiResponse<Pages<LogDeliveryInfVO>> getLogDeliveryInfPages(
      @RequestBody @Validated LogDeliveryInfQuery logDeliveryInf) {
    return ApiResponse.success(logDeliveryInfService.getLogDeliveryInfPages(logDeliveryInf));
  }

  /**
   * 获取单个日志外送接口
   *
   * @param logDeliveryInfId 日志外送接口ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("获取单个日志外送接口")
  @GetMapping("/{logDeliveryInfId}")
  public ApiResponse<LogDeliveryInfVO> getLogDeliveryInf(@PathVariable Long logDeliveryInfId) {
    return ApiResponse.success(logDeliveryInfService.getLogDeliveryInf(logDeliveryInfId));
  }

  /**
   * 删除日志外送接口
   *
   * @param dto 日志外送接口传输参数
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <
      * com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfVO>>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("删除日志外送接口")
  @DeleteMapping
  public ApiResponse<ArrayList<LogDeliveryInfVO>> delete(@RequestBody LogDeliveryInfDelDTO dto) {
    return ApiResponse.success(logDeliveryInfService.delete(dto.getLogDeliveryInfId()));
  }

}

