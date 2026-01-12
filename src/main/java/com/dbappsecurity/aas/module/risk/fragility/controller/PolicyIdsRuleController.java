package com.dbappsecurity.aas.module.risk.fragility.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIdsRuleStatusUpdateBO;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIdsRuleVO;
import com.dbappsecurity.aas.module.risk.fragility.service.PolicyFragilityService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.dbappsecurity.aas.module.risk.fragility.service.PolicyIdsRuleService;

import java.util.ArrayList;

/**
 *
 *  ids规则Controller
 * @author lion.li

 * @createTime 2023/07/03 14:07:00
 */
@RestController
@RequestMapping("/api/policyIdsRule")
public class PolicyIdsRuleController {

  private final PolicyIdsRuleService policyIdsRuleService;

  /**
   * 脆弱性策略配置 服务
   */
  private final PolicyFragilityService policyFragilityService;

  public PolicyIdsRuleController(PolicyIdsRuleService policyIdsRuleService, PolicyFragilityService policyFragilityService) {
    this.policyIdsRuleService = policyIdsRuleService;
    this.policyFragilityService = policyFragilityService;
  }

  @ApiLog("根据tagId查询所有ids规则列表")
  @GetMapping("/getPolicyIdsRuleListByTagId/{idsTagId}")
  public ApiResponse<ArrayList<PolicyIdsRuleVO>> getPolicyIdsRuleListByTagId(@PathVariable Integer idsTagId) {
    return ApiResponse.success(policyIdsRuleService.getPolicyIdsRuleListByTagId(idsTagId));
  }
  @ApiLog("根据风险id查询所有ids规则列表")
  @GetMapping("/getPolicyIdsRuleListByPolicyFragilityId/{policyFragilityId}")
  public ApiResponse<ArrayList<PolicyIdsRuleVO>> getPolicyIdsRuleListByPolicyFragilityId(@PathVariable String policyFragilityId) {
    return ApiResponse.success(policyFragilityService.getPolicyIdsRuleListByPolicyFragilityId(policyFragilityId));
  }
  /**
   * 修改启停用状态
   * @param statusUpdateBO 状态修改实体
   * @return ApiResponse<ArrayList<PolicyIdsRuleVO>>
   */
  @ApiLog("修改启停用状态")
  @PutMapping("/status")
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  public ApiResponse<ArrayList<PolicyIdsRuleVO>> updatePolicyFragilityStatus(@RequestBody @Validated PolicyIdsRuleStatusUpdateBO statusUpdateBO) {
    return ApiResponse.success(policyIdsRuleService.updatePolicyIdsRuleStatus(statusUpdateBO));
  }

  /**
   * 重新加载配置文件
   * @return ApiResponse<String>
   */
  @ApiLog("加载状态")
  @PutMapping("/loadIdsRule")
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  public ApiResponse<String> loadIdsRule()  {
    try {
      if (policyIdsRuleService.checkIdsRuleFile()){
        policyIdsRuleService.loadIdsRule();
      }
    } catch (Exception e) {
      return ApiResponse.success("加载ids规则文件失败: "+e);
    }
    return ApiResponse.success("加载成功");
  }

  @ApiLog("修改启停用状态")
  @PutMapping("/savePolicyIdsRuleStatus")
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  public ApiResponse<String> savePolicyIdsRuleStatus(@RequestParam Integer idsTagId,@RequestParam String ruleId) {
    policyIdsRuleService.savePolicyIdsRuleStatus(idsTagId,ruleId);
    return ApiResponse.success("success");
  }
}

