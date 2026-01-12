package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author stream.shen
 * @ClassName RiskBehaviorPolicyDistributionVO.java
 * @createTime 2022/12/28 15:09:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorPolicyDistributionVO implements Serializable {

  /**
   * 行为风险策略主键ID
   */
  private String policyBehaviorId;

  /**
   * 行为风险策略名称
   */
  private String policyBehaviorName;

  /**
   * 行为风险策略数量
   */
  private Long policyBehaviorNum;

}
