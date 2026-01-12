package com.dbappsecurity.aas.module.policy.behavior.entity.config;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * DataEye版本策略类型枚举类
 *
 * @author zhen.li
 * @ClassName DataEyeRuleTypeEnum.java
 * @createTime 2023/6/21 10:50:00
 */
@Getter
@AllArgsConstructor
public enum DataEyeRuleTypeEnum {
  AAS("aas"),
  DATA_EYE("dataEye");

  @EnumValue
  @JsonValue
  private final String value;

  @Override
  public String toString() {
    return this.value;
  }
}
