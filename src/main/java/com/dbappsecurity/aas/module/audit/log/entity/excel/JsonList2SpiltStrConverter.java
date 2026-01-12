package com.dbappsecurity.aas.module.audit.log.entity.excel;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import lombok.extern.slf4j.Slf4j;

/**
 * 字符集合转拼接字符串excel转换器
 *
 * @author stream.shen
 * @ClassName List2StrConverter.java
 * @createTime 2024/10/18 15:29:00
 */
@Slf4j
public class JsonList2SpiltStrConverter implements Converter<String> {

  @Override
  public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    String result;
    try {
      result = CollectionUtil.join(JSONArray.parseArray(value,String.class),"、");
    }catch (Exception e){
      log.warn("字符集合转拼接字符串 异常，默认返回空",e);
      result =  StringPool.EMPTY;
    }
    return new WriteCellData<>(result);
  }

}
