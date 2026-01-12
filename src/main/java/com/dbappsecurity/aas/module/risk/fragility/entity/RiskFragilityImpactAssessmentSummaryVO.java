package com.dbappsecurity.aas.module.risk.fragility.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 脆弱性风险影响面评估总结
 *
 * @author zhen.li
 * @ClassName RiskFragilityImpactAssessmentSummaryVO.java
 * @createTime 2022/12/30 11:00:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityImpactAssessmentSummaryVO implements Serializable {

  private static final long serialVersionUID = -5098141838964361280L;

  /**
   * 总结等级
   */
  private String summaryLevel;

  /**
   * 统计总数
   */
  private Long totalNum;

  /**
   * 总结详情
   */
  private String summaryDetail;

}
