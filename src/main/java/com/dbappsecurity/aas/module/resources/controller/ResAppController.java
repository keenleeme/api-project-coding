package com.dbappsecurity.aas.module.resources.controller;


import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.dispatch.entity.AppNameFindConfigVO;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.resources.collect.app.ResAppStatisticsHandler;
import com.dbappsecurity.aas.module.resources.entity.AppClassVO;
import com.dbappsecurity.aas.module.resources.entity.AppNameImportResultVO;
import com.dbappsecurity.aas.module.resources.entity.LlmAuditConfigResponseVO;
import com.dbappsecurity.aas.module.resources.entity.LlmAuditUpdateDTO;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppBO;
import com.dbappsecurity.aas.module.resources.entity.ResAppLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResAppMergeDTO;
import com.dbappsecurity.aas.module.resources.entity.ResAppQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAppSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResAppVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart;
import com.dbappsecurity.aas.module.resources.entity.enums.AppClassEnum;
import com.dbappsecurity.aas.module.resources.handler.AccountPickHandler;
import com.dbappsecurity.aas.module.resources.service.AppNameFindConfHandler;
import com.dbappsecurity.aas.module.resources.service.LlmAuditConfHandler;
import com.dbappsecurity.aas.module.resources.service.ResAppService;
import com.dbappsecurity.aas.module.resources.task.ResourceAutoMergeJob;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * 应用资源 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@RestController
@RequestMapping("/api/resApp")
public class ResAppController {

  private final ResAppStatisticsHandler resAppStatisticsHandler;

  /**
   * 应用资源 服务
   */
  private final ResAppService resAppService;

  private final ResourceAutoMergeJob resourceAutoMergeJob;

  public ResAppController(ResAppStatisticsHandler resAppStatisticsHandler, ResAppService resAppService, ResourceAutoMergeJob resourceAutoMergeJob) {
    this.resAppStatisticsHandler = resAppStatisticsHandler;
    this.resAppService = resAppService;
    this.resourceAutoMergeJob = resourceAutoMergeJob;
  }

