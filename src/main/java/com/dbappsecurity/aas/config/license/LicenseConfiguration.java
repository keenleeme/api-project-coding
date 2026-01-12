package com.dbappsecurity.aas.config.license;

import cn.hutool.core.io.FileUtil;
import com.dbapp.licence.licsdkjava.helper.LocalConfigBO;
import com.dbapp.licence.licsdkjava.helper.SignHandler;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.license.service.ILicenseGetService;
import com.dbappsecurity.aas.module.license.service.impl.AHCloudLicenseGetService;
import com.dbappsecurity.aas.module.license.service.impl.AiCheckLicenseGetService;
import com.dbappsecurity.aas.module.license.service.impl.DASLicenseGetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DAS-License 相关注入配置
 *
 * @author spike.wang
 * @ClassName LicenseConfiguration.java
 * @createTime 2022/9/17 14:53:00
 */
@Slf4j
@Configuration
public class LicenseConfiguration {


  private final LicenseConfig licenseConfig;


  public LicenseConfiguration(AppConfig appConfig) {
    this.licenseConfig = appConfig.getLicense();
  }

  @Bean
  public SignHandler signHandler() {
    LocalConfigBO localConfigBO = new LocalConfigBO(this.licenseConfig.getLocalCacheDir(),
        this.licenseConfig.getAdditional(),
        this.licenseConfig.getProductModel());
    return new SignHandler(localConfigBO);
  }


  @Bean
  public ILicenseGetService licenseGetService(SignHandler signHandler) {
    ILicenseGetService licenseGetService;
    if (FileUtil.isFile(AiCheckLicenseGetService.AI_CHECK_CONF_PATH)) {
      log.info("发现AiCheck配置文件，使用AiCheck许可方案");
      licenseGetService = new AiCheckLicenseGetService();
    } else if (FileUtil.isFile(AHCloudLicenseGetService.AHCLOUD_FLAG_FILE_PATH)) {
      log.info("发现安恒云许可标识，使用安恒云许可方案");
      licenseGetService = new AHCloudLicenseGetService();
    } else {
      licenseGetService = new DASLicenseGetService(signHandler);
    }

    log.debug("当前许可读取实现方案为：{}", licenseGetService.getClass().getSimpleName());

    return licenseGetService;
  }


}
