package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityPolicyLevelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 脆弱性风险等级分布展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityLevelDistributionVO.java
 * @createTime 2022/12/13 19:52:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityLevelDistributionVO implements Serializable {

  private static final long serialVersionUID = 7802935857886419160L;

  /**
   * 脆弱性风险策略严重等级
   */
  private Integer policyFragilityLevel;

  /**
   * 脆弱性风险策略严重等级描述
   */
  @JsonSerialize(converter = RiskFragilityPolicyLevelConverter.class)
  private RiskPolicyLevelEnum policyFragilityLevelName;

  /**
   * 脆弱性风险策略严重等级数量
   */
  private Long policyFragilityLevelNum;

}
