package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 行为风险策略按类型分类响应实体类
 *
 * @author dylan.zhang1
 * @ClassName RiskFragilityPolicyTypeAggregationVO.java
 * @createTime 2025/9/28 10:45:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorPolicyTypeAggregationVO implements Serializable {


  /**
   * 风险策略类型
   * @see com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyBehaviorRiskTypeEnum
   */
  private String policyBehaviorRiskType;

  /**
   * 风险策略类型名称
   */
  private String policyTypeName;

  /**
   * 风险策略类型数量
   */
  private Long policyTypeNum;
}
