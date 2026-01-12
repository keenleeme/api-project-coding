package com.dbappsecurity.aas.module.resources.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API合并策略配置类型枚举
 *
 * @author zhen.li
 * @ClassName ResApiMergePolicyClassEnum.java
 * @createTime 2023/7/3 16:20:00
 */
@Getter
@AllArgsConstructor
public enum ResApiMergePolicyClassEnum {

  REGEX("regex"),
  KEYWORD("keyword");

  @EnumValue
  @JsonValue
  private final String value;

  @Override
  public String toString() {
    return this.value;
  }
}
