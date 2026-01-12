package com.dbappsecurity.aas.module.risk.fragility.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 脆弱性风险分布展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityDistributionVO.java
 * @createTime 2022/12/13 19:18:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityDistributionVO implements Serializable {

  private static final long serialVersionUID = 7511197598802954175L;

  /**
   * 脆弱性风险策略ID
   */
  private String policyFragilityId;

  /**
   * 脆弱性风险策略名称
   */
  private String policyFragilityName;

  /**
   * 脆弱性风险策略条件数量
   */
  private Long policyFragilityNum;

}
