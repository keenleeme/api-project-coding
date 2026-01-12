package com.dbappsecurity.aas.module.upgrade;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.common.log.ApiLog;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 应用升级功能控制器
 *
 * @author spike.wang
 * @ClassName UpgradeController.java
 * @createTime 2022/9/24 10:31:00
 */
@RestController
@RequestMapping("/api/upgrade")
public class UpgradeController {

  private final UpgradeService upgradeService;

  public UpgradeController(UpgradeService upgradeService) {
    this.upgradeService = upgradeService;
  }

  @ApiLog("应用升级")
  @PostMapping("")
  public ApiResponse<UpgradeTask> upgrade(@RequestBody FileUploadDTO fileUploadDTO) {
    return ApiResponse.success(this.upgradeService.upgrade(fileUploadDTO));
  }


}
