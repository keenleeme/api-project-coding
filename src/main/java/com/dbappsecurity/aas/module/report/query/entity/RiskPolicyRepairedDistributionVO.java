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
 * 风险策略修复分布展示类
 *
 * @author zhen.li
 * @ClassName RiskPolicyRepairedDistributionVO.java
 * @createTime 2023/3/13 11:47:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskPolicyRepairedDistributionVO implements Serializable {

  private static final long serialVersionUID = 3916534023001964499L;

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
   * 风险策略修复严重等级
   */
  private String riskPolicyLevelRepairedName;

  /**
   * 风险策略处理数量
   */
  private Long riskPolicyHandledNum;

  /**
   * 风险策略修复数量
   */
  private Long riskPolicyRepairedNum;

  /**
   * 风险策略修复占比
   */
  private BigDecimal riskPolicyRepairedRate;

}
