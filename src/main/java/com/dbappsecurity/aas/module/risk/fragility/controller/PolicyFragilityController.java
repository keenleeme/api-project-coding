package com.dbappsecurity.aas.module.risk.fragility.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.api.type.mark.service.ApiTypeMarkConfHandler;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityBO;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityDelDTO;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityQuery;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityStatusUpdateBO;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.dbappsecurity.aas.module.risk.fragility.service.PolicyFragilityService;

import java.util.ArrayList;

/**
 * 脆弱性策略配置 前端控制器
 *
 * @author zhen.li
 * @createTime 2022/12/08 14:07:00
 */
@RestController
@RequestMapping("/api/fragilityPolicy")
public class PolicyFragilityController {

  /**
   * 脆弱性策略配置 服务
   */
  private final PolicyFragilityService policyFragilityService;

  public PolicyFragilityController(PolicyFragilityService policyFragilityService) {
    this.policyFragilityService = policyFragilityService;
  }

  /**
   * 获取脆弱性风险策略列表
   *
   * @param query 脆弱性风险策略查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages < PolicyFragilityVO>>
   * @author zhen.li
   * @date 2022/12/14 10:44
   */
  @ApiLog("获取脆弱性风险策略列表")
  @PostMapping("/query")
  public ApiResponse<Pages<PolicyFragilityVO>> getPolicyFragilityList(@RequestBody @Validated PolicyFragilityQuery query) {
    return ApiResponse.success(policyFragilityService.getPolicyFragilityList(query));
  }

  /**
   * 获取脆弱性风险策略详情
   *
   * @param policyFragilityId 脆弱性风险策略ID
   * @return com.dbappsecurity.aas.common.ApiResponse<PolicyFragilityVO>
   * @author zhen.li
   * @date 2022/12/14 11:07
   */
  @ApiLog("获取脆弱性风险策略详情")
  @GetMapping("/{policyFragilityId}")
  public ApiResponse<PolicyFragilityVO> getPolicyFragilityById(@PathVariable String policyFragilityId) {
    return ApiResponse.success(policyFragilityService.getPolicyFragilityById(policyFragilityId));
  }

  /**
   * 新增脆弱性风险策略
   *
   * @param policyFragilityBO 脆弱性风险策略业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<PolicyFragilityVO>
   * @author zhen.li
   * @date 2022/12/14 14:09
   */
  @ApiLog("新增脆弱性风险策略")
  @PostMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, ApiTypeMarkConfHandler.class})
  public ApiResponse<PolicyFragilityVO> createPolicyFragility(@RequestBody @Validated(CreateGroup.class) PolicyFragilityBO policyFragilityBO) {
    return ApiResponse.success(policyFragilityService.createPolicyFragility(policyFragilityBO));
  }

  /**
   * 修改脆弱性风险策略
   *
   * @param policyFragilityBO 脆弱性风险策略业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<PolicyFragilityVO>
   * @author zhen.li
   * @date 2022/12/14 14:23
   */
  @ApiLog("修改脆弱性风险策略")
  @PutMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, ApiTypeMarkConfHandler.class})
  public ApiResponse<PolicyFragilityVO> updatePolicyFragility(@RequestBody @Validated(UpdateGroup.class) PolicyFragilityBO policyFragilityBO) {
    return ApiResponse.success(policyFragilityService.updatePolicyFragility(policyFragilityBO));
  }

  /**
   * 修改脆弱性风险策略启停用状态
   *
   * @param statusUpdateBO 脆弱性风险策略状态更新业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < PolicyFragilityVO>>
   * @author zhen.li
   * @date 2022/12/14 15:34
   */
  @ApiLog("修改脆弱性风险策略启停用状态")
  @PutMapping("/status")
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, ApiTypeMarkConfHandler.class})
  public ApiResponse<ArrayList<PolicyFragilityVO>> updatePolicyFragilityStatus(@RequestBody @Validated PolicyFragilityStatusUpdateBO statusUpdateBO) {
    return ApiResponse.success(policyFragilityService.updatePolicyFragilityStatus(statusUpdateBO));
  }

  /**
   * 删除脆弱性风险策略
   *
   * @param dto 脆弱性风险策略ID
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO>>
   * @author zhen.li
   * @date 2022/12/14 16:27
   */
  @ApiLog("删除脆弱性风险策略")
  @DeleteMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, ApiTypeMarkConfHandler.class})
  public ApiResponse<ArrayList<PolicyFragilityVO>> deletePolicyFragility(@RequestBody @Validated PolicyFragilityDelDTO dto) {
    return ApiResponse.success(policyFragilityService.deletePolicyFragility(dto.getPolicyFragilityId()));
  }

  /**
   * 导入脆弱性风险策略
   *
   * @param fileUploadDTO	文件上传接口通用入参
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO>>
   *
   * @author zhen.li
   * @date 2023/6/20 11:13
  */
  @ApiLog("导入脆弱性风险策略")
  @PutMapping(value = "/import")
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, ApiTypeMarkConfHandler.class})
  public ApiResponse<ArrayList<PolicyFragilityVO>> importRiskFragilityUpgradeRule(@RequestBody @Validated FileUploadDTO fileUploadDTO) {
    return ApiResponse.success(policyFragilityService.importRiskFragilityUpgradeRule(fileUploadDTO));
  }

}

