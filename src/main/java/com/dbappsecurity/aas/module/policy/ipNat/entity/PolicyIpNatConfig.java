package com.dbappsecurity.aas.module.policy.ipNat.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * ip nat策略配置对象
 *
 * @author stream.shen
 * @ClassName PolicyIpNatConfig.java
 * @createTime 2023/3/30 9:48:00
 */
@Slf4j
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class PolicyIpNatConfig implements Serializable {

  public static final String CONFIG_GROUP = "policyIpNat";

  /**
   * ip nat策略配置使能标识：enable-开启 disable-禁用
   */
  @SystemConfigField(group = CONFIG_GROUP,key = "policyIpNatEnable")
  private String policyIpNatEnable;

}
