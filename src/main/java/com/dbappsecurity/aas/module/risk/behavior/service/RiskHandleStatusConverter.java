package com.dbappsecurity.aas.module.risk.behavior.service;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;

/**
 * 风险处置状态excel转换器
 *
 * @author stream.shen
 * @ClassName RiskHandleStatusConverter.java
 * @createTime 2023/1/29 18:56:00
 */
public class RiskHandleStatusConverter implements Converter<RiskBehaviorHandleStatusEnum> {

  @Override
  public WriteCellData<?> convertToExcelData(RiskBehaviorHandleStatusEnum value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    return new WriteCellData<>(value.getDesc());
  }
}
