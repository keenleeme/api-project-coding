package com.dbappsecurity.aas.module.risk.fragility.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 脆弱性风险影响面评估枚举类
 *
 * @author zhen.li
 * @ClassName RiskFragilityImpactAssessmentEnum.java
 * @createTime 2022/12/30 11:09:00
 */
@Getter
@AllArgsConstructor
public enum RiskFragilityImpactAssessmentEnum {

  API_VISIT_NUM("apiVisitNum", "访问量"),
  API_NO_REPEAT_DATA_VOLUME("apiNoRepeatDataVolume", "去重数据量"),
  DATA_TAG_NAME("dataTagName", "数据标签"),
  API_SRC_DOMAIN("apiSrcDomain", "访问域");

  @JsonValue
  @EnumValue
  private final String value;

  private final String desc;

  @Override
  public java.lang.String toString() {
    return this.value;
  }
}
