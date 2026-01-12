package com.dbappsecurity.aas.module.dispatch.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.dispatch.entity.AllAccountPickConfigsVO;
import com.dbappsecurity.aas.module.dispatch.entity.AllPolicyVO;
import com.dbappsecurity.aas.module.dispatch.entity.AppNameFindConfigVO;
import com.dbappsecurity.aas.module.dispatch.entity.LlmAuditVO;
import com.dbappsecurity.aas.module.dispatch.service.DispatchService;
import java.util.HashMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dispatch 前端控制器
 *
 * @author stream.shen
 * @ClassName DispatchController.java
 * @createTime 2022/4/24 10:18:00
 */
@RestController
@RequestMapping("/api/dispatch")
public class DispatchController {

  private final DispatchService dispatchService;

  public DispatchController(DispatchService dispatchService) {
    this.dispatchService = dispatchService;
  }

  /**
   * 获取所有策略配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dispatch.entity.AllPolicyVO>
   *
   * @author stream.shen
   * @date 2022/12/30 17:09
   */
  @ApiLog("获取所有策略配置")
  @GetMapping("/policy")
  public ApiResponse<AllPolicyVO> listAllPoliciesAndRules() {
    return ApiResponse.success(dispatchService.listAllPoliciesAndRules());
  }

  /**
   * 获取全部启用的过滤规则
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <
      * com.dbappsecurity.aas.module.dispatch.entity.AllFilterRulesVO>>
   *
   * @author zhen.li
   * @date 2022/9/3 9:37
   */
  @ApiLog("获取全部启用的过滤规则")
  @GetMapping("/filterRule")
  public ApiResponse<HashMap<String, Object>> listAllFilterRules() {
    return ApiResponse.success(dispatchService.listAllFilterRules());
  }

  /**
   * 查询所有账号提取配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dispatch.entity.AllAccountPickConfigsVO>
   *
   * @author zhen.li
   * @date 2022/9/6 10:20
   */
  @ApiLog("查询所有账号提取配置")
  @GetMapping("/accountPick")
  public ApiResponse<AllAccountPickConfigsVO> listAllAccountPickConfigs() {
    return ApiResponse.success(dispatchService.listAllAccountPickConfigs());
  }

  /**
   * 查询所有API划分策略
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.HashMap < java.lang.String, java.lang.Object>>
   *
   * @author stream.shen
   * @date 2022/12/20 16:54
   */
  @ApiLog("查询所有API划分策略")
  @GetMapping("/apiDivision")
  public ApiResponse<HashMap<String, Object>> listAllApiDivisionPolicies() {
    return ApiResponse.success(dispatchService.listAllApiDivisionPolicies());
  }

  /**
   * 查询所有ip nat策略
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.HashMap < java.lang.String, java.lang.Object>>
   *
   * @author stream.shen
   * @date 2023/3/30 14:48
   */
  @ApiLog("查询所有ip nat策略")
  @GetMapping("/ipNat")
  public ApiResponse<HashMap<String, Object>> listAllIpNatPolicies() {
    return ApiResponse.success(dispatchService.listAllIpNatPolicies());
  }

  /**
   * 查询所有ssl策略
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.HashMap < java.lang.String, java.lang.Object>>
   *
   * @author stream.shen
   * @date 2023/3/31 16:36
   */
  @ApiLog("查询所有ssl策略")
  @GetMapping("/sslCert")
  public ApiResponse<HashMap<String, Object>> listAllSslCertPolicies() {
    return ApiResponse.success(dispatchService.listAllSslCertPolicies());
  }

  /**
   * 查询所有API类型打标规则
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.HashMap < java.lang.String, java.lang.Object>>
   *
   * @author stream.shen
   * @date 2024/1/11 15:22
   */
  @ApiLog("查询所有API类型打标规则")
  @GetMapping("/apiTypeMarkRule")
  public ApiResponse<HashMap<String, Object>> listAllApiTypeMarkRules() {
    return ApiResponse.success(dispatchService.listAllApiTypeMarkRules());
  }

  /**
   * 查询应用名称自动提取配置
   *
   * @param
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dispatch.entity.AppNameFindConfigVO>
   * @throws
   * @author stream.shen
   * @date 2024/2/26 16:13
  */
  @ApiLog("查询应用名称自动提取配置")
  @GetMapping("/appNameFindConfig")
  public ApiResponse<AppNameFindConfigVO> appNameFindConfig(){
    return ApiResponse.success(dispatchService.appNameFindConfig());
  }

  /**
   * 下发大模型配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dispatch.entity.LlmAuditListVO>
   * @author system
   * @date 2024/12/22
   */
  @ApiLog("下发大模型配置")
  @GetMapping("/llmAuditConfig")
  public ApiResponse<LlmAuditVO> getLlmAuditConfig() {
    return ApiResponse.success(dispatchService.getLlmAuditConfig());
  }

}
