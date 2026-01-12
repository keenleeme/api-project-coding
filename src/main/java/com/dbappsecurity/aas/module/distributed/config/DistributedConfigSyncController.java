package com.dbappsecurity.aas.module.distributed.config;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncImportResultVO;
import com.dbappsecurity.aas.module.distributed.config.entity.DistributedConfigSyncResultVO;
import com.dbappsecurity.aas.module.distributed.config.entity.DistributedConfigSyncVO;
import com.dbappsecurity.aas.module.distributed.config.service.DistributedConfigSyncService;
import java.util.ArrayList;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 分布式配置同步控制器
 *
 * @author spike.wang
 * @ClassName DistributedConfigSyncController.java
 * @createTime 2023/8/30 16:49:00
 */
@RestController
@RequestMapping
public class DistributedConfigSyncController {


  private final DistributedConfigSyncService distributedConfigSyncService;


  public DistributedConfigSyncController(DistributedConfigSyncService distributedConfigSyncService) {
    this.distributedConfigSyncService = distributedConfigSyncService;
  }

  @ApiLog("获取配置同步状态")
  @GetMapping("/api/dmConfigSync")
  public ApiResponse<DistributedConfigSyncVO> getStatus() {
    return ApiResponse.success(this.distributedConfigSyncService.getStatus());
  }

  @ApiLog("开始配置同步")
  @PutMapping("/api/dmConfigSync")
  public ApiResponse<ArrayList<DistributedConfigSyncResultVO>> sync(@RequestBody DistributedConfigSyncVO distributedConfigSyncVO) {
    return ApiResponse.success(this.distributedConfigSyncService.startSync(distributedConfigSyncVO));
  }

  @ApiLog("配置同步数据导入")
  @PutMapping("/api/dmConfigSyncImport")
  public ApiResponse<ConfigSyncImportResultVO> importFile(@RequestBody FileUploadDTO fileUploadDTO) {
    return ApiResponse.success(this.distributedConfigSyncService.importFile(fileUploadDTO.getUploadFilePath()));
  }


}
