package com.dbappsecurity.aas.module.risk.fragility.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 脆弱性风险影响面评估展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityImpactAssessmentVO.java
 * @createTime 2022/12/30 10:59:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityImpactAssessmentVO implements Serializable {

  private static final long serialVersionUID = -3623175367750504112L;

  /**
   * 脆弱性风险影响面评估总结
   */
  private RiskFragilityImpactAssessmentSummaryVO impactAssessmentSummary;

  /**
   * 脆弱性风险影响面评估柱状图集合
   */
  private List<RiskFragilityImpactAssessmentBarVO> impactAssessmentBars;

}
