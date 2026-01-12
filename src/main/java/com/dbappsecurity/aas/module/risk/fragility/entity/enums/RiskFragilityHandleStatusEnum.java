package com.dbappsecurity.aas.module.risk.fragility.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 脆弱性风险处理状态枚举值
 *
 * @author zhen.li
 * @ClassName RiskFragilityHandleStatusEnums.java
 * @createTime 2022/12/9 15:31:00
 */
@Getter
@AllArgsConstructor
public enum RiskFragilityHandleStatusEnum {

  UNHANDLED("unhandled", "未处理"),
  EXCLUDED("excluded", "已排除"),
  CONFIRMED("confirmed", "已确认"),
  ISSUED("issued", "已下发"),
  VERIFIABLE("verifiable", "可回归"),
  REPAIRED("repaired", "已修复");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }
}
