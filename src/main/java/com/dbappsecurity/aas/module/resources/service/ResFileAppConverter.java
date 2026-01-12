package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import java.util.List;

/**
 * 资源文件大小转换器
 *
 * @author stream.shen
 * @ClassName ResFileSizeConverter.java
 * @createTime 2022/11/24 10:12:00
 */
public class ResFileAppConverter implements Converter<String> {

  @Override
  public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    List<String> appList =  CharSequenceUtil.split(value, StringPool.COMMA,0,true,true);
    if(CollectionUtil.size(appList)<=50){
      return new WriteCellData<>(value);
    }else {
      return new WriteCellData<>(CollectionUtil.join(CollectionUtil.sub(appList,0,50),StringPool.COMMA)+",......");
    }
  }

}
