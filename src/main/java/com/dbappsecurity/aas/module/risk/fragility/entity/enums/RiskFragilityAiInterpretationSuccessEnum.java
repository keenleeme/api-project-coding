package com.dbappsecurity.aas.module.risk.fragility.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 脆弱性风险AI攻击成功枚举
 *
 * @author zhen.li
 * @ClassName RiskFragilityAiInterpretationSuccessEnum.java
 * @createTime 2024/4/28 17:17:00
 */
@Getter
@AllArgsConstructor
public enum RiskFragilityAiInterpretationSuccessEnum {

  SUCCESS(0, "成功"),
  FAIL(1, "失败"),
  UNKNOWN(2, "待人工研判");

  @EnumValue
  @JsonValue
  private final Integer value;

  private final String desc;

  @Override
  public String toString() {
    return this.value.toString();
  }

  public static RiskFragilityAiInterpretationSuccessEnum fromValue(Integer value) {
    for (RiskFragilityAiInterpretationSuccessEnum successEnum : RiskFragilityAiInterpretationSuccessEnum.values()) {
      if (successEnum.value.equals(value)) {
        return successEnum;
      }
    }
    return RiskFragilityAiInterpretationSuccessEnum.UNKNOWN;
   }

}
