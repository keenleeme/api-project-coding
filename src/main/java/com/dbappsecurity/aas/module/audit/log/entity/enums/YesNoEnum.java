package com.dbappsecurity.aas.module.audit.log.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * yes 或 no 枚举
 *
 * @author stream.shen
 * @ClassName IsAlarmEnum.java
 * @createTime 2022/4/28 16:49:00
 */
@Getter
@AllArgsConstructor
public enum YesNoEnum {
  /**
   * 否定
   */
  NO(0),
  /**
   * 肯定
   */
  YES(1);

  @EnumValue
  @JsonValue
  private final Integer value;

  public static YesNoEnum getByValue(Integer value){
    switch (value){
      case 0:return NO;
      case 1:return YES;
      default:return null;
    }
  }

  @Override
  public String toString() {
    return String.valueOf(value);
  }
}
