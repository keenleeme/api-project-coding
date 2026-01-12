package com.dbappsecurity.aas.module.resources.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 启停用状态枚举类
 *
 * @author zhen.li
 * @ClassName EnableStatusEnum.java
 * @createTime 2023/2/15 10:49:00
 */
@Getter
@AllArgsConstructor
public enum EnableStatusEnum {

  /**
   * 启用
   */
  ENABLE("enable", "启用"),
  /**
   * 禁用
   */
  DISABLE("disable", "停用");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

  public static EnableStatusEnum getValueByDesc(String desc) {
    for (EnableStatusEnum statusEnum : EnableStatusEnum.values()) {
      if (statusEnum.getDesc().equals(desc)) {
        return statusEnum;
      }
    }
    return DISABLE;
  }

}
