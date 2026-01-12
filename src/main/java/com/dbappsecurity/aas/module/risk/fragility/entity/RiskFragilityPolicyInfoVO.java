package com.dbappsecurity.aas.module.risk.fragility.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 脆弱性风险策略信息展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityPolicyInfoVO.java
 * @createTime 2023/8/3 9:57:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityPolicyInfoVO implements Serializable {

  private static final long serialVersionUID = -2683797188163358748L;

  /**
   * 脆弱性策略ID
   */
  private String policyFragilityId;

  /**
   * 脆弱性策略名称
   */
  private String policyFragilityName;

}
