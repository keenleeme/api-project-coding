package com.dbappsecurity.aas.module.policy.apiDivision.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionBO;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionDelDTO;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionQuery;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionVO;
import com.dbappsecurity.aas.module.policy.apiDivision.service.ApiDivisionConfHandler;
import com.dbappsecurity.aas.module.policy.apiDivision.service.PolicyApiDivisionService;
import java.util.ArrayList;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * API划分策略表 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/12/20 14:18:00
 */
@RestController
@RequestMapping("/api/policyApiDivision")
public class PolicyApiDivisionController {

  /**
   * API划分策略表 服务
   */
  private final PolicyApiDivisionService policyApiDivisionService;

  public PolicyApiDivisionController(PolicyApiDivisionService policyApiDivisionService) {
    this.policyApiDivisionService = policyApiDivisionService;
  }

  /**
   * 新增API划分策略表
   *
   * @param policyApiDivision 新增API划分策略表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivision>
   *
   * @author stream.shen
   * @date 2022/12/20 14:18:00
   */
  @ApiLog("新增API划分策略表")
  @PostMapping
  @ReturningAdviceKafka(handler = {ApiDivisionConfHandler.class})
  public ApiResponse<PolicyApiDivisionBO> addPolicyApiDivision(
      @RequestBody @Validated(CreateGroup.class) PolicyApiDivisionBO policyApiDivision) {
    return ApiResponse.success(policyApiDivisionService.addPolicyApiDivision(policyApiDivision));
  }

  /**
   * 修改API划分策略表
   *
   * @param policyApiDivision 修改API划分策略表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivision>
   *
   * @author stream.shen
   * @date 2022/12/20 14:18:00
   */
  @ApiLog("修改API划分策略表")
  @PutMapping
  @ReturningAdviceKafka(handler = {ApiDivisionConfHandler.class})
  public ApiResponse<PolicyApiDivisionBO> updatePolicyApiDivision(
      @RequestBody @Validated(UpdateGroup.class) PolicyApiDivisionBO policyApiDivision) {
    return ApiResponse.success(policyApiDivisionService.updatePolicyApiDivision(policyApiDivision));
  }

  /**
   * 查询API划分策略表列表
   *
   * @param policyApiDivision API划分策略表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < *
      * com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionVO>>
   *
   * @author stream.shen
   * @date 2022/12/20 14:18:00
   */
  @ApiLog("查询API划分策略表列表")
  @PostMapping("/query")
  public ApiResponse<Pages<PolicyApiDivisionVO>> getPolicyApiDivisionPages(
      @RequestBody @Validated PolicyApiDivisionQuery policyApiDivision) {
    return ApiResponse.success(policyApiDivisionService.getPolicyApiDivisionPages(policyApiDivision));
  }

  /**
   * 获取单个API划分策略表
   *
   * @param policyApiDivisionId API划分策略表ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionVO>
   *
   * @author stream.shen
   * @date 2022/12/20 14:18:00
   */
  @ApiLog("获取单个API划分策略表")
  @GetMapping("/{policyApiDivisionId}")
  public ApiResponse<PolicyApiDivisionVO> getPolicyApiDivision(@PathVariable Long policyApiDivisionId) {
    return ApiResponse.success(policyApiDivisionService.getPolicyApiDivision(policyApiDivisionId));
  }

  /**
   * 删除API划分策略表
   *
   * @param dto API划分策略表ID，多个ID之间用逗号(,)间隔
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < *
      * com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionVO>>
   *
   * @author stream.shen
   * @date 2022/12/20 14:18:00
   */
  @ApiLog("删除API划分策略表")
  @DeleteMapping
  @ReturningAdviceKafka(handler = {ApiDivisionConfHandler.class})
  public ApiResponse<ArrayList<PolicyApiDivisionVO>> delete(@RequestBody PolicyApiDivisionDelDTO dto) {
    return ApiResponse.success(policyApiDivisionService.delete(dto.getPolicyApiDivisionId()));
  }

  /**
   * 批量修改API划分策略状态
   *
   * @param policyApiDivision api划分策略业务对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < java.lang.String>>
   *
   * @author stream.shen
   * @date 2022/12/20 15:09
   */
  @ApiLog("批量修改API划分策略状态")
  @PutMapping("batchEditStatus")
  @ReturningAdviceKafka(handler = {ApiDivisionConfHandler.class})
  public ApiResponse<ArrayList<String>> batchEditStatus(
      @RequestBody @Validated(BatchEditGroup.class) PolicyApiDivisionBO policyApiDivision) {
    return ApiResponse.success(policyApiDivisionService.batchEditStatus(policyApiDivision));
  }

}

