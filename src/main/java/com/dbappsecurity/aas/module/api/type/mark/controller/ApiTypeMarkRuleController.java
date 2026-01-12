package com.dbappsecurity.aas.module.api.type.mark.controller;


import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule;
import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRuleDelDTO;
import com.dbappsecurity.aas.module.api.type.mark.service.ApiTypeMarkConfHandler;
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

import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRuleQuery;
import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRuleBO;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.api.type.mark.service.ApiTypeMarkRuleService;

import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.common.ApiResponse;


/**
 * API类型打标规则 前端控制器
 *
 * @author stream.shen
 * @createTime 2024/01/11 10:47:00
 */
@RestController
@RequestMapping("/api/apiTypeMarkRule")
public class ApiTypeMarkRuleController {

  /**
   * API类型打标规则 服务
   */
  private final ApiTypeMarkRuleService apiTypeMarkRuleService;

  public ApiTypeMarkRuleController(ApiTypeMarkRuleService apiTypeMarkRuleService) {
    this.apiTypeMarkRuleService = apiTypeMarkRuleService;
  }

  /**
   * 新增API类型打标规则
   *
   * @param apiTypeMarkRule 新增API类型打标规则实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule>
   *
   * @author stream.shen
   * @date 2024/01/11 10:47:00
   */
  @ApiLog("新增API类型打标规则")
  @ReturningAdviceKafka(handler = {ApiTypeMarkConfHandler.class})
  @PostMapping
  public ApiResponse<ApiTypeMarkRuleBO> addApiTypeMarkRule(
      @RequestBody @Validated(CreateGroup.class) ApiTypeMarkRuleBO apiTypeMarkRule) {
    return ApiResponse.success(apiTypeMarkRuleService.addApiTypeMarkRule(apiTypeMarkRule));
  }

  /**
   * 修改API类型打标规则
   *
   * @param apiTypeMarkRule 修改API类型打标规则实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule>
   *
   * @author stream.shen
   * @date 2024/01/11 10:47:00
   */
  @ApiLog("修改API类型打标规则")
  @ReturningAdviceKafka(handler = {ApiTypeMarkConfHandler.class})
  @PutMapping
  public ApiResponse<ApiTypeMarkRuleBO> updateApiTypeMarkRule(
      @RequestBody @Validated(UpdateGroup.class) ApiTypeMarkRuleBO apiTypeMarkRule) {
    return ApiResponse.success(apiTypeMarkRuleService.updateApiTypeMarkRule(apiTypeMarkRule));
  }

  /**
   * 查询API类型打标规则列表
   *
   * @param apiTypeMarkRule API类型打标规则查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule>>
   *
   * @author stream.shen
   * @date 2024/01/11 10:47:00
   */
  @ApiLog("查询API类型打标规则列表")
  @PostMapping("/list")
  public ApiResponse<Pages<ApiTypeMarkRule>> getApiTypeMarkRulePages(
      @RequestBody @Validated ApiTypeMarkRuleQuery apiTypeMarkRule) {
    return ApiResponse.success(apiTypeMarkRuleService.getApiTypeMarkRulePages(apiTypeMarkRule));
  }

  /**
   * 获取单个API类型打标规则
   *
   * @param apiTypeMarkRuleId API类型打标规则ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule>
   *
   * @author stream.shen
   * @date 2024/01/11 10:47:00
   */
  @ApiLog("获取单个API类型打标规则")
  @GetMapping("/{apiTypeMarkRuleId}")
  public ApiResponse<ApiTypeMarkRule> getApiTypeMarkRule(@PathVariable Long apiTypeMarkRuleId) {
    return ApiResponse.success(apiTypeMarkRuleService.getApiTypeMarkRule(apiTypeMarkRuleId));
  }

  /**
   * 删除API类型打标规则
   *
   * @param dto apiTypeMarkRuleId API类型打标规则主键ID集合
   * @param dto isClearHistoryApiTypeMark 清理历史API类型打标数据标识：0否 1是
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule>>
   *
   * @author stream.shen
   * @date 2024/01/11 10:47:00
   */
  @ApiLog("删除API类型打标规则")
  @ReturningAdviceKafka(handler = {ApiTypeMarkConfHandler.class})
  @DeleteMapping
  public ApiResponse<ArrayList<ApiTypeMarkRule>> delete(@RequestBody ApiTypeMarkRuleDelDTO dto) {
    return ApiResponse.success(apiTypeMarkRuleService.delete(dto.getApiTypeMarkRuleId(), dto.getIsClearHistoryApiTypeMark()));
  }

  /**
   * 批量修改API类型打标规则状态
   *
   * @param apiTypeMarkRuleBO	API类型打标规则 业务bean对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2024/1/11 19:18
  */
  @ApiLog("批量修改API类型打标规则状态")
  @ReturningAdviceKafka(handler = {ApiTypeMarkConfHandler.class})
  @PutMapping("/batchHandleStatus")
  public ApiResponse<ArrayList<String>> batchHandle(@RequestBody ApiTypeMarkRuleBO apiTypeMarkRuleBO){
    return ApiResponse.success(apiTypeMarkRuleService.batchHandle(apiTypeMarkRuleBO));
  }

  /**
   * API类型打标规则下拉框数据查询
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule>>
   * @throws
   * @author stream.shen
   * @date 2024/1/19 13:43
  */
  @ApiLog("API类型打标规则下拉框数据查询")
  @PostMapping("/select")
  public ApiResponse<ArrayList<ApiTypeMarkRule>> select(@RequestBody ApiTypeMarkRuleBO apiTypeMarkRuleBO){
    return ApiResponse.success(apiTypeMarkRuleService.select(apiTypeMarkRuleBO));
  }

}

