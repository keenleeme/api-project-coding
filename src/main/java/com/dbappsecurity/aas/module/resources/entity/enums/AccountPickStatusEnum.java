package com.dbappsecurity.aas.module.resources.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账号提取配置状态枚举
 *
 * @author zhen.li
 * @ClassName AccountPickStatusEnum.java
 * @createTime 2022/8/25 20:28:00
 */
@Getter
@AllArgsConstructor
public enum AccountPickStatusEnum {

  /**
   * 启用
   */
  ENABLE("1", "启用"),
  /**
   * 禁用
   */
  DISABLE("0", "禁用");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  public Integer intValueOf() {
    return Integer.valueOf(this.value);
  }

  @Override
  public String toString() {
    return this.value;
  }

}
