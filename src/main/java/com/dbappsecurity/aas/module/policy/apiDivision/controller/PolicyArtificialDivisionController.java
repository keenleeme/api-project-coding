package com.dbappsecurity.aas.module.policy.apiDivision.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionDelDTO;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionQuery;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionTypeAggVO;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionVO;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.policy.apiDivision.service.PolicyArtificialDivisionService;

/**
 * 人工划分策略表 前端控制器
 *
 * @author zhen.li
 * @createTime 2024/01/11 10:34:00
 */
@RestController
@RequestMapping("/api/policyArtificialDivision")
public class PolicyArtificialDivisionController {

  /**
   * 人工划分策略表 服务
   */
  private final PolicyArtificialDivisionService policyArtificialDivisionService;

  public PolicyArtificialDivisionController(PolicyArtificialDivisionService policyArtificialDivisionService) {
    this.policyArtificialDivisionService = policyArtificialDivisionService;
  }

  /**
   * 获取人工划分策略列表
   *
   * @param query	人工划分策略查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages<PolicyArtificialDivisionVO>>
   * @author zhen.li
   * @date 2024/1/11 13:53
  */
  @ApiLog("获取人工划分策略列表")
  @PostMapping("/query")
  public ApiResponse<Pages<PolicyArtificialDivisionVO>> getPolicyArtificialDivisionPages(@RequestBody PolicyArtificialDivisionQuery query) {
    return ApiResponse.success(policyArtificialDivisionService.getPolicyArtificialDivisionPages(query));
  }

  /**
   * 删除人工划分策略
   *
   * @param dto 人工划分策略ID
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<PolicyArtificialDivisionVO>>
   * @author zhen.li
   * @date 2024/1/11 19:47
  */
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class})
  @ApiLog("删除人工划分策略")
  @DeleteMapping
  public ApiResponse<ArrayList<PolicyArtificialDivisionVO>> deletePolicyArtificialDivision(@RequestBody @Validated PolicyArtificialDivisionDelDTO dto) {
    return ApiResponse.success(policyArtificialDivisionService.deletePolicyArtificialDivision(dto.getPolicyArtificialDivisionId()));
  }

  /**
   * 获取人工划分策略资源类型聚合
   *
   * @param query	人工划分策略查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<PolicyArtificialDivisionTypeAggVO>>
   * @author zhen.li
   * @date 2024/1/22 10:43
  */
  @ApiLog("获取人工划分策略资源类型聚合")
  @PostMapping("/aggregation/resourceType")
  public ApiResponse<ArrayList<PolicyArtificialDivisionTypeAggVO>> getPolicyArtificialDivisionTypeAgg(
      @RequestBody PolicyArtificialDivisionQuery query) {
    return ApiResponse.success(policyArtificialDivisionService.getPolicyArtificialDivisionTypeAgg(query));
  }

}

