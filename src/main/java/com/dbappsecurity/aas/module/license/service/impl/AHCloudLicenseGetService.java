package com.dbappsecurity.aas.module.license.service.impl;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.dbappsecurity.aas.module.license.License;
import com.dbappsecurity.aas.module.license.service.ILicenseGetService;
import lombok.extern.slf4j.Slf4j;

/**
 * 安恒云许可读取服务
 *
 * @author spike.wang
 * @ClassName AHCloudLicenseGetService.java
 * @createTime 2023/4/12 11:26:00
 */
@Slf4j
@SuppressWarnings("java:S1075") //只考虑Linux环境
public class AHCloudLicenseGetService implements ILicenseGetService {

  /**
   * 安恒云环境标识文件，此文件存在则意味着是安恒云环境
   */
  public static final String AHCLOUD_FLAG_FILE_PATH = "/msspConfig.json";


  /**
   * 安恒云许可文件路径
   */
  private static final String AHCLOUD_LICENSE_FILE_PATH = "/data/.ahcloud_lic/license.json";


  @Override
  public License getLicenseCurrentNode() {
    if (!FileUtil.isFile(AHCLOUD_LICENSE_FILE_PATH)) {
      return this.buildFailedLicense("许可文件不存在");
    }

    String licenseJson;
    try {
      licenseJson = FileUtil.readUtf8String(AHCLOUD_LICENSE_FILE_PATH);
    } catch (Exception e) {
      return this.buildFailedLicense("许可读取失败：" + e.getLocalizedMessage());
    }

    License license;
    try {
      license = JSON.parseObject(licenseJson, License.class);
    } catch (Exception e) {
      return this.buildFailedLicense("无法解析许可：" + e.getLocalizedMessage());
    }

    return license;
  }

  /**
   * 构建读取失败的License对象
   *
   * @param reason 失败原因
   *
   * @return com.dbappsecurity.aas.module.license.License 许可对象
   *
   * @author spike.wang
   * @date 2023/4/12 13:55
   */
  private License buildFailedLicense(String reason) {
    return new License()
        .setLicenseAvailable(false)
        .setLicenseInvalidMessage(reason);
  }


}
