package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityPolicyLevelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险等级分布视图类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorLevelDistributionVO.java
 * @createTime 2022/12/28 15:19:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorLevelDistributionVO implements Serializable {

  /**
   * 行为风险策略严重等级
   */
  private RiskPolicyLevelEnum policyBehaviorLevel;

  /**
   * 行为风险策略严重等级名称
   */
  @JsonSerialize(converter = RiskFragilityPolicyLevelConverter.class)
  private RiskPolicyLevelEnum policyBehaviorLevelName;

  /**
   * 行为风险策略严重等级数量
   */
  private Long policyBehaviorLevelNum;

}
