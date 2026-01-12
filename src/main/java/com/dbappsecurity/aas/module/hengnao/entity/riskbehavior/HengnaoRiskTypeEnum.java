package com.dbappsecurity.aas.module.hengnao.entity.riskbehavior;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 恒脑风险类型枚举值
 *
 * @author zhen.li
 * @ClassName HengnaoRiskTypeEnum.java
 * @createTime 2024/10/22 15:43:00
 */
@Getter
@AllArgsConstructor
public enum HengnaoRiskTypeEnum {

  ACCOUNT_BRUTE_FORCE("1010000000000000003", "账号暴力破解"),
  ACCOUNT_RECEIVE_DATA_OVER_10000_IN_SINGLE_DAY("1010000000000000006", "账号单日获取数据条数超10000条");

  @JsonValue
  @EnumValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }
}
