package com.dbappsecurity.aas.module.system.alarm.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmConfig;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmQuery;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmVO;
import com.dbappsecurity.aas.module.system.alarm.service.SystemAlarmService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 *
 * 系统告警 前端控制器
 *
 *
 * @author spike.wang

 * @createTime 2022/05/30 21:47:00
 */
@RestController
@RequestMapping("/api/systemAlarm")
public class SystemAlarmController {

  /**
   * 系统告警 服务
   */
  private final SystemAlarmService systemAlarmService;

  public SystemAlarmController(SystemAlarmService systemAlarmService) {
    this.systemAlarmService = systemAlarmService;
  }

  /**
   * 查询系统告警列表
   *
   * @param systemAlarm 系统告警查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.log.system.alarm.entity.SystemAlarmVO>>
   * @throws
   * @author stream.shen

   * @date 2022/06/01 17:26:00
   */
  @ApiLog("查询系统告警列表")
  @PostMapping("/query")
  public ApiResponse<Pages<SystemAlarmVO>> getSystemAlarmPages(@RequestBody @Validated SystemAlarmQuery systemAlarm){
    return ApiResponse.success(systemAlarmService.getSystemAlarmPages(systemAlarm));
  }

  /**
   * 查询系统告警配置信息
   *
   * @return com.dbappsecurity.aidlp.service.common.ApiResponse<com.dbappsecurity.aidlp.service.module.system.alarm.entity.SystemAlarmConfig>
   * @throws
   * @author stream.shen
   * @date 2025/3/18 16:28
   */
  @ApiLog("查询系统告警配置信息")
  @GetMapping("/config")
  public ApiResponse<SystemAlarmConfig> getSystemAlarmConfig(){
    return ApiResponse.success(systemAlarmService.getSystemAlarmConfig());
  }

  /**
   * 更新系统告警配置信息
   *
   * @param systemAlarmConfig	系统告警配置信息
   * @return com.dbappsecurity.aidlp.service.common.ApiResponse<com.dbappsecurity.aidlp.service.module.system.alarm.entity.SystemAlarmConfig>
   * @throws
   * @author stream.shen
   * @date 2025/3/18 16:27
   */
  @ApiLog("更新系统告警配置信息")
  @PutMapping("/config")
  public ApiResponse<SystemAlarmConfig> updateSystemAlarmConfig(@RequestBody SystemAlarmConfig systemAlarmConfig){
    return ApiResponse.success(systemAlarmService.updateSystemAlarmConfig(systemAlarmConfig));
  }

}

