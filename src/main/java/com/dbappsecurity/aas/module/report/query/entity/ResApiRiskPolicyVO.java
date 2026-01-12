package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityHandleStatusConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityPolicyLevelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API脆弱性清单展示类
 *
 * @author zhen.li
 * @ClassName ResApiRiskPolicyVO.java
 * @createTime 2023/3/21 15:35:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResApiRiskPolicyVO implements Serializable {

  private static final long serialVersionUID = -7636764307343862186L;

  /**
   * 脆弱性风险ID
   */
  private String riskFragilityId;

  /**
   * 风险策略ID
   */
  private String policyFragilityId;

  /**
   * 脆弱性风险名称
   */
  private String policyFragilityName;

  /**
   * 风险策略等级
   */
  @JsonSerialize(converter = RiskFragilityPolicyLevelConverter.class)
  private RiskPolicyLevelEnum policyFragilityLevel;

  /**
   * 处置建议
   */
  private String policyFragilityHandleProposal;

  /**
   * 风险处理状态
   */
  @JsonSerialize(converter = RiskFragilityHandleStatusConverter.class)
  private RiskFragilityHandleStatusEnum riskFragilityCurrHandleStatus;

}
