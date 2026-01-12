package com.dbappsecurity.aas.module.risk.fragility.entity.converter;

import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.fasterxml.jackson.databind.util.StdConverter;

/**
 * 脆弱性风险等级转换器
 *
 * @author zhen.li
 * @ClassName RiskFragilityPolicyLevelConverter.java
 * @createTime 2022/12/13 19:48:00
 */
public class RiskFragilityPolicyLevelConverter extends StdConverter<RiskPolicyLevelEnum, String> {

  @Override
  public String convert(RiskPolicyLevelEnum riskPolicyLevelEnum) {
    return riskPolicyLevelEnum.getDesc();
  }
}
