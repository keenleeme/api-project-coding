package com.dbappsecurity.aas.module.risk.fragility.entity.converter;

import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;
import com.fasterxml.jackson.databind.util.StdConverter;

/**
 * 行为风险处理状态枚举转换器
 *
 * @author stream.shen
 * @ClassName RiskBehaviorHandleStatusConverter.java
 * @createTime 2023/2/17 17:17:00
 */
public class RiskBehaviorHandleStatusConverter extends StdConverter<RiskBehaviorHandleStatusEnum,String> {

  @Override
  public String convert(RiskBehaviorHandleStatusEnum riskBehaviorHandleStatusEnum) {
    return riskBehaviorHandleStatusEnum.getDesc();
  }
}
