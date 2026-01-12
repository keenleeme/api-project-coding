package com.dbappsecurity.aas.module.res.app.definition;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后端查询应用定义接口
 *
 * @author dylan.zhang1
 * @ClassName ResAppDefinitionDispatchController.java
 * @createTime 2025/7/11 15:04:00
 */
@RestController
@RequestMapping("/api/dispatch/definition")
public class ResAppDefinitionDispatchController {


  private final ResAppDefinitionService resAppDefinitionService;

  public ResAppDefinitionDispatchController(ResAppDefinitionService resAppDefinitionService) {
    this.resAppDefinitionService = resAppDefinitionService;
  }

  @ApiLog("后端查询应用定义接口")
  @GetMapping("/config")
  public String getAppDefinitionConfig() {
    return resAppDefinitionService.getResAppDefinitionDispatchConfig();
  }
}
