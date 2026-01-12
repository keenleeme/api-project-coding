package com.dbappsecurity.aas.module.risk.fragility.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 脆弱性风险AI攻击行为枚举
 *
 * @author zhen.li
 * @ClassName RiskFragilityAiInterpretationMaliciousEnum.java
 * @createTime 2024/4/28 17:17:00
 */
@Getter
@AllArgsConstructor
public enum RiskFragilityAiInterpretationMaliciousEnum {

  UNKNOWN(0, "待人工研判", "unknow"),
  NORMAL(1, "误报", "false"),
  MALICIOUS(2, "真实", "true");

  @EnumValue
  @JsonValue
  private final Integer value;

  private final String desc;

  private final String enDesc;

  @Override
  public String toString() {
    return this.value.toString();
  }

  public static RiskFragilityAiInterpretationMaliciousEnum fromValue(Integer value) {
    for (RiskFragilityAiInterpretationMaliciousEnum maliciousEnum : RiskFragilityAiInterpretationMaliciousEnum.values()) {
      if (maliciousEnum.value.equals(value)) {
        return maliciousEnum;
      }
    }
    return RiskFragilityAiInterpretationMaliciousEnum.UNKNOWN;
  }

  public static Integer getValue(String isRightStrategy) {
    for (RiskFragilityAiInterpretationMaliciousEnum successEnum : RiskFragilityAiInterpretationMaliciousEnum.values()) {
      if (successEnum.getEnDesc().equals(isRightStrategy)) {
        return successEnum.getValue();
      }
    }
    return RiskFragilityAiInterpretationMaliciousEnum.UNKNOWN.getValue();
  }

  public static RiskFragilityAiInterpretationMaliciousEnum getByDesc(String desc) {
    for (RiskFragilityAiInterpretationMaliciousEnum successEnum : RiskFragilityAiInterpretationMaliciousEnum.values()) {
      if (successEnum.getDesc().equals(desc)) {
        return successEnum;
      }
    }
    return RiskFragilityAiInterpretationMaliciousEnum.UNKNOWN;
  }

}
