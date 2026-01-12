package com.dbappsecurity.aas.module.res.app.definition;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig;
import org.springframework.web.bind.annotation.*;

/**
 * 应用定义规则 前端控制器
 *
 * @author dylan.zhang1
 * @ClassName ResAppDefinitionController.java
 * @createTime 2025/7/4 15:26:00
 */
@RestController
@RequestMapping("/api/app/definition")
public class ResAppDefinitionController {


  private final ResAppDefinitionService resAppDefinitionService;

  public ResAppDefinitionController(ResAppDefinitionService resAppDefinitionService) {
    this.resAppDefinitionService = resAppDefinitionService;
  }

  /**
   * 获取应用定义配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.res.app.definition.ResAppDefinitionConfig>
   * @throws
   * @author dylan.zhang1
   * @date 2025/7/4 15:50
   */
  @ApiLog("获取应用定义配置")
  @GetMapping("/config")
  public ApiResponse<ResAppDefinitionConfig> getAppDefinitionConfig() {
    return ApiResponse.success(resAppDefinitionService.getResAppDefinitionConfig());
  }


  /**
   * 修改应用定义配置
   *
   * @param resAppDefinitionConfig 应用定义配置对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.res.app.definition.ResAppDefinitionConfig>
   * @throws
   * @author dylan.zhang1
   * @date 2025/7/4 15:50
   */
  @ApiLog("修改应用定义配置")
  @PutMapping("/config")
  public ApiResponse<ResAppDefinitionConfig> updateAppDefinitionConfig(@RequestBody ResAppDefinitionConfig resAppDefinitionConfig) {
    return ApiResponse.success(resAppDefinitionService.updateResAppDefinitionConfig(resAppDefinitionConfig));
  }

}
