package com.dbappsecurity.aas.module.risk.fragility.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 风险策略类型枚举值
 *
 * @author zhen.li
 * @ClassName RiskFragilityPolicyClassEnum.java
 * @createTime 2022/12/19 15:09:00
 */
@Getter
@AllArgsConstructor
public enum PolicyClassEnum {

  FRAGILITY("fragility", "脆弱性风险策略"),
  BEHAVIOR("behavior", "行为风险策略");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;


  @Override
  public java.lang.String toString() {
    return this.value;
  }
}
