package com.dbappsecurity.aas.module.audit.log.entity.excel;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.alibaba.fastjson.JSONObject;
import java.util.Map.Entry;
import lombok.extern.slf4j.Slf4j;

/**
 * 日志 请求头字符串转换器
 *
 * @author stream.shen
 * @ClassName LogHeaderConverter.java
 * @createTime 2024/10/18 16:24:00
 */
@Slf4j
public class LogHeaderConverter implements Converter<String> {

  @Override
  public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    StringBuilder result = new StringBuilder();
    try {
      JSONObject jsonObject = JSONObject.parseObject(value);
      for (Entry<String, Object> entry : jsonObject.entrySet()) {
        result.append(entry.getKey())
            .append(":")
            .append(entry.getValue())
            .append(" ");
      }
    }catch (Exception e){
      log.warn("日志 请求头字符串转换 异常，默认返回空",e);
    }
    return new WriteCellData<>(result.substring(0,Math.min(1000,result.length())));
  }

}
