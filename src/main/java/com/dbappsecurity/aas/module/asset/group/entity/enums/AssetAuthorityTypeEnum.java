package com.dbappsecurity.aas.module.asset.group.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 资产授权类型枚举值
 *
 * @author zhen.li
 * @ClassName AssetAuthorityTypeEnum.java
 * @createTime 2024/7/15 20:22:00
 */
@Getter
@AllArgsConstructor
public enum AssetAuthorityTypeEnum {

  ALL("all", "全部资产"),
  PORTION("portion", "部分资产"),
  NONE("none", "无资产");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }
}
