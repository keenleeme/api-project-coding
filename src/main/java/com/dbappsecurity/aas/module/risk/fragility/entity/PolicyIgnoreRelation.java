package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 策略例外规则关联关系表
 *
 * @author zhen.li
 * @ClassName PolicyIgnoreRelation.java
 * @createTime 2023/3/27 11:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyIgnoreRelation {

  /**
   * 策略ID
   */
  private String policyId;

  /**
   * 策略类型 fragility 脆弱性风险策略 behavior 行为风险策略
   */
  private PolicyClassEnum policyClass;

  /**
   * 策略例外规则类型枚举
   */
  private PolicyIgnoreRuleClassEnum ignoreRuleClassEnum;

  /**
   * API资源ID 或 APP资源ID 或 账号资源ID
   */
  private String assetId;

}
