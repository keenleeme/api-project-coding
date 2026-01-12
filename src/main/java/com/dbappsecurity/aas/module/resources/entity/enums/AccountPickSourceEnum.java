package com.dbappsecurity.aas.module.resources.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账号提取配置来源枚举
 *
 * @author zhen.li
 * @ClassName AccountPickSourceEnum.java
 * @createTime 2022/8/26 10:06:00
 */
@Getter
@AllArgsConstructor
public enum AccountPickSourceEnum {

  /**
   * 自动设置
   */
  AUTO("auto", "自动设置"),
  /**
   * 用户添加
   */
  USER("user", "用户添加");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }
}
