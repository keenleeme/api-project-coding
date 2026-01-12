package com.dbappsecurity.aas.module.policy.behavior.controller;


import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.module.api.type.mark.service.ApiTypeMarkConfHandler;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorDelDTO;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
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

import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorQuery;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorBO;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyBehaviorService;

import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.common.ApiResponse;


/**
 * 行为风险策略表 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/12/21 17:11:00
 */
@RestController
@RequestMapping("/api/policyBehavior")
public class PolicyBehaviorController {

  /**
   * 行为风险策略表 服务
   */
  private final PolicyBehaviorService policyBehaviorService;

  public PolicyBehaviorController(PolicyBehaviorService policyBehaviorService) {
    this.policyBehaviorService = policyBehaviorService;
  }

  /**
   * 新增行为风险策略表
   *
   * @param policyBehavior 新增行为风险策略表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior>
   *
   * @author stream.shen
   * @date 2022/12/21 17:11:00
   */
  @ApiLog("新增行为风险策略表")
  @PostMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, ApiTypeMarkConfHandler.class})
  public ApiResponse<PolicyBehaviorBO> addPolicyBehavior(
      @RequestBody @Validated(CreateGroup.class) PolicyBehaviorBO policyBehavior) {
    return ApiResponse.success(policyBehaviorService.addPolicyBehavior(policyBehavior));
  }

  /**
   * 修改行为风险策略表
   *
   * @param policyBehavior 修改行为风险策略表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior>
   *
   * @author stream.shen
   * @date 2022/12/21 17:11:00
   */
  @ApiLog("修改行为风险策略表")
  @PutMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, ApiTypeMarkConfHandler.class})
  public ApiResponse<PolicyBehaviorBO> updatePolicyBehavior(
      @RequestBody @Validated(UpdateGroup.class) PolicyBehaviorBO policyBehavior) {
    return ApiResponse.success(policyBehaviorService.updatePolicyBehavior(policyBehavior));
  }

  /**
   * 查询行为风险策略表列表
   *
   * @param policyBehavior 行为风险策略表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < * *
      * com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO>>
   *
   * @author stream.shen
   * @date 2022/12/21 17:11:00
   */
  @ApiLog("查询行为风险策略表列表")
  @PostMapping("/query")
  public ApiResponse<Pages<PolicyBehaviorVO>> getPolicyBehaviorPages(
      @RequestBody @Validated PolicyBehaviorQuery policyBehavior) {
    return ApiResponse.success(policyBehaviorService.getPolicyBehaviorPages(policyBehavior));
  }

  /**
   * 获取单个行为风险策略表
   *
   * @param policyBehaviorId 行为风险策略表ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO>
   *
   * @author stream.shen
   * @date 2022/12/21 17:11:00
   */
  @ApiLog("获取单个行为风险策略表")
  @GetMapping("/{policyBehaviorId}")
  public ApiResponse<PolicyBehaviorVO> getPolicyBehavior(@PathVariable Long policyBehaviorId) {
    return ApiResponse.success(policyBehaviorService.getPolicyBehavior(policyBehaviorId));
  }

  /**
   * 删除行为风险策略表
   *
   * @param dto 行为风险策略表ID，多个ID之间用逗号(,)间隔
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < * *
      * com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO>>
   *
   * @author stream.shen
   * @date 2022/12/21 17:11:00
   */
  @ApiLog("删除行为风险策略表")
  @DeleteMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, ApiTypeMarkConfHandler.class})
  public ApiResponse<ArrayList<PolicyBehaviorVO>> delete(@RequestBody PolicyBehaviorDelDTO dto) {
    return ApiResponse.success(policyBehaviorService.delete(dto.getPolicyBehaviorId()));
  }

  /**
   * 批量修改行为风险策略状态
   *
   * @param policyBehavior 行为风险策略表批量修改状态对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2022/12/22 12:45
  */
  @ApiLog("批量修改行为风险策略状态")
  @PutMapping("/batchEditStatus")
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, ApiTypeMarkConfHandler.class})
  public ApiResponse<ArrayList<String>> batchEditStatus(@RequestBody @Validated(BatchEditGroup.class)PolicyBehaviorBO policyBehavior){
    return ApiResponse.success(policyBehaviorService.batchEditStatus(policyBehavior));
  }

}

