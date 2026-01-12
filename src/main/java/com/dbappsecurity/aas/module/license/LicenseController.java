package com.dbappsecurity.aas.module.license;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.file.FileDownloadDTO;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.license.entity.*;
import com.dbappsecurity.aas.module.license.service.DataEyeConfigService;
import com.dbappsecurity.aas.module.license.service.ILicenseGetService;
import com.dbappsecurity.aas.module.license.service.LicenseActiveService;
import com.dbappsecurity.aas.module.license.service.LicenseService;
import com.dbappsecurity.aas.module.license.service.LicenseSignFileService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * License 信息控制器
 *
 * @author spike.wang
 * @ClassName LicenseController.java
 * @createTime 2022/9/17 15:16:00
 */
@RestController
@RequestMapping("/api/license")
public class LicenseController {

  /**
   * 许可识别码获取
   */
  private final LicenseService licenseService;

  /**
   * 许可读取服务。TODO：暂时先这么把Get服务抽出来，后面再看如何把整个License方案都给抽象
   */
  private final ILicenseGetService licenseGetService;

  /**
   * 许可文件激活相关服务
   */
  private final LicenseActiveService licenseActiveService;

  /**
   * 许可离线激活、人工激活的申请文件生成相关服务
   */
  private final LicenseSignFileService licenseSignFileService;

  /**
   * DataEye配置服务
   */
  private final DataEyeConfigService dataEyeConfigService;

  public LicenseController(LicenseService licenseService, ILicenseGetService licenseGetService, LicenseActiveService licenseActiveService,
      LicenseSignFileService licenseSignFileService, DataEyeConfigService dataEyeConfigService) {
    this.licenseService = licenseService;
    this.licenseGetService = licenseGetService;
    this.licenseActiveService = licenseActiveService;
    this.licenseSignFileService = licenseSignFileService;
    this.dataEyeConfigService = dataEyeConfigService;
  }

  @ApiLog("获取产品识别码")
  @GetMapping("/sn")
  public ApiResponse<ProductSNDTO> getSN() {
    return ApiResponse.success(this.licenseService.readProductSN());
  }

  @ApiLog("在线激活许可")
  @PutMapping("/online")
  public ApiResponse<LicenseOnlineActiveResultDTO> onlineActive(
      @RequestBody @Validated LicenseActiveParamDTO licenseActiveParamDTO) {
    return ApiResponse.success(this.licenseActiveService.onlineActive(licenseActiveParamDTO));
  }

  @ApiLog("生成离线激活许可申请文件")
  @PutMapping("/offlineSign")
  public ApiResponse<FileDownloadDTO> makeOfflineSignFile(
      @RequestBody @Validated LicenseActiveParamDTO licenseActiveParamDTO) {
    return ApiResponse.success(this.licenseSignFileService.makeOfflineSignFile(licenseActiveParamDTO));
  }

  @ApiLog("获取人工激活申请文件")
  @GetMapping("/manualSignFile")
  public ApiResponse<FileDownloadDTO> manualSignFile(
      @RequestParam("licenseReceiverEmail") @NotBlank(message = "许可接收邮箱不能为空")
      String licenseReceiverEmail) {
    return ApiResponse.success(this.licenseSignFileService.makeManualSignFile(licenseReceiverEmail));
  }

  @ApiLog("激活许可文件")
  @PutMapping("/licenseFile")
  public ApiResponse<LicenseFileActiveResultDTO> licenseFileActive(
      @RequestBody @Validated FileUploadDTO fileUploadDTO) {
    return ApiResponse.success(this.licenseActiveService.licenseFileActive(fileUploadDTO));
  }

  @ApiLog(value = "获取许可信息", level = ApiLog.LEVEL_DEBUG)
  @GetMapping
  public ApiResponse<License> getLicense() {
    return ApiResponse.success(this.licenseGetService.getIncludeDistributed());
  }


  @ApiLog("获取许可备份文件")
  @GetMapping("/backup")
  public ApiResponse<FileDownloadDTO> getLicenseBackup() {
    return ApiResponse.success(this.licenseService.getLicenseBackup());
  }

  @ApiLog("获取DataEye配置信息")
  @GetMapping("/dataEyeConfig")
  public ApiResponse<DataEyeVersionConfig> getDataEyeVersionConfig() {
    return ApiResponse.success(this.dataEyeConfigService.getDataEyeVersionConfig());
  }

  @ApiLog("更新DataEye配置信息")
  @PutMapping("/dataEyeConfig")
  public ApiResponse<DataEyeVersionConfig> updateDataEyeVersionConfig(@RequestBody @Validated(UpdateGroup.class) DataEyeVersionConfig dataEyeVersionConfig) {
    return ApiResponse.success(this.dataEyeConfigService.updateDataEyeVersionConfig(dataEyeVersionConfig));
  }

  @ApiLog("获取机器码")
  @GetMapping("/machineCode")
  public ApiResponse<LicenseMachineCodeDTO> getMachineCode() {
    return ApiResponse.success(this.licenseService.getMachineCode());
  }

}
