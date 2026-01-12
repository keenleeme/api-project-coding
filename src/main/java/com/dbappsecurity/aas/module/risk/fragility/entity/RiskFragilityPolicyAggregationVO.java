package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityPolicyLevelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 脆弱性风险策略聚合展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityPolicyAggregationVO.java
 * @createTime 2022/12/13 15:20:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityPolicyAggregationVO implements Serializable {

  private static final long serialVersionUID = -8891270064227990233L;

  /**
   * 风险策略ID
   */
  private String policyFragilityId;

  /**
   * 风险策略严重等级
   */
  private String policyFragilityLevel;

  /**
   * 风险策略严重等级描述
   */
  @JsonSerialize(converter = RiskFragilityPolicyLevelConverter.class)
  private RiskPolicyLevelEnum policyFragilityLevelName;

  /**
   * 风险策略名称
   */
  private String policyFragilityName;

  /**
   * 风险策略数量
   */
  private Long policyFragilityNum;

}
