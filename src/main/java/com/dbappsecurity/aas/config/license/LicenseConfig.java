package com.dbappsecurity.aas.config.license;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * DAS-License 配置信息
 *
 * @author spike.wang
 * @ClassName LicenseConfig.java
 * @createTime 2022/9/17 15:04:00
 */
@Data
@Accessors(chain = true)
public class LicenseConfig {

  /**
   * License 工作空间
   */
  private String localCacheDir;

  /**
   * License 附加信息
   */
  private String additional;

  /**
   * 产品型号
   */
  private String productModel;


}
