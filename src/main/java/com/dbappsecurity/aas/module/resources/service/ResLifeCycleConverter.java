package com.dbappsecurity.aas.module.resources.service;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;

/**
 * 资源生命周期excel转换器
 *
 * @author stream.shen
 * @ClassName ResLifeCycleConverter.java
 * @createTime 2022/11/23 17:27:00
 */
public class ResLifeCycleConverter implements Converter<ResLifeCycleEnum> {

  @Override
  public WriteCellData<?> convertToExcelData(ResLifeCycleEnum value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    return new WriteCellData<>(value.getDesc());
  }
}
