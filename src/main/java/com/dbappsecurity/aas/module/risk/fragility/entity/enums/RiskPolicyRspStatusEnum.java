package com.dbappsecurity.aas.module.risk.fragility.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态枚举
 *
 * @author lxq
 * @ClassName RspStatusEnum.java
 * @createTime 2023/6/16 10:06:00
 */
@Getter
@AllArgsConstructor
public enum RiskPolicyRspStatusEnum {

  /**
   * 空数据
   */
  SUCCESS(1,"成功"),
  /**
   * 策略状态：启用
   */
  FAIL(0,"失败"),

  /**
   * 策略状态：禁用
   */
  DISABLE(2,"尝试");

  /**
   * 状态值
   */
  @EnumValue
  @JsonValue
  private final String  value;

  private final Integer rspSuccess;
  RiskPolicyRspStatusEnum(Integer rspSuccess, String value) {
    this.rspSuccess = rspSuccess;
    this.value = value;
  }
  /**
   * 获取状态文本
   * @param rspSuccess 返回状态
   * @return
   */
  public static String getValue(Integer rspSuccess) {
    for (RiskPolicyRspStatusEnum type : values()) {
      if (type.rspSuccess.equals(rspSuccess)) {
        return type.value;
      }
    }
    return null;
  }
  @Override
  public String toString() {
    return this.value;
  }
}
