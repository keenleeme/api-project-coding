package com.dbappsecurity.aas.boot;

import cn.hutool.core.collection.CollUtil;
import com.dbappsecurity.aas.module.license.entity.DataEyeVersionConfig;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.DataEyeRuleTypeEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.AccountPickStatusEnum;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * DataEye版本初始化
 *
 * @author zhen.li
 * @ClassName DataEyeVersionInit.java
 * @createTime 2023/7/7 15:26:00
 */
@Slf4j
public class DataEyeVersionInit implements ApplicationListener<ApplicationStartedEvent> {

  /**
   * spring启动时，根据打包配置指定的配置文件，决定是否开启DataEye版本
   *
   * @param event 启动类事件
   */
  @Override
  public void onApplicationEvent(ApplicationStartedEvent event) {
    ConfigurableApplicationContext context = event.getApplicationContext();
    ConfigurableEnvironment environment = context.getEnvironment();
    List<String> activeProfiles = CollUtil.toList(environment.getActiveProfiles());
    // 如果打包版本配置包含 dataEye 配置，将系统配置切换到dataEye
    if (activeProfiles.contains(DataEyeRuleTypeEnum.DATA_EYE.getValue())) {
      log.info("系统启动时，发现打包版本为 dataEye 版本，服务切换到 dataEye 版本");
      SystemConfigService systemConfigService = context.getBean(SystemConfigService.class);
      DataEyeVersionConfig dataEyeVersionConfig = new DataEyeVersionConfig().setSwitchDataEyeVersionConfig(
          AccountPickStatusEnum.ENABLE.getValue());
      systemConfigService.updateByConfigBean(dataEyeVersionConfig);
    }
  }
}
