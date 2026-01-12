package com.dbappsecurity.aas.module.resources.service;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;

/**
 * 资源状态excel转换器
 *
 * @author stream.shen
 * @ClassName ResAppStatusConverter.java
 * @createTime 2022/11/23 17:21:00
 */
public class ResStatusConverter implements Converter<ResStatusEnum> {



  @Override
  public WriteCellData<?> convertToExcelData(ResStatusEnum value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    return new WriteCellData<>(value.getDesc());
  }
}
