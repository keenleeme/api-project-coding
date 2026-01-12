package com.dbappsecurity.aas.module.license.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * DataEyeVersionConfig
 *
 * @author zhen.li
 * @ClassName DataEyeVersionConfig.java
 * @createTime 2023/6/12 15:20:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class DataEyeVersionConfig implements Serializable {

  private static final long serialVersionUID = 2687940922770971325L;

  public static final String CONFIG_GROUP = "dataEye";

  /**
   * 切换DataEye版本配置
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "switchDataEyeVersionConfig")
  private String switchDataEyeVersionConfig;

}
