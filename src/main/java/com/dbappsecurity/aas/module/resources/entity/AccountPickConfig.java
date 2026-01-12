package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 账号提取配置 配置信息
 *
 * @author zhen.li
 * @ClassName AccountPickConfig.java
 * @createTime 2022/8/26 18:41:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class AccountPickConfig implements Serializable {

  private static final long serialVersionUID = 2042198346949389406L;

  public static final String CONFIG_GROUP = "accountPick";

  /**
   * 账号提取是否自动配置
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "accountPickAutoConfig")
  private String accountPickAutoConfig;

  /**
   * 账号自动提取API类型
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "accountPickApiType")
  private String accountPickApiType;

  /**
   * 账号自动提取关键字
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "accountPickKeyword")
  private String accountPickKeyword;

  /**
   * 账号自动提取凭证关键字
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "accountPickTokenKeyword")
  private String accountPickTokenKeyword;

}
