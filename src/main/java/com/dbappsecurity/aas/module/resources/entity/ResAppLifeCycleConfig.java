package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 应用生命周期配置类
 *
 * @author zhen.li
 * @ClassName ResAppLifeCycleConfig.java
 * @createTime 2022/11/22 14:49:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class ResAppLifeCycleConfig implements Serializable {

  @Serial
  private static final long serialVersionUID = 4445962563904841643L;

  private static final String CONFIG_GROUP = "appLifeCycle";

  /**
   * 应用生命周期自动打标周期配置
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "appLifeCycleMarkPeriod")
  private Integer appLifeCycleMarkPeriod;


}
