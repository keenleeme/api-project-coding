package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险策略信息展示类
 *
 * @author zhen.li
 * @ClassName RiskBehaviorPolicyInfoVO.java
 * @createTime 2023/8/3 9:57:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorPolicyInfoVO implements Serializable {

  private static final long serialVersionUID = -2683797188163358748L;

  /**
   * 行为策略ID
   */
  private String policyBehaviorId;

  /**
   * 行为策略名称
   */
  private String policyBehaviorName;

}
