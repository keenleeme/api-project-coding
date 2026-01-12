package com.dbappsecurity.aas.module.res.app.definition;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

/**
 * 应用定义配置对象(t_system_config表)
 *
 * @author dylan.zhang1
 * @ClassName ResAppDefinitionConfig.java
 * @createTime 2025/7/4 15:14:00
 */
@Slf4j
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class ResAppDefinitionConfig implements Serializable {

  public static final String CONFIG_GROUP = "appDefinition";

  /**
   * 支持配置应用定义规则，IP+端口、域名，默认勾选IP+端口，可选IP+端口、域名；该项必选；配置后不影响历史数据；具体值ipPort、ipPortHost、host
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "appDefinitionMode")
  private String appDefinitionMode;

  /**
   * 应用定义修改次数
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "appDefinitionSteps")
  private String appDefinitionSteps;

}
