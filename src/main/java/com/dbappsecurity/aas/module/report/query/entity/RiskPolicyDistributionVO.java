package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityPolicyLevelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 风险策略分布展示类
 *
 * @author zhen.li
 * @ClassName RiskPolicyDistributionVO.java
 * @createTime 2023/3/13 11:47:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskPolicyDistributionVO implements Serializable {

  private static final long serialVersionUID = 2716927008737060500L;

  /**
   * 风险策略名称
   */
  private String riskPolicyName;

  /**
   * 风险策略严重等级
   */
  @JsonSerialize(converter = RiskFragilityPolicyLevelConverter.class)
  private RiskPolicyLevelEnum riskPolicyLevelName;

  /**
   * 风险策略数量
   */
  private Long riskPolicyNum;

  /**
   * 风险策略占比
   */
  private BigDecimal riskPolicyRate;

}