  /**
   * 修改应用资源
   *
   * @param resApp 修改应用资源实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ResApp>
   *
   * @author stream.shen
   * @date 2022/06/24 16:42:00
   */
  @ApiLog("修改应用资源")
  @PutMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, AccountPickHandler.class})
  public ApiResponse<ResAppBO> updateResApp(@RequestBody @Validated(UpdateGroup.class) ResAppBO resApp) {
    return ApiResponse.success(resAppService.updateResApp(resApp));
  }

  /**
   * 查询应用资源列表
   *
   * @param resApp 应用资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < * * * * com.dbappsecurity.aas.module.resources.entity.ResAppVO>>
   *
   * @author stream.shen
   * @date 2022/06/21 15:22:00
   */
  @ApiLog("查询应用资源列表")
  @PostMapping("/query")
  public ApiResponse<Pages<ResAppVO>> getResAppPages(@RequestBody @Validated ResAppQuery resApp) {
    return ApiResponse.success(resAppService.getResAppPages(resApp));
  }

  /**
   * 查询应用资源列表(用于下拉框选择应用资源)
   *
   * @param resApp	应用资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResAppVO>>
   * @throws
   * @author stream.shen
   * @date 2023/5/8 10:01
  */
  @ApiLog("查询应用资源列表(用于下拉框选择应用资源)")
  @PostMapping("/query/simple")
  public ApiResponse<Pages<ResAppVO>> getResAppSimplePages(@RequestBody @Validated ResAppQuery resApp){
    return ApiResponse.success(resAppService.getResAppSimplePages(resApp));
  }

  /**
   * 获取单个应用资源
   *
   * @param appId 应用资源ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ResAppVO>
   *
   * @author stream.shen
   * @date 2022/06/24 16:42:00
   */
  @ApiLog("获取单个应用资源")
  @GetMapping("/{appId}")
  public ApiResponse<ResAppVO> getResApp(@PathVariable Long appId) {
    return ApiResponse.success(resAppService.getResApp(appId));
  }

  /**
   * 删除应用资源
   *
   * @param appId 应用资源ID，多个ID之间用英文逗号间隔
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < * * com.dbappsecurity.aas.module.resources.entity.ResAppVO>>
   *
   * @author stream.shen
   * @date 2022/6/29 21:16
   */
  @ApiLog("删除应用资源")
  @DeleteMapping
  public ApiResponse<ArrayList<ResAppVO>> delete(@RequestParam Set<Long> appId) {
    return ApiResponse.success(resAppService.delete(appId));
  }

  /**
   * 获取应用类别信息
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.AppClassVO>
   *
   * @author stream.shen
   * @date 2022/6/30 11:13
   */
  @ApiLog("获取应用类别信息")
  @GetMapping("/allClass")
  public ApiResponse<HashMap<String, Object>> allClass() {
    final ArrayList<AppClassVO> collect = Arrays.stream(AppClassEnum.values()).map(AppClassVO::new).collect(Collectors.toCollection(ArrayList::new));
    final HashMap<String, Object> data = Maps.newHashMap();
    data.put("appMainClasses",collect);
    return ApiResponse.success(data);
  }

  /**
   * 导出APP资源文件
   *
   * @param resAppQuery APP资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   * @throws
   * @author stream.shen
   * @date 2022/11/22 13:42
  */
  @ApiLog("导出APP资源文件")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportResApp(@RequestBody ResAppQuery resAppQuery){
    return ApiResponse.success(resAppService.exportResApp(resAppQuery));
  }

  /**
   *  应用生命周期分布
   *
   * @param resAppQuery
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>>
   * @throws
   * @author stream.shen
   * @date 2022/11/24 9:43
  */
  @ApiLog("应用生命周期分布")
  @PostMapping("/lifeCycleDistribution")
  public ApiResponse<ArrayList<ResAppChart>> resAppLifeCycleDistribution(@RequestBody ResAppQuery resAppQuery){
    return ApiResponse.success(resAppService.resAppLifeCycleDistribution(resAppQuery));
  }

  /**
   * 应用协议分布
   *
   * @param resAppQuery	查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>>
   *
   * @author zhen.li
   * @date 2024/10/22 11:08
  */
  @ApiLog("应用协议分布")
  @PostMapping("/protoAppDistribution")
  public ApiResponse<ArrayList<ResAppChart>> resAppProtoAppDistribution(@RequestBody ResAppQuery resAppQuery){
    return ApiResponse.success(resAppService.resAppProtoAppDistribution(resAppQuery));
  }

  /**
   * 应用状态分布
   *
   * @param resAppQuery
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>>
   * @throws
   * @author stream.shen
   * @date 2022/11/22 16:07
  */
  @ApiLog("应用状态分布")
  @PostMapping("/appStatusDistribution")
  public ApiResponse<ArrayList<ResAppChart>> resAppStatusDistribution(@RequestBody ResAppQuery resAppQuery){
    return ApiResponse.success(resAppService.resAppStatusDistribution(resAppQuery));
  }

  /**
   * 应用部署域分布
   *
   * @param resAppQuery
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>>
   * @throws
   * @author stream.shen
   * @date 2022/11/22 16:18
  */
  @ApiLog("应用部署域分布")
  @PostMapping("/appDestDomainDistribution")
  public ApiResponse<ArrayList<ResAppChart>> resAppDestDomainDistribution(@RequestBody ResAppQuery resAppQuery) {
    return ApiResponse.success(resAppService.resAppDestDomainDistribution(resAppQuery));
  }

  /**
   * 应用访问域分布
   *
   * @param resAppQuery	查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>>
   *
   * @author zhen.li
   * @date 2023/5/22 11:31
  */
  @ApiLog("应用访问域分布")
  @PostMapping("/appSrcDomainDistribution")
  public ApiResponse<ArrayList<ResAppChart>> resAppSrcDomainDistribution(@RequestBody ResAppQuery resAppQuery) {
    return ApiResponse.success(resAppService.resAppSrcDomainDistribution(resAppQuery));
  }

  /**
   * 获取应用资源中部署域的所有数据去重集合
   *
   * @param query
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResAppSelectVO>>
   * @throws
   * @author stream.shen
   * @date 2022/11/24 12:40
  */
  @ApiLog("获取应用资源中部署域的所有数据去重集合")
  @PostMapping("/select/appDestDomain")
  public ApiResponse<ArrayList<ResAppSelectVO>> getResAppQueryConditionDestDomainSelect(@RequestBody ResAppQuery query){
    return ApiResponse.success(resAppService.getResAppQueryConditionDestDomainSelect(query));
  }

  /**
   * 获取应用资源中访问域的所有数据去重集合
   *
   * @param query	查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResAppSelectVO>>
   *
   * @author zhen.li
   * @date 2023/5/22 14:49
  */
  @ApiLog("获取应用资源中访问域的所有数据去重集合")
  @PostMapping("/select/appSrcDomain")
  public ApiResponse<ArrayList<ResAppSelectVO>> getResAppQueryConditionSrcDomainSelect(@RequestBody ResAppQuery query){
    return ApiResponse.success(resAppService.getResAppQueryConditionSrcDomainSelect(query));
  }

  /**
   * 获取应用生命周期自动打标周期配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ResAppLifeCycleConfig>
   * @author zhen.li
   * @date 2022/11/22 15:08
  */
  @ApiLog("获取应用生命周期自动打标周期配置")
  @GetMapping("/config/appLifeCycle")
  public ApiResponse<ResAppLifeCycleConfig> getResAppLifeCycleConfig() {
    return ApiResponse.success(resAppService.getResAppLifeCycleConfig());
  }

  /**
   * 更新应用生命周期自动打标周期配置
   *
   * @param appLifeCycleConfig 应用生命周期自动打标周期配置
   * @return com.dbappsecurity.aas.common.ApiResponse<ResAppLifeCycleConfig>
   * @author zhen.li
   * @date 2022/11/22 15:08
  */
  @ApiLog("更新应用生命周期自动打标周期配置")
  @PutMapping("/config/appLifeCycle")
  public ApiResponse<ResAppLifeCycleConfig> updateResAppLifeCycleConfig(@RequestBody ResAppLifeCycleConfig appLifeCycleConfig) {
    return ApiResponse.success(resAppService.updateResAppLifeCycleConfig(appLifeCycleConfig));
  }

  /**
   * 应用合并
   *
   * @param resAppMergeDTO	应用手动合并前端传输实体
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResApp>
   * @throws
   * @author stream.shen
   * @date 2023/8/18 17:19
  */
  @ApiLog("应用合并")
  @PutMapping("/merge")
  public ApiResponse<ResApp> mergeResApp(@RequestBody @Validated ResAppMergeDTO resAppMergeDTO) {
    return ApiResponse.success(resAppService.mergeResApp(resAppMergeDTO));
  }

  /**
   * 用于应用自动合并测试
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2023/8/30 16:13
  */
  @ApiLog("应用自动合并测试")
  @GetMapping("/autoMerge/test")
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class,AccountPickHandler.class})
  public ApiResponse<String> autoMergeResAppTest(){
    return ApiResponse.success(resAppService.autoMergeResAppTest());
  }

  @ApiLog("资源自动合并测试(API合并、应用合并、生命周期打标)")
  @GetMapping("/autoMerge/resource/test")
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class,AccountPickHandler.class})
  public ApiResponse<String> autoMergeResourceTest() throws InterruptedException {
    resourceAutoMergeJob.exec();
    return ApiResponse.success(null);
  }

  /**
   * 获取应用名称自动提取配置
   *
   * @param isDefault 是否查询默认配置 0-否 1-是
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dispatch.entity.AppNameFindConfigVO>
   * @throws
   * @author stream.shen
   * @date 2024/2/26 20:00
  */
  @ApiLog("获取应用名称自动提取配置")
  @GetMapping("/appNameFindConfig")
  public ApiResponse<AppNameFindConfigVO> appNameFindConfig(@RequestParam("isDefault") Integer isDefault){
    return ApiResponse.success(resAppService.appNameFindConfig(isDefault));
  }

  /**
   * 修改应用名称自动提取配置
   *
   * @param appNameFindConfigVO	应用名称自动提取配置实体类
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dispatch.entity.AppNameFindConfigVO>
   * @throws
   * @author stream.shen
   * @date 2024/2/26 20:00
  */
  @ReturningAdviceKafka(handler = AppNameFindConfHandler.class)
  @ApiLog("修改应用名称自动提取配置")
  @PutMapping("/appNameFindConfig")
  public ApiResponse<AppNameFindConfigVO> updateAppNameFindConfig(@RequestBody AppNameFindConfigVO appNameFindConfigVO){
    return ApiResponse.success(resAppService.updateAppNameFindConfig(appNameFindConfigVO));
  }

  /**
   * 模型审计配置更新接口
   *
   * @param llmAuditUpdateDTO LLM审计配置更新传输对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.LlmAuditConfigResponseVO>
   * @author system
   * @date 2024/12/22
   */
  @ApiLog("模型审计配置更新")
  @PutMapping("/llmAuditConfig")
  @ReturningAdviceKafka(handler = LlmAuditConfHandler.class)
  public ApiResponse<LlmAuditConfigResponseVO> updateLlmAuditConfig(@RequestBody @Validated LlmAuditUpdateDTO llmAuditUpdateDTO) {
    return ApiResponse.success(resAppService.updateLlmAuditConfig(llmAuditUpdateDTO));
  }

  /**
   * 下载批量导入应用名称模板
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   *
   * @author zhen.li
   * @date 2025/8/27 9:40
  */
  @ApiLog("下载批量导入应用名称模板")
  @GetMapping("/importAppNameTemplate/download")
  public ApiResponse<JSONObject> downloadBatchImportAppNameTemplate() {
    return ApiResponse.success(this.resAppService.downloadBatchImportAppNameTemplate());
  }

  /**
   * 批量导入应用名称接口
   *
   * @param fileUploadDTO 文件上传类
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.AppNameImportResultVO>
   * @author zhen.li
   * @date 2025/8/26 11:20
  */
  @ApiLog("批量导入应用名称接口")
  @PutMapping("/batchImportAppName")
  public ApiResponse<AppNameImportResultVO> batchImportAppName(@RequestBody FileUploadDTO fileUploadDTO) {
      return ApiResponse.success(this.resAppService.batchImportAppName(fileUploadDTO));
  }

}

