package com.dbappsecurity.aas.module.risk.behavior.service;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;

/**
 * 脆弱性风险严重等级枚举excel转换器
 *
 * @author stream.shen
 * @ClassName RiskPolicyLevelConverter.java
 * @createTime 2023/1/29 18:58:00
 */
public class RiskPolicyLevelConverter implements Converter<RiskPolicyLevelEnum> {

  @Override
  public WriteCellData<?> convertToExcelData(RiskPolicyLevelEnum value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    return new WriteCellData<>(value.getDesc());
  }
}
