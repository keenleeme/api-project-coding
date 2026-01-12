package com.dbappsecurity.aas.module.resources.controller;


import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiAiInterpretationBO;
import com.dbappsecurity.aas.module.resources.entity.ResApiBO;
import com.dbappsecurity.aas.module.resources.entity.ResApiContentTypeSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiDestDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApiPolicyFragilityVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiQuery;
import com.dbappsecurity.aas.module.resources.entity.ResApiRiskFragilityProfileDistributionVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiSrcDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.entity.chart.ResApiChart;
import com.dbappsecurity.aas.module.resources.handler.AccountPickHandler;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import java.util.ArrayList;
import java.util.LinkedList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * API资源 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/06/29 21:04:00
 */
@RestController
@RequestMapping("/api/resApi")
public class ResApiController {

  /**
   * API资源 服务
   */
  private final ResApiService resApiService;

  public ResApiController(ResApiService resApiService) {
    this.resApiService = resApiService;
  }

  /**
   * 查询API资源列表
   *
   * @param resApi API资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < * * * * *
      * com.dbappsecurity.aas.module.resources.entity.ResApiVO>>
   *
   * @author stream.shen
   * @date 2022/06/29 21:04:00
   */
  @ApiLog("查询API资源列表")
  @PostMapping("/query")
  public ApiResponse<Pages<ResApiVO>> getResApiPages(@RequestBody @Validated ResApiQuery resApi){
    return ApiResponse.success(resApiService.getResApiPages(resApi));
  }

  /**
   * API资源脆弱性风险数量TOP10
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiVO>>
   * @throws
   * @author stream.shen
   * @date 2024/7/10 14:31
  */
  @ApiLog("API资源脆弱性风险数量TOP10")
  @GetMapping("/riskFragilityCountTop10")
  public ApiResponse<ArrayList<ResApiVO>> getRiskFragilityCountTop10(){
    return ApiResponse.success(resApiService.getRiskFragilityCountTop10());
  }

  /**
   * 查询API资源关联脆弱性风险策略信息
   *
   * @param resApi	API资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiPolicyFragilityVO>>
   * @throws
   * @author stream.shen
   * @date 2024/7/2 9:32
  */
  @ApiLog("查询API资源关联脆弱性风险策略信息")
  @PostMapping("/policyFragility/group")
  public ApiResponse<ArrayList<ResApiPolicyFragilityVO>> getResApiPolicyFragilityGroup(@RequestBody ResApiQuery resApi){
    return ApiResponse.success(resApiService.getResApiPolicyFragilityGroup(resApi));
  }

  /**
   * 查询API资源列表(用于下拉框选择API资源)
   *
   * @param resApi	API资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResApiVO>>
   * @throws
   * @author stream.shen
   * @date 2023/5/8 14:28
  */
  @ApiLog("查询API资源列表(用于下拉框选择API资源)")
  @PostMapping("/query/simple")
  public ApiResponse<Pages<ResApiVO>> getResApiSimplePages(@RequestBody @Validated ResApiQuery resApi){
    return ApiResponse.success(resApiService.getResApiSimplePages(resApi));
  }

  /**
   * 应用画像查询API资源列表
   *
   * @param resApiQuery	API资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiVO>>
   * @throws
   * @author stream.shen
   * @date 2022/12/6 15:49
  */
  @ApiLog("应用画像查询API资源列表")
  @PostMapping("/tree")
  public ApiResponse<ArrayList<ResApiVO>> getResApiTree(@RequestBody ResApiQuery resApiQuery){
    return ApiResponse.success(resApiService.getResApiTree(resApiQuery));
  }

  /**
   * 获取单个API资源
   *
   * @param apiId API资源ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   *
   * @author stream.shen
   * @date 2022/06/29 21:04:00
   */
  @ApiLog("获取单个API资源")
  @GetMapping("/{apiId}")
  public ApiResponse<ResApiVO> getResApi(@PathVariable Long apiId) {
    return ApiResponse.success(resApiService.getResApi(apiId));
  }

