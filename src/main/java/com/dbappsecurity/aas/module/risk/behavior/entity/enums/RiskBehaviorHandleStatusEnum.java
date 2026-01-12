package com.dbappsecurity.aas.module.risk.behavior.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 行为风险处理状态枚举
 *
 * @author stream.shen
 * @ClassName RiskBehaviorHandleStatusEnum.java
 * @createTime 2022/12/26 15:31:00
 */
@Getter
@AllArgsConstructor
public enum RiskBehaviorHandleStatusEnum {


  UNHANDLED("unhandled", "未处理"),
  OBSERVE("observe","观察中"),
  EXCLUDED("excluded", "已排除"),
  CONFIRMED("confirmed", "已确认");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }


}
