package com.dbappsecurity.aas.module.hengnao.controller;

import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCostTimeVO;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCountVO;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallFailureRateTrendVO;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallLogQuery;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallLogVO;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoApiCallLogService;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 恒脑API调用记录控制层
 *
 * @author zhen.li
 * @ClassName HengnaoApiCallLogController.java
 * @createTime 2024/8/6 19:11:00
 */
@RequestMapping("/api/hengnaoApiCallLog")
@RestController
public class HengnaoApiCallLogController {

  private final HengnaoApiCallLogService hengnaoApiCallLogService;

  public HengnaoApiCallLogController(HengnaoApiCallLogService hengnaoApiCallLogService) {
    this.hengnaoApiCallLogService = hengnaoApiCallLogService;
  }

  /**
   * 获取恒脑API调用记录列表
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages < HengnaoApiCallLogVO>>
   *
   * @author zhen.li
   * @date 2024/8/8 20:09
   */
  @ApiLog("获取恒脑API调用记录列表")
  @PostMapping("/query")
  public ApiResponse<Pages<HengnaoApiCallLogVO>> getHengnaoApiCallLogList(
      @RequestBody @Validated HengnaoApiCallLogQuery query) {
    return ApiResponse.success(this.hengnaoApiCallLogService.getHengnaoApiCallLogList(query));
  }

  /**
   * 获取恒脑API调用次数统计
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < HengnaoApiCallCountVO>>
   *
   * @author zhen.li
   * @date 2024/8/8 20:09
   */
  @ApiLog("获取恒脑API调用次数统计")
  @PostMapping("/statistics/callCount")
  public ApiResponse<ArrayList<HengnaoApiCallCountVO>> getHengnaoApiCallLogCount(
      @RequestBody HengnaoApiCallLogQuery query) {
    return ApiResponse.success(this.hengnaoApiCallLogService.getHengnaoApiCallCount(query));
  }

  /**
   * 获取恒脑API调用耗时统计
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < HengnaoApiCallCostTimeVO>>
   *
   * @author zhen.li
   * @date 2024/8/8 20:11
   */
  @ApiLog("获取恒脑API调用耗时统计")
  @PostMapping("/statistics/costTime")
  public ApiResponse<ArrayList<HengnaoApiCallCostTimeVO>> getHengnaoApiCallCostTime(
      @RequestBody HengnaoApiCallLogQuery query) {
    return ApiResponse.success(this.hengnaoApiCallLogService.getHengnaoApiCallCostTime(query));
  }

  /**
   * 获取恒脑API调用失败信息
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < HengnaoApiCallCountVO>>
   *
   * @author zhen.li
   * @date 2024/8/8 20:09
   */
  @ApiLog("获取恒脑API调用失败信息")
  @PostMapping("/statistics/failureInfo")
  public ApiResponse<ArrayList<HengnaoApiCallCountVO>> getHengnaoApiCallFailureInfo(
      @RequestBody HengnaoApiCallLogQuery query) {
    return ApiResponse.success(this.hengnaoApiCallLogService.getHengnaoApiCallFailureInfo(query));
  }

  /**
   * 获取恒脑API调用失败率趋势
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < HengnaoApiCallFailureRateTrendVO>>
   *
   * @author zhen.li
   * @date 2024/8/9 15:25
   */
  @ApiLog("获取恒脑API调用失败率趋势")
  @PostMapping("/statistics/failureRate/trend")
  public ApiResponse<ArrayList<HengnaoApiCallFailureRateTrendVO>> getHengnaoApiCallFailureRateTrend(
      @RequestBody HengnaoApiCallLogQuery query) {
    return ApiResponse.success(this.hengnaoApiCallLogService.getHengnaoApiCallFailureRateTrend(query));
  }

  /**
   * 获取恒脑API调用耗时趋势
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <
      * com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCostTimeVO>>
   *
   * @author zhen.li
   * @date 2024/8/9 15:41
   */
  @ApiLog("获取恒脑API调用耗时趋势")
  @PostMapping("/statistics/costTime/trend")
  public ApiResponse<ArrayList<HengnaoApiCallCostTimeVO>> getHengnaoApiCallCostTimeTrend(
      @RequestBody HengnaoApiCallLogQuery query) {
    return ApiResponse.success(this.hengnaoApiCallLogService.getHengnaoApiCallCostTimeTrend(query));
  }

  /**
   * 下载恒脑API调用请求和响应报文
   *
   * @param hengnaoApiCallLogId 恒脑API调用记录ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   *
   * @author zhen.li
   * @date 2024/8/13 19:19
   */
  @ApiLog("下载恒脑API调用请求和响应报文")
  @GetMapping("/download/requestAndResponse/{hengnaoApiCallLogId}")
  public ApiResponse<JSONObject> downloadHengnaoApiCallRequestAndResponse(@PathVariable String hengnaoApiCallLogId) {
    return ApiResponse.success(this.hengnaoApiCallLogService.downloadHengnaoApiCallReqAndRspJson(hengnaoApiCallLogId));
  }

}
