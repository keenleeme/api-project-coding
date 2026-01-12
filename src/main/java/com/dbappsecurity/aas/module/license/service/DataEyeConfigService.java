package com.dbappsecurity.aas.module.license.service;

import com.dbappsecurity.aas.module.license.entity.DataEyeVersionConfig;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.DataEyeRuleTypeEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.AccountPickStatusEnum;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import org.springframework.stereotype.Service;

/**
 * DataEye配置服务类
 *
 * @author zhen.li
 * @ClassName DataEyeConfigService.java
 * @createTime 2023/6/12 15:33:00
 */
@Service
public class DataEyeConfigService {

  private final SystemConfigService systemConfigService;

  public DataEyeConfigService(SystemConfigService systemConfigService) {
    this.systemConfigService = systemConfigService;
  }

  /**
   * 获取DataEye配置信息
   *
   * @return com.dbappsecurity.aas.module.license.entity.DataEyeVersionConfig
   *
   * @author zhen.li
   * @date 2023/6/12 15:35
   */
  public DataEyeVersionConfig getDataEyeVersionConfig() {
    return systemConfigService.getConfigBean(DataEyeVersionConfig.class);
  }

  /**
   * 获取DataEye版本策略类型
   *
   * @return com.dbappsecurity.aas.module.policy.behavior.entity.config.DataEyeRuleTypeEnum
   *
   * @author zhen.li
   * @date 2023/6/27 16:51
  */
  public DataEyeRuleTypeEnum getDataEyeRuleTypeEnum() {
    DataEyeVersionConfig dataEyeVersionConfig = this.getDataEyeVersionConfig();
    // 判断是否是DataEye版本
    boolean dataEyeFlag = AccountPickStatusEnum.ENABLE.getValue()
        .equals(dataEyeVersionConfig.getSwitchDataEyeVersionConfig());
    return dataEyeFlag ? DataEyeRuleTypeEnum.DATA_EYE : DataEyeRuleTypeEnum.AAS;
  }

  /**
   * 更新DataEye配置信息
   *
   * @param dataEyeVersionConfig DataEye配置信息
   *
   * @return com.dbappsecurity.aas.module.license.entity.DataEyeVersionConfig
   *
   * @author zhen.li
   * @date 2023/6/12 15:36
   */
  public DataEyeVersionConfig updateDataEyeVersionConfig(DataEyeVersionConfig dataEyeVersionConfig) {
    // 1、更新DataEye配置
    return systemConfigService.updateByConfigBean(dataEyeVersionConfig);
  }

}
