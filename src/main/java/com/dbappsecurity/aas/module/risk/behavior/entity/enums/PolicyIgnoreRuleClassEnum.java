package com.dbappsecurity.aas.module.risk.behavior.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 策略例外规则类别枚举
 *
 * @author stream.shen
 * @ClassName PolicyIgnoreRuleClassEnum.java
 * @createTime 2022/12/29 15:06:00
 */
@Getter
@AllArgsConstructor
public enum PolicyIgnoreRuleClassEnum {


  IP("ip", "IP"),
  ACCOUNT("account", "账号"),
  APP("app", "应用"),
  API("api", "API");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

}
