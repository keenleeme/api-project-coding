package com.dbappsecurity.aas.module.policy.ipNat.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * ip nat策略优先级更改实体类
 *
 * @author stream.shen
 * @ClassName PolicyIpNatPriorityBO.java
 * @createTime 2023/3/29 19:43:00
 */
@Data
@Accessors(chain = true)
public class PolicyIpNatPriorityBO {

  /**
   * ip nat 配置主键ID
   */
  @NotNull(message = "ip nat配置主键ID不能为null")
  private String policyIpNatId;

  /**
   * ip nat 策略配置优先级更改模式：0-提高 1-降低
   */
  @NotNull(message = "ip nat 策略配置优先级更改模式必须设置")
  @Pattern(regexp = "^[0|1]$", message = "ip nat 策略配置优先级更改模式必须为：0-提高 1-降低")
  private String policyIpNatPriorityModel;
}
