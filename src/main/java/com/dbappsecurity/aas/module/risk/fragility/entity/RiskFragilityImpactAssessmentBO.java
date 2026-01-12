package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityImpactAssessmentEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 脆弱性风险影响面评估业务类
 *
 * @author zhen.li
 * @ClassName RiskFragilityImpactAssessmentBO.java
 * @createTime 2022/12/30 11:22:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityImpactAssessmentBO implements Serializable {

  private static final long serialVersionUID = 3801813961751585382L;

  /**
   * 脆弱性风险ID
   */
  @NotBlank(message = "脆弱性风险ID不能为空")
  private String riskFragilityId;

  /**
   * 脆弱性风险影响面评估枚举
   */
  @NotNull(message = "脆弱性风险影响面评估枚举不能为空")
  private RiskFragilityImpactAssessmentEnum riskFragilityImpactAssessmentEnum;

}
