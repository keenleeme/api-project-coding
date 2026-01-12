package com.dbappsecurity.aas.config;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 用户配置数据处理相关配置
 *
 * @author spike.wang
 * @ClassName UserConfigDataConfig.java
 * @createTime 2022/10/10 10:46:00
 */
@Data
@Accessors(chain = true)
public class UserConfigDataConfig {

  /**
   * 用户配置信息加密key
   */
  private String smKey;

}
