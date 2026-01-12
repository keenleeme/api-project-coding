package com.dbappsecurity.aas.module.risk.fragility.entity.enums;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 脆弱性风险严重等级枚举
 *
 * @author zhen.li
 * @ClassName RiskFragilityPolicyLevelEnum.java
 * @createTime 2022/12/13 19:43:00
 */
@Getter
@AllArgsConstructor
public enum RiskPolicyLevelEnum {

  LOW(1, "低"),
  MIDDLE(2, "中"),
  HIGH(3, "高"),
  NONE(0, "无");

  @EnumValue
  @JsonValue
  private final Integer value;

  private final String desc;

  @Override
  public String toString() {
    return this.value.toString();
  }

  /**
   * 根据风险策略等级获取枚举
   *
   * @param value	风险策略等级
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum
   * @author zhen.li
   * @date 2023/8/2 16:24
  */
  public static RiskPolicyLevelEnum valueOf(Integer value) {
    List<RiskPolicyLevelEnum> riskPolicyLevelEnums = Arrays.stream(RiskPolicyLevelEnum.values())
        .filter(el -> el.getValue().equals(value)).collect(Collectors.toList());
    return CollUtil.isEmpty(riskPolicyLevelEnums) ? null : riskPolicyLevelEnums.get(0);
  }
}
