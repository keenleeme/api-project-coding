package com.dbappsecurity.aas.module.hengnao.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 恒脑API描述枚举
 *
 * @author zhen.li
 * @ClassName HengnaoApiDescEnum.java
 * @createTime 2024/4/15 13:47:00
 */
@Getter
@AllArgsConstructor
public enum HengnaoApiDescEnum {

  CHECK_VULNERABILITY("checkVulnerability", "检查脆弱性"),
  RISK_FRAGILITY_JUDGE("riskFragilityJudge", "脆弱性风险研判-智能体"),
  RISK_BEHAVIOR_JUDGE("riskBehaviorJudge", "行为风险研判"),
  API_JUDGE("apiJudge", "API研判"),
  API_MARK("apiMark", "API打标"),
  API_AGGREGATE("apiAggregate", "API聚合");

  @JsonValue
  @EnumValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }
}
