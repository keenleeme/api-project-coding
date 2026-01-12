package com.dbappsecurity.aas.module.risk.fragility.entity.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;

/**
 * 脆弱性风险策略严重等级Excel转换器
 *
 * @author zhen.li
 * @ClassName RiskFragilityPolicyLevelExcelConverter.java
 * @createTime 2023/1/4 9:54:00
 */
public class RiskFragilityPolicyLevelExcelConverter implements Converter<RiskPolicyLevelEnum> {

  /**
   * 把Java实体转换成excel对象
   *
   * @param value               Java Data.NotNull.
   * @param contentProperty     Content property.Nullable.
   * @param globalConfiguration Global configuration.NotNull.
   * @return Data to put into a Excel
   * @throws Exception Exception.
   */
  @Override
  public WriteCellData<?> convertToExcelData(RiskPolicyLevelEnum value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
    return new WriteCellData<>(value.getDesc());
  }
}
