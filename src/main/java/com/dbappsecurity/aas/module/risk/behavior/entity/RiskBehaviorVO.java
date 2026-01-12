package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险表 返回给前端的视图对象
 *
 * @author stream.shen
 * @createTime 2022/12/22 13:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class RiskBehaviorVO extends RiskBehavior {

  /**
   * 行为风险策略名称
   */
  private String policyBehaviorName;

  /**
   * 访问应用信息
   */
  @JsonIgnore
  private String appInfo;

  /**
   * 访问应用信息集合
   */
  private List<RiskBehaviorAccessAppInfo> appInfoList;

  /**
   * 策略类型
   * @see com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyBehaviorRiskTypeEnum
   */
  private String policyBehaviorRiskType;

  /**
   * 策略类型名称
   * @see com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyBehaviorRiskTypeEnum
   */
  private String policyBehaviorRiskTypeName;

}
