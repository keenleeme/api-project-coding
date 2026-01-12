package com.dbappsecurity.aas.module.audit.log.entity.excel;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import java.util.List;

/**
 * 原始日志reqLine字段excel转换器
 * @author stream.shen
 * @ClassName ReqLineConverter.java
 * @createTime 2024/10/18 16:26:00
 */
public class LogReqLineConverter implements Converter<String> {

  @Override
  public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    String result = StringPool.EMPTY;
    if(CharSequenceUtil.isNotBlank(value)){
      List<String> splitReqLine = CharSequenceUtil.split(value," ");
      if(splitReqLine.size() == 3){
        result = splitReqLine.get(2);
      }
    }
    return new WriteCellData<>(result);
  }

}
