package com.dbappsecurity.aas.module.risk.fragility.controller;


import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.risk.fragility.entity.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.dbappsecurity.aas.module.risk.fragility.service.RiskFragilityService;

import java.util.ArrayList;

/**
 * 脆弱性风险 前端控制器
 *
 * @author zhen.li
 * @createTime 2022/12/08 14:07:00
 */
@RestController
@RequestMapping("/api/fragilityRisk")
public class RiskFragilityController {

  /**
   * 脆弱性风险 服务
   */
  private final RiskFragilityService riskFragilityService;

  public RiskFragilityController(RiskFragilityService riskFragilityService) {
    this.riskFragilityService = riskFragilityService;
  }

  /**
   * 获取脆弱性风险列表
   *
   * @param query 脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages < RiskFragilityVO>>
   * @author zhen.li
   * @date 2022/12/13 14:40
   */
  @ApiLog("获取脆弱性风险列表")
  @PostMapping("/query")
  public ApiResponse<Pages<RiskFragilityVO>> getRiskFragilityList(@RequestBody @Validated RiskFragilityQuery query) {
    Pages<RiskFragilityVO> riskFragilityList = riskFragilityService.getRiskFragilityList(query);
    return ApiResponse.success(riskFragilityList);
  }

  /**
   * 导出脆弱性风险列表
   *
   * @param query 脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   * @author zhen.li
   * @date 2023/1/3 20:03
  */
  @ApiLog("导出脆弱性风险列表")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportRiskFragility(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.exportRiskFragilityList(query));
  }

  /**
   * 获取脆弱性风险详情
   *
   * @param riskFragilityId 脆弱性风险ID
   * @return com.dbappsecurity.aas.common.ApiResponse<RiskFragilityDetailVO>
   * @author zhen.li
   * @date 2022/12/13 14:40
   */
  @ApiLog("获取脆弱性风险详情")
  @GetMapping("/{riskFragilityId}")
  public ApiResponse<RiskFragilityDetailVO> getRiskFragilityById(@PathVariable String riskFragilityId) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityById(riskFragilityId));
  }

  /**
   * 获取脆弱性风险的处理记录
   *
   * @param riskFragilityId	脆弱性风险ID
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleLogVO>
   * @author zhen.li
   * @date 2024/5/9 20:23
  */
  @ApiLog("获取脆弱性风险的处理记录")
  @GetMapping("/handleLog/{riskFragilityId}")
  public ApiResponse<ArrayList<RiskFragilityHandleLogVO>> getRiskFragilityHandleLog(@PathVariable String riskFragilityId) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityHandleLog(riskFragilityId));
  }

  /**
   * 获取脆弱性风险的告警信息
   *
   * @param riskFragilityId 脆弱性风险ID
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDetailVO>
   * @author zhen.li
   * @date 2024/5/10 9:55
  */
  @ApiLog("获取脆弱性风险的告警信息")
  @GetMapping("/alarmLog/{riskFragilityId}")
  public ApiResponse<ArrayList<RiskFragilityAlarmLogVO>> getRiskFragilityAlarmLog(@PathVariable String riskFragilityId) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityAlarmLog(riskFragilityId));
  }

  /**
   * 获取通知方式下拉选择器
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<NotificationGroupSelectVO>>
   * @author zhen.li
   * @date 2022/12/29 15:46
  */
  @ApiLog("获取通知方式下拉选择器")
  @GetMapping("/notification/select")
  public ApiResponse<ArrayList<NotificationGroupSelectVO>> getRiskFragilityNotificationSelect() {
    return ApiResponse.success(riskFragilityService.getRiskFragilityNotificationSelect());
  }

  /**
   * 获取脆弱性风险策略严重等级聚合
   *
   * @param query 脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<RiskFragilityPolicyAggregationVO>>
   * @author zhen.li
   * @date 2023/1/4 10:38
  */
  @ApiLog("获取脆弱性风险策略严重等级聚合")
  @PostMapping("/aggregation/fragilityPolicyLevel")
  public ApiResponse<ArrayList<RiskFragilityPolicyAggregationVO>> getRiskFragilityPolicyLevelAggregation(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityPolicyLevelAggregation(query));
  }

  /**
   * 获取脆弱性风险策略聚合
   *
   * @param query 脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < RiskFragilityPolicyAggregationVO>>
   * @author zhen.li
   * @date 2022/12/13 15:30
   */
  @ApiLog("获取脆弱性风险策略聚合")
  @PostMapping("/aggregation/fragilityPolicy")
  public ApiResponse<ArrayList<RiskFragilityPolicyAggregationVO>> getRiskFragilityPolicyAggregation(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityPolicyAggregation(query));
  }

  /**
   * 获取脆弱性风险处理信息聚合
   *
   * @param query 脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < RiskFragilityHandleInfoAggregationVO>>
   * @author zhen.li
   * @date 2022/12/13 16:04
   */
  @ApiLog("获取脆弱性风险处理信息聚合")
  @PostMapping("/aggregation/handleInfo")
  public ApiResponse<ArrayList<RiskFragilityHandleInfoAggregationVO>> getRiskFragilityHandleInfoAggregation(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityHandleInfoAggregation(query));
  }

  /**
   *
   * 获取脆弱性风险请求数据标签下拉选择器
   *
   * @param query 脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDataTagNameSelectVO>>
   * @throws
   * @author stream.shen
   * @date 2023/5/26 15:51
  */
  @ApiLog("获取脆弱性风险请求数据标签下拉选择器")
  @PostMapping("/select/reqDataTagName")
  public ApiResponse<ArrayList<RiskFragilityDataTagNameSelectVO>> getRiskFragilityReqDataTagNameSelect(@RequestBody RiskFragilityQuery query){
    return ApiResponse.success(riskFragilityService.getRiskFragilityReqDataTagNameSelect(query));
  }

  /**
   *
   * 获取脆弱性风险返回数据标签下拉选择器
   *
   * @param query 脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDataTagNameSelectVO>>
   * @throws
   * @author stream.shen
   * @date 2023/5/26 15:52
  */
  @ApiLog("获取脆弱性风险返回数据标签下拉选择器")
  @PostMapping("/select/rspDataTagName")
  public ApiResponse<ArrayList<RiskFragilityDataTagNameSelectVO>> getRiskFragilityRspDataTagNameSelect(@RequestBody RiskFragilityQuery query){
    return ApiResponse.success(riskFragilityService.getRiskFragilityRspDataTagNameSelect(query));
  }

  /**
   * 获取脆弱性风险访问域下拉选择器
   *
   * @param query 脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiR啊esponse<ArrayList < RiskFragilityApiSrcDomainSelectVO>>
   * @author zhen.li
   * @date 2022/12/13 17:28
   */
  @ApiLog("获取脆弱性风险访问域下拉选择器")
  @PostMapping("/select/apiSrcDomain")
  public ApiResponse<ArrayList<RiskFragilityApiSrcDomainSelectVO>> getRiskFragilityApiSrcDomainSelect(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityApiSrcDomainSelect(query));
  }

  /**
   * 获取脆弱性风险部署域下拉选择器
   *
   * @param query	脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<RiskFragilityApiDestDomainSelectVO>>
   * @author zhen.li
   * @date 2023/7/17 16:36
  */
  @ApiLog("获取脆弱性风险部署域下拉选择器")
  @PostMapping("/select/apiDestDomain")
  public ApiResponse<ArrayList<RiskFragilityApiDestDomainSelectVO>> getRiskFragilityApiDestDomainSelect(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityApiDestDomainSelect(query));
  }

  /**
   * 获取脆弱性风险应用状态下拉选择器
   *
   * @param query	脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<RiskFragilityAppStatusSelectVO>>
   * @author zhen.li
   * @date 2023/12/25 15:47
  */
  @ApiLog("获取脆弱性风险应用状态下拉选择器")
  @PostMapping("/select/appStatus")
  public ApiResponse<ArrayList<RiskFragilityAppStatusSelectVO>> getRiskFragilityAppStatusSelect(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityAppStatusSelect(query));
  }

  /**
   * 获取脆弱性风险分布
   * @param query 脆弱性风险查询条件
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < RiskFragilityDistributionVO>>
   * @author zhen.li
   * @date 2022/12/13 19:28
   */
  @ApiLog("获取脆弱性风险分布")
  @PostMapping("/distribution")
  public ApiResponse<ArrayList<RiskFragilityDistributionVO>> getRiskFragilityDistribution(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityDistribution(query));
  }

  /**
   * 获取脆弱性风险等级分布
   * @param query 脆弱性风险查询条件
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < RiskFragilityLevelDistributionVO>>
   * @author zhen.li
   * @date 2022/12/13 19:59
   */
  @ApiLog("获取脆弱性风险等级分布")
  @PostMapping("/distribution/level")
  public ApiResponse<ArrayList<RiskFragilityLevelDistributionVO>> getRiskFragilityLevelDistribution(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityLevelDistribution(query));
  }

  /**
   * 获取脆弱性风险应用分布
   *
   * @param query 脆弱性风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < RiskFragilityAppDistributionVO>>
   * @author zhen.li
   * @date 2022/12/13 20:23
   */
  @ApiLog("获取脆弱性风险应用分布")
  @PostMapping("/distribution/app")
  public ApiResponse<ArrayList<RiskFragilityAppDistributionVO>> getRiskFragilityAppDistribution(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityAppDistribution(query));
  }

  /**
   * 批量处理脆弱性风险
   *
   * @param riskFragilityHandleBO 脆弱性风险处理业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<RiskFragilityVO>>
   * @author zhen.li
   * @date 2022/12/16 11:11
  */
  @ApiLog("批量处理脆弱性风险")
  @PutMapping("/handleStatus")
  public ApiResponse<ArrayList<RiskFragilityVO>> batchHandleRiskFragility(@RequestBody @Validated RiskFragilityHandleBO riskFragilityHandleBO) {
    return ApiResponse.success(riskFragilityService.batchHandleRiskFragility(riskFragilityHandleBO));
  }

  /**
   * 脆弱性风险不再告警
   *
   * @param riskFragilityHandleBO 脆弱性风险处理业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<RiskFragilityVO>
   * @author zhen.li
   * @date 2022/12/30 9:57
  */
  @ApiLog("脆弱性风险不再告警")
  @PostMapping("/noMoreAlarm")
  public ApiResponse<RiskFragilityVO> riskFragilityNoMareAlarm(@RequestBody RiskFragilityHandleBO riskFragilityHandleBO) {
    return ApiResponse.success(riskFragilityService.riskFragilityNoMoreAlarm(riskFragilityHandleBO));
  }

  /**
   * 根据脆弱性风险策略ID查询风险策略相关信息
   *
   * @param policyFragilityId	脆弱性风险策略ID
   * @param riskFragilityId 脆弱性风险ID
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<RiskFragilityPolicyInfoVO>>
   * @author zhen.li
   * @date 2023/8/3 10:07
  */
  @ApiLog("根据脆弱性风险策略ID查询风险策略相关信息")
  @GetMapping("/fragilityPolicyInfo")
  public ApiResponse<ArrayList<RiskFragilityPolicyInfoVO>> getRiskFragilityPolicyInfo(@RequestParam String policyFragilityId, @RequestParam String riskFragilityId) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityPolicyInfo(policyFragilityId, riskFragilityId));
  }

  /***
   * 根据风险策略分类
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityPolicyTypeAggregationVO>>
   * @throws
   * @author dylan.zhang1
   * @date 2025/9/28 13:35
  */
  @ApiLog("获取脆弱性风险策略类型聚合")
  @PostMapping("/aggregation/policyType")
  public ApiResponse<ArrayList<RiskFragilityPolicyTypeAggregationVO>> getRiskFragilityPolicyTypeAggregation(@RequestBody RiskFragilityQuery query) {
    return ApiResponse.success(riskFragilityService.getRiskFragilityPolicyTypeAggregation(query));
  }

  /**
   * 手动执行脆弱性风险AI解读
   *
   * @param bo 脆弱性风险AI解读业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityVO>
   *
   * @author zhen.li
   * @date 2025/12/15 11:24
  */
  @ApiLog("手动执行脆弱性风险AI解读")
  @PostMapping("/aiInterpretation")
  public ApiResponse<RiskFragilityVO> aiInterpretation(@RequestBody RiskFragilityAiInterpretationBO bo) {
    return ApiResponse.success(riskFragilityService.riskFragilityAiInterpretation(bo.getRiskFragilityId()));
  }

}

