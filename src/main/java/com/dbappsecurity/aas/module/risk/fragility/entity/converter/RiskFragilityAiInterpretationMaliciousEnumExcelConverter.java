package com.dbappsecurity.aas.module.risk.fragility.entity.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityAiInterpretationMaliciousEnum;

/**
 * 脆弱性风险AI攻击行为枚举转换器
 *
 * @author stream.shen
 * @ClassName RiskBehaviorHandleStatusConverter.java
 * @createTime 2023/2/17 17:17:00
 */
public class RiskFragilityAiInterpretationMaliciousEnumExcelConverter implements
    Converter<RiskFragilityAiInterpretationMaliciousEnum> {

  /**
   * 将Java对象转换成excel对象
   *
   * @param value               Java Data.NotNull.
   * @param contentProperty     Content property.Nullable.
   * @param globalConfiguration Global configuration.NotNull.
   *
   * @return Data to put into a Excel
   *
   * @throws Exception Exception.
   */
  @Override
  public WriteCellData<?> convertToExcelData(RiskFragilityAiInterpretationMaliciousEnum value,
      ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
    return new WriteCellData<>(value.getDesc());
  }
}
