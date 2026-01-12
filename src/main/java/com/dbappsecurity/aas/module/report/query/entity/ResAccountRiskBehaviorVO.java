package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskBehaviorHandleStatusConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityPolicyLevelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号行为清单展示类
 *
 * @author zhen.li
 * @ClassName ResAccountRiskVO.java
 * @createTime 2023/3/21 15:35:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountRiskBehaviorVO implements Serializable {

  private static final long serialVersionUID = -7638599366270699833L;

  /**
   * 风险策略
   */
  private String policyBehaviorName;

  /**
   * 风险等级
   */
  @JsonSerialize(converter = RiskFragilityPolicyLevelConverter.class)
  private RiskPolicyLevelEnum policyBehaviorLevel;

  /**
   * 命中数
   */
  private Long riskBehaviorHitNum;

  /**
   * 数据标签数据量
   */
  private Long riskBehaviorDataTagNum;

  /**
   * 风险策略处理信息
   */
  @JsonSerialize(converter = RiskBehaviorHandleStatusConverter.class)
  private RiskBehaviorHandleStatusEnum riskBehaviorCurrHandleStatus;

}
