package com.dbappsecurity.aas.module.risk.behavior.controller;


import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLogRiskBehaviorApiInfo;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIp;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccessAppInfoSelectVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountSelectVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAnalyzeIpAccountDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAnalyzeQuery;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAnalyzeUserPortraitTrendVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorApiDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAppDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorBO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDataTagNameSelectVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDetailVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleLogVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleStatusDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHeatMapVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorLevelDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyDistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyInfoVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorQuery;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorUADistributionVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.SecondaryPackagingRelation;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorService;
import java.util.ArrayList;

import com.dbappsecurity.aas.module.risk.fragility.entity.RiskBehaviorPolicyTypeAggregationVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * 行为风险表 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/12/22 13:11:00
 */
@RestController
@RequestMapping("/api/riskBehavior")
public class RiskBehaviorController {

  /**
   * 行为风险表 服务
   */
  private final RiskBehaviorService riskBehaviorService;

  public RiskBehaviorController(RiskBehaviorService riskBehaviorService) {
    this.riskBehaviorService = riskBehaviorService;
  }

  /**
   * 修改行为风险表
   *
   * @param riskBehavior 修改行为风险表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior>
   *
   * @author stream.shen
   * @date 2022/12/22 13:11:00
   */
  @ApiLog("修改行为风险表")
  @PutMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class})
  public ApiResponse<RiskBehaviorBO> updateRiskBehavior(
      @RequestBody @Validated(UpdateGroup.class) RiskBehaviorBO riskBehavior) {
    return ApiResponse.success(riskBehaviorService.updateRiskBehavior(riskBehavior));
  }

  /**
   * 查询行为风险表列表
   *
   * @param riskBehavior 行为风险表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < * * * * *
      * com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorVO>>
   *
   * @author stream.shen
   * @date 2022/12/22 13:11:00
   */
  @ApiLog("查询行为风险表列表")
  @PostMapping("/query")
  public ApiResponse<Pages<RiskBehaviorVO>> getRiskBehaviorPages(
      @RequestBody @Validated RiskBehaviorQuery riskBehavior) {
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorPages(riskBehavior));
  }

  /**
   * 获取单个行为风险表
   *
   * @param riskBehaviorId 行为风险表ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDetailVO>
   *
   * @author stream.shen
   * @date 2022/12/22 13:11:00
   */
  @ApiLog("获取单个行为风险表")
  @GetMapping("/{riskBehaviorId}")
  public ApiResponse<RiskBehaviorDetailVO> getRiskBehavior(@PathVariable Long riskBehaviorId) {
    return ApiResponse.success(riskBehaviorService.getRiskBehavior(riskBehaviorId));
  }

  /**
   * 获取行为风险详情告警信息
   *
   * @param query	行为风险查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDetailVO>
   * @throws
   * @author stream.shen
   * @date 2024/5/10 15:14
  */
  @ApiLog("获取行为风险详情告警信息")
  @PostMapping("/alarmInfo")
  public ApiResponse<RiskBehaviorDetailVO> getRiskBehaviorAlarmInfo(@RequestBody @Validated RiskBehaviorAnalyzeQuery query){
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorAlarmInfo(query));
  }

  /**
   * 获取行为风险处置记录
   *
   * @param riskBehaviorId	行为风险表ID
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleLogVO>>
   * @throws
   * @author stream.shen
   * @date 2024/5/10 15:07
  */
  @ApiLog("获取行为风险处置记录")
  @GetMapping("/handleLog/{riskBehaviorId}")
  public ApiResponse<ArrayList<RiskBehaviorHandleLogVO>> getRiskBehaviorHandleLog(@PathVariable Long riskBehaviorId){
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorHandleLog(riskBehaviorId));
  }

  /**
   * 批量处置行为风险
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < java.lang.String>>
   *
   * @author stream.shen
   * @date 2022/12/26 15:14
   */
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class})
  @ApiLog("批量处置行为风险")
  @PutMapping("/batchHandle")
  public ApiResponse<ArrayList<String>> batchHandle(
      @RequestBody @Validated(BatchEditGroup.class) RiskBehaviorBO riskBehavior) {
    return ApiResponse.success(riskBehaviorService.batchHandle(riskBehavior));
  }

  /**
   * 行为风险不再告警
   *
   * @param riskBehavior
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2022/12/29 10:45
  */
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class})
  @ApiLog("行为风险不再告警")
  @PutMapping("/notAlarm")
  public ApiResponse<ArrayList<String>> notAlarm(@RequestBody @Validated(BatchEditGroup.class) RiskBehavior riskBehavior){
    return ApiResponse.success(riskBehaviorService.notAlarm(riskBehavior));
  }

  /**
   * 导出行为风险
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   *
   * @author stream.shen
   * @date 2022/12/26 16:08
   */
  @ApiLog("导出行为风险")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportRiskBehavior(@RequestBody RiskBehaviorQuery riskBehavior) {
    return ApiResponse.success(riskBehaviorService.exportRiskBehavior(riskBehavior));
  }

  /**
   * 行为风险用户行为画像趋势图(风险性分析)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAnalyzeUserPortraitTrendVO>
   *
   * @author stream.shen
   * @date 2022/12/27 19:18
   */
  @ApiLog("行为风险用户行为画像趋势图(风险性分析)")
  @PostMapping("/trend/userPortrait")
  public ApiResponse<RiskBehaviorAnalyzeUserPortraitTrendVO> riskBehaviorAnalyzeUserPortraitTrend(
      @RequestBody @Validated RiskBehaviorAnalyzeQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorAnalyzeUserPortraitTrend(query));
  }

  /**
   * 行为风险应用访问分布(风险性分析)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAppDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/27 21:06
   */
  @ApiLog("行为风险应用访问分布(风险性分析)")
  @PostMapping("/distribution/app")
  public ApiResponse<ArrayList<RiskBehaviorAppDistributionVO>> riskBehaviorAnalyzeAppDistribution(
      @RequestBody @Validated RiskBehaviorAnalyzeQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorAnalyzeAppDistribution(query));
  }

  /**
   * 行为风险访问Ip/Account分布(风险性分析)
   *
   * @param query
   * @return com.dbappsecurity.aas.common.ApiResponse<RiskBehaviorAnalyzeIpAccountDistributionVO>
   * @throws
   * @author stream.shen
   * @date 2023/3/14 15:03
  */
  @ApiLog("行为风险访问Ip/Account分布(风险性分析)")
  @PostMapping("/distribution/ipAccount")
  public ApiResponse<RiskBehaviorAnalyzeIpAccountDistributionVO> riskBehaviorAnalyzeIpAccountDistribution(@RequestBody @Validated RiskBehaviorAnalyzeQuery query){
    return ApiResponse.success(riskBehaviorService.riskBehaviorAnalyzeIpAccountDistribution(query));
  }

  /**
   * 行为风险访问UA分布(风险性分析)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorUADistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/28 19:35
   */
  @ApiLog("行为风险访问UA分布(风险性分析)")
  @PostMapping("/distribution/ua")
  public ApiResponse<ArrayList<RiskBehaviorUADistributionVO>> riskBehaviorAnalyzeUserAgentDistribution(
      @RequestBody @Validated RiskBehaviorAnalyzeQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorAnalyzeUserAgentDistribution(query));
  }

  /**
   * 行为风险访问api分布(风险性分析)
   *
   * @param query
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorApiDistributionVO>>
   * @throws
   * @author stream.shen
   * @date 2023/4/3 11:59
  */
  @ApiLog("行为风险访问api分布(风险性分析)")
  @PostMapping("/distribution/api")
  public ApiResponse<ArrayList<RiskBehaviorApiDistributionVO>> riskBehaviorAnalyzeApiDistribution(@RequestBody @Validated RiskBehaviorAnalyzeQuery query){
    return ApiResponse.success(riskBehaviorService.riskBehaviorAnalyzeApiDistribution(query));
  }

  /**
   * 行为风险访问账号分布(行为风险清单)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/28 14:27
   */
  @ApiLog("行为风险访问账号分布(行为风险清单)")
  @PostMapping("/distribution/account")
  public ApiResponse<ArrayList<RiskBehaviorAccountDistributionVO>> riskBehaviorAccountDistribution(@RequestBody RiskBehaviorQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorAccountDistribution(query));
  }

  /**
   * 行为风险访问IP分布(行为风险清单)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <RiskBehaviorIpDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/28 14:41
   */
  @ApiLog("行为风险访问IP分布(行为风险清单)")
  @PostMapping("/distribution/ip")
  public ApiResponse<ArrayList<RiskBehaviorIpDistributionVO>> riskBehaviorAnalyzeIpDistribution(@RequestBody RiskBehaviorQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorIpDistribution(query));
  }

  /**
   * 行为风险策略分布
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/28 15:13
   */
  @ApiLog("行为风险策略分布")
  @PostMapping("/distribution/policy")
  public ApiResponse<ArrayList<RiskBehaviorPolicyDistributionVO>> riskBehaviorPolicyDistribution(@RequestBody RiskBehaviorQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorPolicyDistribution(query));
  }

  /**
   * 行为风险等级分布
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorLevelDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/28 15:25
   */
  @ApiLog("行为风险等级分布")
  @PostMapping("/distribution/level")
  public ApiResponse<ArrayList<RiskBehaviorLevelDistributionVO>> riskBehaviorLevelDistribution(@RequestBody RiskBehaviorQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorLevelDistribution(query));
  }

  /**
   * 行为风险等级分组筛选
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorLevelDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/29 9:55
   */
  @ApiLog("行为风险等级分组筛选")
  @PostMapping("/group/level")
  public ApiResponse<ArrayList<RiskBehaviorLevelDistributionVO>> riskBehaviorLevelGroup(
      @RequestBody RiskBehaviorQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorLevelGroup(query));
  }

  /**
   * 行为风险处置状态分组筛选
   * 
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleStatusDistributionVO>>
   * @throws 
   * @author stream.shen
   * @date 2023/2/17 15:47 
  */
  @ApiLog("行为风险处置状态分组筛选")
  @PostMapping("/group/handleStatus")
  public ApiResponse<ArrayList<RiskBehaviorHandleStatusDistributionVO>> riskBehaviorHandleStatusGroup(@RequestBody RiskBehaviorQuery query){
    return ApiResponse.success(riskBehaviorService.riskBehaviorHandleStatusGroup(query));
  }

  /**
   * 风险行为策略分组筛选
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorPolicyDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/29 10:13
   */
  @ApiLog("风险行为策略分组筛选")
  @PostMapping("/group/policy")
  public ApiResponse<ArrayList<RiskBehaviorPolicyDistributionVO>> riskBehaviorPolicyGroup(
      @RequestBody RiskBehaviorQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorPolicyGroup(query));
  }

  /***
   * 获取行为风险请求数据标签下拉选择器
   *
   * @param query	行为风险表查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDataTagNameSelectVO>>
   * @throws
   * @author stream.shen
   * @date 2023/5/26 10:19
  */
  @ApiLog("获取行为风险请求数据标签下拉选择器")
  @PostMapping("/select/reqDataTagName")
  public ApiResponse<ArrayList<RiskBehaviorDataTagNameSelectVO>> getRiskBehaviorReqDataTagNameSelect(@RequestBody RiskBehaviorQuery query){
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorReqDataTagNameSelect(query));
  }

  /***
   * 获取行为风险请求数据标签下拉选择器
   *
   * @param query	行为风险表查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorDataTagNameSelectVO>>
   * @throws
   * @author stream.shen
   * @date 2023/5/26 10:19
   */
  @ApiLog("获取行为风险返回数据标签下拉选择器")
  @PostMapping("/select/rspDataTagName")
  public ApiResponse<ArrayList<RiskBehaviorDataTagNameSelectVO>> getRiskBehaviorRspDataTagNameSelect(@RequestBody RiskBehaviorQuery query){
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorRspDataTagNameSelect(query));
  }


  /**
   * 行为风险清单IP下拉列表查询
   *
   * @param query 行为风险表查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2023/2/1 14:51
  */
  @ApiLog("行为风险清单IP下拉列表查询")
  @PostMapping("/select/ip")
  public ApiResponse<ArrayList<String>> getRiskBehaviorIpSelect(@RequestBody RiskBehaviorQuery query){
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorIpSelect(query));
  }

  /**
   * 行为风险清单account下拉列表查询
   *
   * @param query	 行为风险表查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountSelectVO>>
   * @throws
   * @author stream.shen
   * @date 2023/2/1 15:06
  */
  @ApiLog("行为风险清单account下拉列表查询")
  @PostMapping("/select/account")
  public ApiResponse<ArrayList<RiskBehaviorAccountSelectVO>> getRiskBehaviorAccountSelect(@RequestBody RiskBehaviorQuery query){
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorAccountSelect(query));
  }

  /**
   * 行为风险清单应用名称下拉列表查询

   * @param query	行为风险表查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<RiskBehaviorAccessAppInfoSelectVO>>
   * @author zhen.li
   * @date 2023/12/28 11:31
  */
  @ApiLog("行为风险清单应用名称下拉列表查询")
  @PostMapping("/select/appName")
  public ApiResponse<ArrayList<RiskBehaviorAccessAppInfoSelectVO>> getRiskBehaviorAccessAppNameSelect(@RequestBody RiskBehaviorQuery query) {
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorAccessAppNameSelect(query));
  }

  /**
   * 行为风险清单应用状态下拉列表查询
   *
   * @param query	行为风险表查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<RiskBehaviorAccessAppInfoSelectVO>>
   * @author zhen.li
   * @date 2023/12/28 11:44
  */
  @ApiLog("行为风险清单应用状态下拉列表查询")
  @PostMapping("/select/appStatus")
  public ApiResponse<ArrayList<RiskBehaviorAccessAppInfoSelectVO>> getRiskBehaviorAccessAppStatusSelect(@RequestBody RiskBehaviorQuery query) {
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorAccessAppStatusSelect(query));
  }

  /**
   * 二次封装链路图(风险性分析)
   *
   * @param query
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.SecondaryPackagingRelation>>
   * @throws
   * @author stream.shen
   * @date 2023/4/14 12:02
  */
  @ApiLog("二次封装链路图(风险性分析)")
  @PostMapping("/link/secondaryPackaging")
  public ApiResponse<ArrayList<SecondaryPackagingRelation>> riskBehaviorAnalyzeSecondaryPackaging(@RequestBody @Validated RiskBehaviorAnalyzeQuery query){
    return ApiResponse.success(riskBehaviorService.riskBehaviorAnalyzeSecondaryPackaging(query));
  }

  /**
   * 根据行为风险策略ID查询风险策略相关信息
   *
   * @param policyBehaviorId 行为风险策略ID
   * @param riskBehaviorId   行为风险ID
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<RiskBehaviorPolicyInfoVO>>
   * @author zhen.li
   * @date 2023/8/3 11:37
  */
  @ApiLog("根据行为风险策略ID查询风险策略相关信息")
  @GetMapping("/behaviorPolicyInfo")
  public ApiResponse<ArrayList<RiskBehaviorPolicyInfoVO>> getRiskBehaviorPolicyInfo(@RequestParam String policyBehaviorId, @RequestParam String riskBehaviorId) {
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorPolicyInfo(policyBehaviorId, riskBehaviorId));
  }

  /**
   * 查询行为风险API资源分组集合
   *
   * @param query	查询参数传输对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<AuditLogRiskBehaviorApiInfo>>
   *
   * @author zhen.li
   * @date 2023/9/14 14:28
  */
  @ApiLog("查询行为风险API资源分组集合")
  @PostMapping("/riskBehaviorApiList")
  public ApiResponse<ArrayList<AuditLogRiskBehaviorApiInfo>> getRiskBehaviorApiList(@RequestBody RiskBehaviorQuery query) {
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorApiList(query));
  }

  /**
   * 查询行为风险接口的审计日志热力图
   *
   * @param logAuditQuery	查询参数传输对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<RiskBehaviorHeatMapVO>>
   *
   * @author zhen.li
   * @date 2023/9/14 14:30
  */
  @ApiLog("查询行为风险接口的审计日志热力图")
  @PostMapping("/heatMap")
  public ApiResponse<ArrayList<RiskBehaviorHeatMapVO>> getRiskBehaviorHeatMap(@RequestBody LogAuditQuery logAuditQuery) {
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorHeatMap(logAuditQuery));
  }

  /**
   * 行为风险应用状态下拉查询(风险性分析)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAppDistributionVO>>
   * @throws
   * @author stream.shen
   * @date 2024/1/10 14:04
  */
  @ApiLog("行为风险应用状态下拉查询(风险性分析)")
  @PostMapping("/analyze/select/appStatus")
  public ApiResponse<ArrayList<String>> riskBehaviorAnalyzeAppStatusSelect(
      @RequestBody @Validated RiskBehaviorAnalyzeQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorAnalyzeAppStatusSelect(query));
  }

  /**
   * 行为风险网段下拉框查询(风险性分析)
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAppDistributionVO>>
   *
   * @author stream.shen
   * @date 2022/12/27 21:06
   */
  @ApiLog("行为风险网段下拉框查询(风险性分析)")
  @PostMapping("/analyze/select/ipDict")
  public ApiResponse<ArrayList<DictIp>> riskBehaviorAnalyzeDictIpSelect(
      @RequestBody @Validated RiskBehaviorAnalyzeQuery query) {
    return ApiResponse.success(riskBehaviorService.riskBehaviorAnalyzeDictIpSelect(query));
  }

  /**
   * 行为风险执行恒脑AI解读
   *
   * @param riskBehavior 行为风险业务处理类
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorVO>
   *
   * @author zhen.li
   * @date 2024/11/20 11:22
   */
  @ApiLog("行为风险执行恒脑AI解读")
  @PostMapping("/ai/interpretation")
  public ApiResponse<RiskBehaviorVO> riskBehaviorAiInterpretation(@RequestBody RiskBehaviorBO riskBehavior) {
    return ApiResponse.success(riskBehaviorService.aiInterpretation(riskBehavior.getRiskBehaviorId()));
  }

  /***
   * 根据策略类型分类
   * 
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskBehaviorPolicyTypeAggregationVO>>
   * @throws 
   * @author dylan.zhang1
   * @date 2025/9/28 15:52 
  */
  @ApiLog("获取行为风险策略类型聚合")
  @PostMapping("/aggregation/policyType")
  public ApiResponse<ArrayList<RiskBehaviorPolicyTypeAggregationVO>> getRiskBehaviorPolicyTypeAggregation(@RequestBody RiskBehaviorQuery riskBehavior) {
    return ApiResponse.success(riskBehaviorService.getRiskBehaviorPolicyTypeAggregation(riskBehavior));
  }

}

