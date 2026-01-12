package com.dbappsecurity.aas.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 开启关闭状态枚举
 *
 * @author stream.shen
 * @ClassName PolicyStatusEnum.java
 * @createTime 2023/2/2 10:06:00
 */
@Getter
@AllArgsConstructor
public enum StatusEnum {

  /**
   * 空数据
   */
  NONE(""),
  /**
   * 策略状态：启用
   */
  ENABLE("enable"),

  /**
   * 策略状态：禁用
   */
  DISABLE("disable");

  /**
   * 状态值
   */
  @EnumValue
  @JsonValue
  private final String value;

  @Override
  public String toString() {
    return this.value;
  }
}
