package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.io.unit.DataSizeUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

/**
 * 资源文件应用长度截断转换器
 *
 * @author stream.shen
 * @ClassName ResFileSizeConverter.java
 * @createTime 2022/11/24 10:12:00
 */
public class ResFileSizeConverter implements Converter<Long> {

  @Override
  public WriteCellData<?> convertToExcelData(Long value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    return new WriteCellData<>(DataSizeUtil.format(value));
  }

}
