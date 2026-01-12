package com.dbappsecurity.aas.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 来源枚举
 *
 * @author stream.shen
 * @ClassName SourceEnum.java
 * @createTime 2022/4/28 15:54:00
 */
@Getter
@AllArgsConstructor
public enum SourceEnum {
  /**
   * 空数据
   */
  NONE(""),
  /**
   * 来源：系统内置
   */
  SYSTEM("system"),
  /**
   * 来源：用户添加
   */
  USER("user");

  @EnumValue
  @JsonValue
  private final String value;

  @Override
  public String toString() {
    return this.value;
  }
}
