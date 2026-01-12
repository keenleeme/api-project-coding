package com.dbappsecurity.aas.config;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 应用升级相关配置
 *
 * @author spike.wang
 * @ClassName UpgradeConfig.java
 * @createTime 2022/9/24 14:00:00
 */
@Data
@Accessors(chain = true)
public class UpgradeConfig {

  /**
   * 应用升级包存放目录
   */
  private String upgradePath;

  /**
   * 应用升级脚本路径
   */
  private String upgradeScript;

  /**
   * 应用升级日志文件
   */
  private String upgradeLogFile;

  /**
   * 应用升级pid文件
   */
  private String upgradePidFile;
}
