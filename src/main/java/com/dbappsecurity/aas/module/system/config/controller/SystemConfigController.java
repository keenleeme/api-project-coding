package com.dbappsecurity.aas.module.system.config.controller;


import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;

/**
 *
 * 系统配置 前端控制器
 *
 *
 * @author spike.wang

 * @createTime 2022/06/07 13:57:00
 */
@RestController
@RequestMapping("/api/systemConfig")
public class SystemConfigController {

  /**
   * 系统配置 服务
   */
  private final SystemConfigService systemConfigService;

  public SystemConfigController(SystemConfigService systemConfigService) {
    this.systemConfigService = systemConfigService;
  }





}

