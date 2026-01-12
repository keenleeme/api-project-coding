package com.dbappsecurity.aas.module.policy.behavior.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.DataEyeRuleTypeEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 行为风险策略表分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2022/12/21 17:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyBehaviorQuery {

  /**
   * 行为风险策略名称(左右模糊)
   */
  @LikeEscape
  private String policyBehaviorName;

  /**
   * 行为风险策略状态：disable未启用，enable启用(英文逗号隔开)
   */
  @CommaList
  private String policyBehaviorStatus;

  /**
   * 行为风险策略等级：1低风险，2中风险，3高风险(英文逗号隔开)
   */
  @CommaList
  private String policyBehaviorLevel;

  /**
   * 行为风险策略来源：system系统内置，user用户添加(英文逗号隔开)
   */
  @CommaList
  private String policyBehaviorSource;

  /**
   * 行为风险策略类型 aas, dataEye
   */
  private DataEyeRuleTypeEnum policyBehaviorType;

  /**
   * 策略类型
   * @see com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyBehaviorRiskTypeEnum
   */
  private String policyBehaviorRiskType;

  /**
   * 行为风险策略主键ID(英文逗号间隔)
   */
  @CommaList
  private String policyBehaviorId;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
