package com.dbappsecurity.aas.module.policy.behavior.entity.config;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 行为风险策略主体信息类别枚举
 *
 * @author stream.shen
 * @ClassName PolicyBehaviorBodyClassEnum.java
 * @createTime 2023/2/20 14:22:00
 */
@Getter
@AllArgsConstructor
public enum PolicyBehaviorBodyClassEnum {
  IP("ip", "IP"),
  ACCOUNT("account", "账号"),
  DATA_TAG("dataTag","数据"),
  API("api","API");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }
}
