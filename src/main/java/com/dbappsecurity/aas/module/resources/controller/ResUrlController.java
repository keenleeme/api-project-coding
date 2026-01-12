package com.dbappsecurity.aas.module.resources.controller;

import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.resources.collect.url.ResUrlIncrementCache;
import com.dbappsecurity.aas.module.resources.collect.url.ResUrlStatisticsHandler;
import com.dbappsecurity.aas.module.resources.entity.ResPersistResultVO;
import com.dbappsecurity.aas.module.resources.entity.ResPersistenceStatus;
import com.dbappsecurity.aas.module.resources.entity.ResUrlBO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlContentTypeSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlDestDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlQuery;
import com.dbappsecurity.aas.module.resources.entity.ResUrlSrcDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlVO;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.resources.service.ResUrlService;

/**
 * URL资源 前端控制器
 *
 * @author spike.wang
 * @createTime 2024/01/15 17:16:00
 */
@RestController
@RequestMapping("/api/resUrl")
public class ResUrlController {

  private final ResUrlStatisticsHandler resUrlStatisticsHandler;

  /**
   * URL资源 服务
   */
  private final ResUrlService resUrlService;

  private final ResUrlIncrementCache resUrlIncrementCache;

  public ResUrlController(ResUrlStatisticsHandler resUrlStatisticsHandler, ResUrlService resUrlService, ResUrlIncrementCache resUrlIncrementCache) {
    this.resUrlStatisticsHandler = resUrlStatisticsHandler;
    this.resUrlService = resUrlService;
    this.resUrlIncrementCache = resUrlIncrementCache;
  }

  /**
   * 查询URL资源列表
   *
   * @param query	URL资源查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages<ResUrlVO>>
   * @author zhen.li
   * @date 2024/1/19 11:34
  */
  @ApiLog("查询URL资源列表")
  @PostMapping("/query")
  public ApiResponse<Pages<ResUrlVO>> getResUrlPages(@RequestBody @Validated ResUrlQuery query){
    return ApiResponse.success(resUrlService.getResUrlPages(query));
  }

  /**
   * 导出URL资源列表
   *
   * @param query	URL资源查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   * @author zhen.li
   * @date 2024/1/23 15:16
  */
  @ApiLog("导出URL资源列表")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportResUrlPages(@RequestBody ResUrlQuery query){
    return ApiResponse.success(resUrlService.exportResUrl(query));
  }

  /**
   * 修改URL资源信息
   *
   * @param resUrlBO URL资源业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<ResUrlVO>
   * @author zhen.li
   * @date 2024/1/23 15:45
  */
  @ApiLog("修改URL资源信息")
  @PutMapping
  public ApiResponse<ResUrlVO> updateResUrl(@RequestBody ResUrlBO resUrlBO) {
    return ApiResponse.success(resUrlService.updateResUrl(resUrlBO));
  }

  /**
   * 修改URL资源类型
   *
   * @param resUrlBO URL资源业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<ResUrlVO>
   * @author zhen.li
   * @date 2024/1/23 19:42
  */
  @ApiLog("修改URL资源类型")
  @PutMapping("/resourceType")
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class})
  public ApiResponse<ResUrlVO> updateResUrlResourceType(@RequestBody ResUrlBO resUrlBO) {
    return ApiResponse.success(resUrlService.updateResUrlResourceType(resUrlBO));
  }

  /**
   * 获取URL返回类型下拉框集合
   *
   * @param query	URL资源查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<ResUrlContentTypeSelectVO>>
   * @author zhen.li
   * @date 2024/1/19 16:24
  */
  @ApiLog("获取URL返回类型下拉框集合")
  @PostMapping("/select/urlContentType")
  public ApiResponse<ArrayList<ResUrlContentTypeSelectVO>> getResUrlContentTypeSelect(@RequestBody ResUrlQuery query) {
    return ApiResponse.success(resUrlService.getResUrlContentTypeSelect(query));
  }

  /**
   * 查询URL资源部署域选择器
   *
   * @param query	URL资源查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<ResUrlDestDomainSelectVO>>
   * @author zhen.li
   * @date 2024/1/19 16:24
  */
  @ApiLog("查询URL资源部署域选择器")
  @PostMapping("/select/urlDestDomain")
  public ApiResponse<ArrayList<ResUrlDestDomainSelectVO>> getResUrlDestDomainSelect(@RequestBody ResUrlQuery query) {
    return ApiResponse.success(resUrlService.getResUrlDestDomainSelect(query));
  }

  /**
   * 查询URL资源访问域选择器
   *
   * @param query	URL资源查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<ResUrlSrcDomainSelectVO>>
   * @author zhen.li
   * @date 2024/1/19 16:25
  */
  @ApiLog("查询URL资源访问域选择器")
  @PostMapping("/select/urlSrcDomain")
  public ApiResponse<ArrayList<ResUrlSrcDomainSelectVO>> getResUrlSrcDomainSelect(@RequestBody ResUrlQuery query) {
    return ApiResponse.success(resUrlService.getResUrlSrcDomainSelect(query));
  }

  @ApiLog("将当前API表内的URL资源拷贝到新的URL资源表")
  @GetMapping("/copy")
  public ApiResponse<String> copyData() {
    resUrlService.copyData();
    return ApiResponse.success("拷贝成功");
  }

  /**
   * URL内存增量缓存立即入库
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResPersistResultVO>
   * 入库结果
   *
   * @author spike.wang
   * @date 2024/3/25 14:17
   */
  @ApiLog("URL缓存手动入库")
  @PutMapping("/persist")
  public ApiResponse<ResPersistResultVO> persistCache() {
    return ApiResponse.success(this.resUrlStatisticsHandler.manualStatistics());
  }

  /**
   * 获取URL资源入库状态
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResPersistenceStatus>
   * URL资源入库状态
   *
   * @author spike.wang
   * @date 2024/3/25 14:19
   */
  @ApiLog("获取URL资源入库状态")
  @GetMapping("/persistenceStatus")
  public ApiResponse<ResPersistenceStatus> getPersistenceStatus() {
    return ApiResponse.success(this.resUrlStatisticsHandler.getResStatisticsStatus());
  }

  /**
   * 获取URL资源ai解读业务数据标签下拉框集合
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   *
   * @author zhen.li
   * @date 2024/5/13 10:36
   */
  @ApiLog("获取URL资源ai解读业务数据标签下拉框集合")
  @PostMapping("/select/aiInInterpretationBusinessData")
  public ApiResponse<ArrayList<String>> aiInInterpretationBusinessDataSelect(@RequestBody ResUrlQuery query){
    return ApiResponse.success(resUrlService.aiInInterpretationBusinessDataSelect(query));
  }

  /**
   * 获取URL资源ai解读业务类型下拉框集合
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   *
   * @author zhen.li
   * @date 2024/5/13 10:37
   */
  @ApiLog("获取URL资源ai解读业务类型下拉框集合")
  @PostMapping("/select/aiInterpretationBusinessType")
  public ApiResponse<ArrayList<String>> aiInterpretationBusinessTypeSelect(@RequestBody ResUrlQuery query){
    return ApiResponse.success(resUrlService.aiInterpretationBusinessTypeSelect(query));
  }

}

