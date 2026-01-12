package com.dbappsecurity.aas.module.data.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.data.entity.DataCleanupConfig;
import com.dbappsecurity.aas.module.data.entity.DataLocalBackupConfig;
import com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig;
import com.dbappsecurity.aas.module.data.service.DataConfigService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据配置相关Controller
 *
 * @author spike.wang
 * @ClassName DataConfigController.java
 * @createTime 2022/7/24 23:09:00
 */
@RestController
@RequestMapping("/api/data")
public class DataConfigController {

  private final DataConfigService dataConfigService;

  public DataConfigController(DataConfigService dataConfigService) {
    this.dataConfigService = dataConfigService;
  }

  /**
   * 获取数据清理配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.data.entity.DataCleanupConfig>
   * 数据清理配置
   *
   * @author spike.wang
   * @date 2022/7/24 23:12
   */
  @ApiLog("获取数据清理配置")
  @GetMapping("/cleanupConfig")
  public ApiResponse<DataCleanupConfig> getCleanupConfig() {
    return ApiResponse.success(this.dataConfigService.getCleanupConfig());
  }

  /**
   * 更新数据清理配置
   *
   * @param dataCleanupConfig 新的数据清理配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.data.entity.DataCleanupConfig>
   * 更新后的数据清理配置
   *
   * @author spike.wang
   * @date 2022/7/24 23:14
   */
  @ApiLog("更新数据清理配置")
  @PutMapping("/cleanupConfig")
  public ApiResponse<DataCleanupConfig> updateCleanupConfig(
      @RequestBody @Validated DataCleanupConfig dataCleanupConfig) {
    return ApiResponse.success(this.dataConfigService.updateCleanupConfig(dataCleanupConfig));
  }

  /**
   * 获取数据本地备份配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.data.entity.DataLocalBackupConfig>
   * 数据本地备份配置
   *
   * @author spike.wang
   * @date 2022/7/24 23:18
   */
  @ApiLog("获取数据本地备份配置")
  @GetMapping("/localBackupConfig")
  public ApiResponse<DataLocalBackupConfig> getDataLocalBackupConfig() {
    return ApiResponse.success(this.dataConfigService.getDataLocalBackupConfig());
  }

  /**
   * 更新数据本地备份配置
   *
   * @param dataLocalBackupConfig 新的数据本地备份配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.data.entity.DataLocalBackupConfig>
   * 更新后的数据本地备份配置
   *
   * @author spike.wang
   * @date 2022/7/24 23:19
   */
  @ApiLog("更新数据本地备份配置")
  @PutMapping("/localBackupConfig")
  public ApiResponse<DataLocalBackupConfig> updateDataLocalBackupConfig(
      @RequestBody @Validated DataLocalBackupConfig dataLocalBackupConfig) {
    return ApiResponse.success(this.dataConfigService.updateDataLocalBackupConfig(dataLocalBackupConfig));
  }

  /**
   * 获取数据远程备份配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig>
   * 数据远程备份配置
   *
   * @author spike.wang
   * @date 2022/7/24 23:21
   */
  @ApiLog("获取数据远程备份配置")
  @GetMapping("/remoteBackupConfig")
  public ApiResponse<DataRemoteBackupConfig> getDataRemoteBackupConfig() {
    return ApiResponse.success(this.dataConfigService.getDataRemoteBackupConfig());
  }

  /**
   * 更新数据远程备份配置
   *
   * @param dataRemoteBackupConfig 数据远程备份配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig>
   * 更新后的数据远程备份配置
   *
   * @author spike.wang
   * @date 2022/7/24 23:27
   */
  @ApiLog("更新数据远程备份配置")
  @PutMapping("/remoteBackupConfig")
  public ApiResponse<DataRemoteBackupConfig> updateDataRemoteBackupConfig(
      @RequestBody @Validated DataRemoteBackupConfig dataRemoteBackupConfig) {
    return ApiResponse.success(this.dataConfigService.updateDateRemoteBackupConfig(dataRemoteBackupConfig));
  }

  /**
   * 清空数据远程备份配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig>
   * 清空后的数据远程备份配置
   *
   * @author spike.wang
   * @date 2022/7/24 23:30
   */
  @ApiLog("清空数据远程备份配置")
  @DeleteMapping("/remoteBackupConfig")
  public ApiResponse<DataRemoteBackupConfig> resetDataRemoteBackupConfig() {
    return ApiResponse.success(this.dataConfigService.resetDataRemoteBackupConfig());
  }

}