  /**
   * 修改API资源信息
   *
   * @param resApiBO API应用资源业务bean对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   *
   * @author stream.shen
   * @date 2022/8/20 13:03
   */
  @ApiLog("修改API资源信息")
  @PutMapping
  public ApiResponse<ResApiVO> updateResApi(@RequestBody @Validated ResApiBO resApiBO) {
    return ApiResponse.success(resApiService.updateResApi(resApiBO));
  }

  /**
   * 修改API资源类型
   *
   * @param resApiBO	API应用资源业务bean对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   * @author zhen.li
   * @date 2024/1/24 17:19
  */
  @ApiLog("修改API资源类型")
  @PutMapping("/resourceType")
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, AccountPickHandler.class})
  public ApiResponse<ResApiVO> updateResApiResourceType(@RequestBody ResApiBO resApiBO) {
    return ApiResponse.success(resApiService.updateResApiResourceType(resApiBO));
  }

  /**
   * 修改API参数配置 并进行参数合并
   *
   * @param resApiBO API应用资源业务bean对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.Long>
   *
   * @author stream.shen
   * @date 2022/8/20 13:22
   */
  @ApiLog("修改API参数配置")
  @PutMapping("/apiParamConfig")
  public ApiResponse<JSONObject> updateApiParamConfig(@RequestBody @Validated ResApiBO resApiBO) {
    return ApiResponse.success(resApiService.updateApiParamConfig(resApiBO));
  }

  /**
   * 导出API资源文件
   *
   * @param resApiQuery API资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   *
   * @author stream.shen
   * @date 2022/8/20 14:10
   */
  @ApiLog("导出API资源文件")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportResApi(@RequestBody ResApiQuery resApiQuery) {
    return ApiResponse.success(resApiService.exportResApi(resApiQuery));
  }

  /**
   * 统计API生命周期分布
   *
   * @param resApi API资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < ReportChart>>
   *
   * @author zhen.li
   * @date 2022/11/21 17:04
   */
  @ApiLog("API生命周期分布")
  @PostMapping("/distribution/lifeCycle")
  public ApiResponse<ArrayList<ReportChart>> lifeCycleDistribution(@RequestBody ResApiQuery resApi) {
    return ApiResponse.success(resApiService.getResApiLifeCycleDistribution(resApi));
  }

  /**
   * API部署域分布
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.resources.entity.ResAppVO>>
   *
   * @author stream.shen
   * @date 2022/11/22 16:18
   */
  @ApiLog("API部署域分布")
  @PostMapping("/apiDestDomainDistribution")
  public ApiResponse<ArrayList<ResApiChart>> resApiDestDomainDistribution(@RequestBody ResApiQuery resApiQuery) {
    return ApiResponse.success(resApiService.resApiDestDomainDistribution(resApiQuery));
  }

  /**
   * 统计返回类型分布
   *
   * @param resApi API资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < ReportChart>>
   *
   * @author zhen.li
   * @date 2022/11/21 17:15
   */
  @ApiLog("返回类型分布")
  @PostMapping("/distribution/contentType")
  public ApiResponse<ArrayList<ReportChart>> contentTypeDistribution(@RequestBody ResApiQuery resApi) {
    return ApiResponse.success(resApiService.getResApiContentTypeDistribution(resApi));
  }

  /**
   * 统计请求敏感数据特征分布
   *
   * @param resApi API资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>>
   * @throws
   * @author stream.shen
   * @date 2023/6/29 20:23
  */
  @ApiLog("请求敏感数据特征分布")
  @PostMapping("/distribution/reqSensitiveData")
  public ApiResponse<ArrayList<ReportChart>> reqSensitiveDataDistribution(@RequestBody ResApiQuery resApi) {
    return ApiResponse.success(resApiService.getResApiReqSensitiveDataDistribution(resApi));
  }

  /**
   * 统计返回敏感数据特征分布
   *
   * @param resApi API资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>>
   * @throws
   * @author stream.shen
   * @date 2023/6/29 20:23
  */
  @ApiLog("返回敏感数据特征分布")
  @PostMapping("/distribution/rspSensitiveData")
  public ApiResponse<ArrayList<ReportChart>> rspSensitiveDataDistribution(@RequestBody ResApiQuery resApi) {
    return ApiResponse.success(resApiService.getResApiRspSensitiveDataDistribution(resApi));
  }

  /**
   * API资源对应脆弱性风险等级分布
   *
   * @param resApi	API资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.LinkedList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>>
   * @throws
   * @author stream.shen
   * @date 2024/7/1 18:46
  */
  @ApiLog("API资源对应脆弱性风险等级分布")
  @PostMapping("/distribution/riskFragilityLevel")
  public ApiResponse<LinkedList<ReportChart>> riskFragilityLevelDistribution(@RequestBody ResApiQuery resApi){
    return ApiResponse.success(resApiService.riskFragilityLevelDistribution(resApi));
  }

  /**
   * API资源对应脆弱性策略分布接口
   *
   * @param resApi	API资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.LinkedList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>>
   * @throws
   * @author stream.shen
   * @date 2024/7/1 18:48
  */
  @ApiLog("API资源对应脆弱性策略分布接口")
  @PostMapping("/distribution/policyFragility")
  public ApiResponse<LinkedList<ReportChart>> riskFragilityPolicyDistribution(@RequestBody ResApiQuery resApi){
    return ApiResponse.success(resApiService.riskFragilityPolicyDistribution(resApi));
  }

  /**
   * API资源对应脆弱性风险概况分布接口
   *
   * @param resApi	API资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResApiRiskFragilityProfileDistributionVO>
   * @throws
   * @author stream.shen
   * @date 2024/7/11 16:59
  */
  @ApiLog("API资源对应脆弱性风险概况分布接口")
  @PostMapping("/distribution/riskFragilityProfile")
  public ApiResponse<ResApiRiskFragilityProfileDistributionVO> resApiRiskFragilityProfileDistribution(@RequestBody ResApiQuery resApi){
    return ApiResponse.success(resApiService.resApiRiskFragilityProfileDistribution(resApi));
  }

  /**
   * 获取API生命周期自动打标周期配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ResAppLifeCycleConfig>
   *
   * @author zhen.li
   * @date 2022/11/22 15:09
   */
  @ApiLog("获取API生命周期自动打标周期配置")
  @GetMapping("/config/apiLifeCycle")
  public ApiResponse<ResApiLifeCycleConfig> getResApiLifeCycleConfig() {
    return ApiResponse.success(resApiService.getResApiLifeCycleConfig());
  }

  /**
   * 更新API生命周期自动打标周期配置
   *
   * @param apiLifeCycleConfig API生命周期自动打标周期配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ResAppLifeCycleConfig>
   *
   * @author zhen.li
   * @date 2022/11/22 15:09
   */
  @ApiLog("更新API生命周期自动打标周期配置")
  @PutMapping("/config/apiLifeCycle")
  public ApiResponse<ResApiLifeCycleConfig> updateResApiLifeCycleConfig(
      @RequestBody ResApiLifeCycleConfig apiLifeCycleConfig) {
    return ApiResponse.success(resApiService.updateResApiLifeCycleConfig(apiLifeCycleConfig));
  }

  /**
   * 获取API部署域下拉框集合
   *
   * @param resApi API资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @author zhen.li
   * @date 2022/11/23 21:43
  */
  @ApiLog("获取API部署域下拉框集合")
  @PostMapping("/select/apiDestDomain")
  public ApiResponse<ArrayList<ResApiDestDomainSelectVO>> getResApiDestDomainSelect(@RequestBody ResApiQuery resApi) {
    return ApiResponse.success(resApiService.getResApiDestDomainSelect(resApi));
  }

  /**
   * 获取API访问域下拉框集合
   *
   * @param resApi 查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiSrcDomainSelectVO>>
   *
   * @author zhen.li
   * @date 2023/5/22 17:05
  */
  @ApiLog("获取API访问域下拉框集合")
  @PostMapping("/select/apiSrcDomain")
  public ApiResponse<ArrayList<ResApiSrcDomainSelectVO>> getResApiSrcDomainSelect(@RequestBody ResApiQuery resApi) {
    return ApiResponse.success(resApiService.getResApiSrcDomainSelect(resApi));
  }

  /**
   * 获取API返回类型下拉框集合
   *
   * @param resApi API资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @author zhen.li
   * @date 2022/11/23 21:43
  */
  @ApiLog("获取API返回类型下拉框集合")
  @PostMapping("/select/apiContentType")
  public ApiResponse<ArrayList<ResApiContentTypeSelectVO>> getResApiContentTypeSelect(@RequestBody ResApiQuery resApi) {
    return ApiResponse.success(resApiService.getResApiContentTypeSelect(resApi));
  }

  @ApiLog("API合并测试调用接口")
  @GetMapping("/apiAutoMerge")
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class,AccountPickHandler.class})
  public ApiResponse apiAutoMerge() {
    resApiService.apiAutoMerge();
    return ApiResponse.success(null);
  }

  /**
   * 根据API资源ID查询应用名称
   *
   * @param apiId	API资源ID
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/9/13 15:53
  */
  @ApiLog("根据API资源ID查询应用名称")
  @GetMapping("/getAppNameByApiId/{apiId}")
  public ApiResponse<ResApiVO> getAppNameByApiId(@PathVariable String apiId) {
    return ApiResponse.success(resApiService.getAppNameByApiId(apiId));
  }

  /**
   * 获取API资源关联应用分组筛选
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO>>
   * @throws
   * @author stream.shen
   * @date 2024/8/22 17:51
   */
  @ApiLog("获取API资源关联应用分组筛选")
  @PostMapping("/group/app")
  public ApiResponse<ArrayList<RelateAppGroupVO>> resApiRelateAppGroup(@RequestBody ResApiQuery resApi){
    return ApiResponse.success(this.resApiService.resApiRelateAppGroup(resApi));
  }

  /**
   * 手动触发AI解读接口
   *
   * @param aiInterpretation AI解读对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   *
   * @author zhen.li
   * @date 2024/4/24 15:02
   */
  @ApiLog("手动触发AI解读接口")
  @PostMapping("/aiInterpretation")
  public ApiResponse<ResApiVO> aiInterpretation(@RequestBody @Validated ResApiAiInterpretationBO aiInterpretation) {
    return ApiResponse.success(this.resApiService.aiInterpretation(aiInterpretation));
  }

  /**
   * 获取ai解读业务数据标签下拉框集合
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2024/4/29 14:12
   */
  @ApiLog("获取ai解读业务数据标签下拉框集合")
  @PostMapping("/select/aiInInterpretationBusinessData")
  public ApiResponse<ArrayList<String>> aiInInterpretationBusinessDataSelect(@RequestBody ResApiQuery resApi){
    return ApiResponse.success(resApiService.aiInInterpretationBusinessDataSelect(resApi));
  }

  /**
   * 获取ai解读业务类型下拉框集合
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2024/4/29 14:12
   */
  @ApiLog("获取ai解读业务类型下拉框集合")
  @PostMapping("/select/aiInterpretationBusinessType")
  public ApiResponse<ArrayList<String>> aiInterpretationBusinessTypeSelect(@RequestBody ResApiQuery resApi){
    return ApiResponse.success(resApiService.aiInterpretationBusinessTypeSelect(resApi));
  }

}

