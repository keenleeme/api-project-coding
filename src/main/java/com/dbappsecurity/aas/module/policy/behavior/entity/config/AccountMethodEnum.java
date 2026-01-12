package com.dbappsecurity.aas.module.policy.behavior.entity.config;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author stream.shen
 * @ClassName AccountMethodEnum.java
 * @createTime 2023/2/20 14:24:00
 */
@Getter
@AllArgsConstructor
public enum AccountMethodEnum {
  /**
   * 空数据
   */
  NONE(""),
  /**
   * 所有
   */
  ALL("all"),
  /**
   * 指定accountId 来自resAccount
   */
  ACCOUNT_SPECIFY("accountSpecify");

  @EnumValue
  @JsonValue
  private final String value;

  @Override
  public String toString() {
    return this.value;
  }
}
