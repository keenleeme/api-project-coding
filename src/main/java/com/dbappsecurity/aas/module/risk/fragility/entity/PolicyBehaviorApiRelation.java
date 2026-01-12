package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorApiConfig.PolicyBehaviorApiDimensionClassEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险策略指定API规则关联关系表
 *
 * @author zhen.li
 * @ClassName PolicyBehaviorApiRelation.java
 * @createTime 2023/3/27 11:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyBehaviorApiRelation {

  /**
   * 行为风险策略ID
   */
  private String policyId;

  /**
   * 行为策略指定API规则类型枚举
   */
  private PolicyBehaviorApiDimensionClassEnum policyBehaviorApiDimensionClassEnum;

  /**
   * API资源ID 或 APP资源ID
   */
  private String assetId;

}
