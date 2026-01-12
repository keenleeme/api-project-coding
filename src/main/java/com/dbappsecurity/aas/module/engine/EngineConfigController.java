package com.dbappsecurity.aas.module.engine;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 引擎配置控制器
 *
 * @author spike.wang
 * @ClassName EngineConfigController.java
 * @createTime 2022/11/29 17:11:00
 */
@RestController
@RequestMapping("/api/engine")
public class EngineConfigController {


  private final EngineConfigService engineConfigService;

  public EngineConfigController(EngineConfigService engineConfigService) {
    this.engineConfigService = engineConfigService;
  }


  @ApiLog("获取流量接收配置")
  @GetMapping("/trafficReceivingConfig")
  public ApiResponse<TrafficReceivingConfig> getTrafficReceivingConfig() {
    return ApiResponse.success(this.engineConfigService.getTrafficReceivingConfig());
  }


  @ApiLog("修改流量接收配置")
  @PutMapping("/trafficReceivingConfig")
  public ApiResponse<TrafficReceivingConfig> updateTrafficReceivingConfig(@RequestBody TrafficReceivingConfig trafficReceivingConfig) {
    return ApiResponse.success(this.engineConfigService.updateTrafficReceivingConfig(trafficReceivingConfig));
  }

  @ApiLog("获取审计日志接收标识")
  @GetMapping("/logDockingEnable")
  public Integer getLogDockingEnable(){
    return this.engineConfigService.getLogDockingEnable();
  }

}
