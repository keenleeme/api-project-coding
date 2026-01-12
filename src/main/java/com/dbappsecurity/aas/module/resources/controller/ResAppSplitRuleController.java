package com.dbappsecurity.aas.module.resources.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRuleDto;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRuleResultVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.resources.service.ResAppSplitRuleService;

/**
 *
 *  应用拆分规则前端控制器
 *
 *
 * @author stream.shen
 * @createTime 2025/07/07 10:07:00
 */
@RestController
@RequestMapping("/api/app/splitRule")
public class ResAppSplitRuleController {

  private final ResAppSplitRuleService resAppSplitRuleService;

  public ResAppSplitRuleController(ResAppSplitRuleService resAppSplitRuleService) {
    this.resAppSplitRuleService = resAppSplitRuleService;
  }

  /**
   * 修改应用拆分规则
   *
   * @param resAppSplitRuleDto	应用拆分规则前端传输类
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResAppSplitRuleResultVO>
   * @throws
   * @author stream.shen
   * @date 2025/7/7 14:07
  */
  @ApiLog("修改应用拆分规则")
  @PostMapping
  public ApiResponse<ResAppSplitRuleResultVO> updateResAppSplitRule(@RequestBody @Validated ResAppSplitRuleDto resAppSplitRuleDto){
    return ApiResponse.success(this.resAppSplitRuleService.updateResAppSplitRule(resAppSplitRuleDto));
  }

}

