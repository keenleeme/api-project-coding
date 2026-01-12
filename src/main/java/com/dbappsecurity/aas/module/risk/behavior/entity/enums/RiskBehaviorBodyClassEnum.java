package com.dbappsecurity.aas.module.risk.behavior.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 行为风险主体信息类别枚举
 *
 * @author stream.shen
 * @ClassName RiskBehaviorBodyClassEnum.java
 * @createTime 2022/12/27 17:24:00
 */
@Getter
@AllArgsConstructor
public enum RiskBehaviorBodyClassEnum {

  NONE("",""),
  IP("ip", "IP"),
  API("api", "API"),
  IP_API("ipApi", "IP+API"),
  ACCOUNT("account", "账号"),
  ACCOUNT_API("accountApi", "账号+API"),
  DATA_TAG("dataTag","数据");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

}
