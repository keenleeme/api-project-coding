package com.dbappsecurity.aas.module.resources.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.resources.service.ResApiMergePolicyService;

/**
 * API自动合并策略配置表 前端控制器
 *
 * @author zhen.li
 * @createTime 2023/07/03 09:45:00
 */
@RestController
@RequestMapping("/api/resApiMergePolicy")
public class ResApiMergePolicyController {

  /**
   * API自动合并策略配置表 服务
   */
  private final ResApiMergePolicyService resApiMergePolicyService;

  public ResApiMergePolicyController(ResApiMergePolicyService resApiMergePolicyService) {
    this.resApiMergePolicyService = resApiMergePolicyService;
  }

  @ApiLog("API参数分段策略匹配测试接口")
  @GetMapping("/policyMatch")
  public ApiResponse policyMatch(@RequestParam String pathSegment) {
    return ApiResponse.success(resApiMergePolicyService.getApiPathSegmentMatchResult(pathSegment));
  }

}

