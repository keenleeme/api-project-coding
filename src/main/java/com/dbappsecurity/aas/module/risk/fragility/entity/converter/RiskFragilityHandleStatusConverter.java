package com.dbappsecurity.aas.module.risk.fragility.entity.converter;

import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import com.fasterxml.jackson.databind.util.StdConverter;

/**
 * 脆弱性风险处理状态转换器
 *
 * @author zhen.li
 * @ClassName RiskFragilityHandleStatusConverter.java
 * @createTime 2022/12/9 15:45:00
 */
public class RiskFragilityHandleStatusConverter extends StdConverter<RiskFragilityHandleStatusEnum, String> {

  @Override
  public String convert(RiskFragilityHandleStatusEnum riskFragilityHandleStatusEnum) {
    return riskFragilityHandleStatusEnum.getDesc();
  }
}
