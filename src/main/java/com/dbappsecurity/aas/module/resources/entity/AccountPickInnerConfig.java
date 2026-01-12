package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 账号提取配置 内部使用 配置信息
 *
 * @author zhen.li
 * @ClassName AccountPickInnerConfig.java
 * @createTime 2022/8/26 18:41:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class AccountPickInnerConfig implements Serializable {

  public static final String CONFIG_GROUP = "accountPickInner";

  /**
   * 账号提取内部使用配置
   */
  @NotBlank(message = "账号提取内部使用配置不能为空", groups = UpdateGroup.class)
  @SystemConfigField(group = CONFIG_GROUP, key = "httpLoginConfig")
  private String httpLoginConfig;

}
