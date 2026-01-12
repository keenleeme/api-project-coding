package com.dbappsecurity.aas.module.system.filterRule.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 过滤规则分类枚举
 *
 * @author zhen.li
 * @ClassName FilterRuleClassEnum.java
 * @createTime 2022/9/2 9:59:00
 */
@Getter
@AllArgsConstructor
public enum FilterRuleClassEnum {

  /**
   * 黑名单
   */
  BLACK("black", "过滤流量"),
  /**
   * 白名单
   */
  WHITE("white", "审计流量");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }
}
