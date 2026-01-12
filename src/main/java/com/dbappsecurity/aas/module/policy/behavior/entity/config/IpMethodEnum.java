package com.dbappsecurity.aas.module.policy.behavior.entity.config;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author stream.shen
 * @ClassName IpMethodEnum.java
 * @createTime 2023/2/20 14:23:00
 */
@Getter
@AllArgsConstructor
public enum IpMethodEnum {
  ALL("all"),
  IP_DICT("ipDict"),
  IP_SPECIFY("ipSpecify");

  @EnumValue
  @JsonValue
  private final String value;

  @Override
  public String toString() {
    return this.value;
  }
}
