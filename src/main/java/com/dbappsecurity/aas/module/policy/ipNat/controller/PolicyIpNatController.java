package com.dbappsecurity.aas.module.policy.ipNat.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNat;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatBO;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatConfig;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatDelDTO;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatPriorityBO;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatQuery;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatVO;
import com.dbappsecurity.aas.module.policy.ipNat.service.IpNatConfHandler;
import com.dbappsecurity.aas.module.policy.ipNat.service.PolicyIpNatService;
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
 * ip nat 策略配置表 前端控制器
 *
 * @author stream.shen
 * @createTime 2023/03/29 17:33:00
 */
@RestController
@RequestMapping("/api/policyIpNat")
public class PolicyIpNatController {

  /**
   * ip nat 策略配置表 服务
   */
  private final PolicyIpNatService policyIpNatService;

  public PolicyIpNatController(PolicyIpNatService policyIpNatService) {
    this.policyIpNatService = policyIpNatService;
  }

  /**
   * 新增ip nat 策略配置表
   *
   * @param policyIpNat 新增ip nat 策略配置表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNat>
   *
   * @author stream.shen
   * @date 2023/03/29 17:33:00
   */
  @ApiLog("新增ip nat策略配置表")
  @PostMapping
  @ReturningAdviceKafka(handler = {IpNatConfHandler.class})
  public ApiResponse<PolicyIpNatBO> addPolicyIpNat(
      @RequestBody @Validated(CreateGroup.class) PolicyIpNatBO policyIpNat) {
    return ApiResponse.success(policyIpNatService.addPolicyIpNat(policyIpNat));
  }

  /**
   * 修改ip nat策略配置表
   *
   * @param policyIpNat 修改ip nat 策略配置表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNat>
   *
   * @author stream.shen
   * @date 2023/03/29 17:33:00
   */
  @ApiLog("修改ip nat策略配置表")
  @PutMapping
  @ReturningAdviceKafka(handler = {IpNatConfHandler.class})
  public ApiResponse<PolicyIpNatBO> updatePolicyIpNat(
      @RequestBody @Validated(UpdateGroup.class) PolicyIpNatBO policyIpNat) {
    return ApiResponse.success(policyIpNatService.updatePolicyIpNat(policyIpNat));
  }

  /**
   * 查询ip nat 策略配置表列表
   *
   * @param policyIpNat ip nat 策略配置表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages <
      * com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatVO>>
   *
   * @author stream.shen
   * @date 2023/03/29 17:33:00
   */
  @ApiLog("查询ip nat策略配置表列表")
  @PostMapping("/query")
  public ApiResponse<Pages<PolicyIpNatVO>> getPolicyIpNatPages(@RequestBody @Validated PolicyIpNatQuery policyIpNat) {
    return ApiResponse.success(policyIpNatService.getPolicyIpNatPages(policyIpNat));
  }

  /**
   * 获取单个ip nat 策略配置表
   *
   * @param policyIpNatId ip nat 策略配置表ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatVO>
   *
   * @author stream.shen
   * @date 2023/03/29 17:33:00
   */
  @ApiLog("获取单个ip nat策略配置表")
  @GetMapping("/{policyIpNatId}")
  public ApiResponse<PolicyIpNatVO> getPolicyIpNat(@PathVariable Long policyIpNatId) {
    return ApiResponse.success(policyIpNatService.getPolicyIpNat(policyIpNatId));
  }

  /**
   * 删除ip nat 策略配置表
   *
   * @param dto ip nat 策略配置表ID，多个ID之间用逗号(,)间隔
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <
      * com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatVO>>
   *
   * @author stream.shen
   * @date 2023/03/29 17:33:00
   */
  @ApiLog("删除ip nat策略配置表")
  @DeleteMapping
  @ReturningAdviceKafka(handler = {IpNatConfHandler.class})
  public ApiResponse<ArrayList<PolicyIpNatVO>> delete(@RequestBody PolicyIpNatDelDTO dto) {
    return ApiResponse.success(policyIpNatService.delete(dto.getPolicyIpNatId()));
  }

  /**
   * 批量修改ip nat策略配置状态
   *
   * @param policyIpNatBO ip nat策略配置表批量修改状态对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < java.lang.String>>
   *
   * @author stream.shen
   * @date 2023/3/29 19:15
   */
  @ApiLog("批量修改ip nat策略配置状态")
  @PutMapping("/batchEditStatus")
  @ReturningAdviceKafka(handler = {IpNatConfHandler.class})
  public ApiResponse<ArrayList<String>> batchEditStatus(
      @RequestBody @Validated(BatchEditGroup.class) PolicyIpNatBO policyIpNatBO) {
    return ApiResponse.success(policyIpNatService.batchEditStatus(policyIpNatBO));
  }

  /**
   * 修改ip nat策略配置优先级
   *
   * @param policyIpNatPriorityBO ip nat策略优先级更改实体类
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNat>
   *
   * @author stream.shen
   * @date 2023/3/29 19:53
   */
  @ApiLog("修改ip nat策略配置优先级")
  @PutMapping("/priority")
  @ReturningAdviceKafka(handler = {IpNatConfHandler.class})
  public ApiResponse<PolicyIpNat> updatePolicyIpNatPriority(
      @RequestBody @Validated PolicyIpNatPriorityBO policyIpNatPriorityBO) {
    return ApiResponse.success(policyIpNatService.updatePolicyIpNatPriority(policyIpNatPriorityBO));
  }

  /**
   * 修改ip nat策略系统配置
   *
   * @param policyIpNatConfig
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatConfig>
   * @throws
   * @author stream.shen
   * @date 2023/3/30 9:59
  */
  @ApiLog("修改ip nat策略系统配置")
  @PutMapping("/config")
  @ReturningAdviceKafka(handler = {IpNatConfHandler.class})
  public ApiResponse<PolicyIpNatConfig> updateIpNatConfig(@RequestBody PolicyIpNatConfig policyIpNatConfig) {
    return ApiResponse.success(policyIpNatService.updateIpNatConfig(policyIpNatConfig));
  }

  /**
   * 查询ip nat策略系统配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatConfig>
   * @throws
   * @author stream.shen
   * @date 2023/3/30 9:59
  */
  @ApiLog("查询ip nat策略系统配置")
  @GetMapping("/config")
  public ApiResponse<PolicyIpNatConfig> getPolicyIpNatConfig() {
    return ApiResponse.success(policyIpNatService.getPolicyIpNatConfig());
  }

}

