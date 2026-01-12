package com.dbappsecurity.aas.module.data.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfigTestVO;
import com.dbappsecurity.aas.module.data.service.DataUploadTestService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据配置测试相关Controller
 *
 * @author spike.wang
 * @ClassName DataConfigTestController.java
 * @createTime 2022/7/26 17:19:00
 */
@RestController
@RequestMapping("/api/data")
public class DataConfigTestController {


  private final DataUploadTestService dataUploadTestService;


  public DataConfigTestController(DataUploadTestService dataUploadTestService) {
    this.dataUploadTestService = dataUploadTestService;
  }

  /**
   * 远程数据备份测试
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfigTestVO>
   * 远程数据备份测试结果
   *
   * @author spike.wang
   * @date 2022/7/26 17:24
   */
  @ApiLog("远程数据备份测试")
  @PostMapping("/remoteBackupTest")
  public ApiResponse<DataRemoteBackupConfigTestVO> remoteBackupTest() {
    return ApiResponse.success(this.dataUploadTestService.remoteBackupTest());
  }


}
