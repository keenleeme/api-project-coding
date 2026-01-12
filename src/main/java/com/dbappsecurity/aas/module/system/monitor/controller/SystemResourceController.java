package com.dbappsecurity.aas.module.system.monitor.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.module.system.monitor.entity.SystemResource;
import com.dbappsecurity.aas.module.system.monitor.entity.SystemResourceItemDto;
import com.dbappsecurity.aas.module.system.monitor.entity.SystemResourceItemParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.system.monitor.service.SystemResourceService;

/**
 *
 * system_resource 前端控制器
 * @author lion.li

 * @createTime 2023/09/15 15:55:00
 */
@RestController
@RequestMapping("/api/systemResource")
public class SystemResourceController {

  /**
   * system_resource 服务
   */
  private final SystemResourceService systemResourceService;

  public SystemResourceController(SystemResourceService systemResourceService) {
    this.systemResourceService = systemResourceService;
  }

  /**
   * 系统监控趋势
   *
   * @param param param
   * @author lxq
   * @date 2023/9/18 15:37
   */
  @GetMapping("/item")
  public ApiResponse<SystemResourceItemDto> listSystemResourceItems(SystemResourceItemParam param){
    return ApiResponse.success(systemResourceService.listSystemResourceItems(param));
  }
  /**
   * 获取当前最新数据
   * @author lxq
   * @date 2023/9/18 15:37
   */
  @GetMapping("/new")
  public ApiResponse<SystemResource> getNewSystemResource(){
    return ApiResponse.success(systemResourceService.getNewSystemResource());
  }


}

