package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 资源文件应用状态截断转换器
 *
 * @author stream.shen
 * @ClassName ResFileSizeConverter.java
 * @createTime 2022/11/24 10:12:00
 */
public class ResFileAppStatusConverter implements Converter<String> {

  @Override
  public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    List<String> appStatusList = CharSequenceUtil.split(value, StringPool.COMMA, 0, true, true);
    String result;
    if (CollectionUtil.size(appStatusList) <= 50) {
      result = appStatusList.stream().map(this::map).collect(Collectors.joining(StringPool.COMMA));
    } else {
      result = CollectionUtil.sub(appStatusList, 0, 50).stream().map(this::map).collect(Collectors.joining(StringPool.COMMA))
              + ",......";
    }
    return new WriteCellData<>(result);
  }

  private String map(String value) {
    if (CharSequenceUtil.equals(ResStatusEnum.UN_IMPORTANT.getValue(), value)) {
      return ResStatusEnum.UN_IMPORTANT.getDesc();
    } else if (CharSequenceUtil.equals(ResStatusEnum.CONFIRMED.getValue(), value)) {
      return ResStatusEnum.CONFIRMED.getDesc();
    } else if (CharSequenceUtil.equals(ResStatusEnum.PIVOTAL.getValue(), value)) {
      return ResStatusEnum.PIVOTAL.getDesc();
    } else if (CharSequenceUtil.equals(ResStatusEnum.UNIDENTIFIED.getValue(), value)) {
      return ResStatusEnum.UNIDENTIFIED.getDesc();
    } else {
      return ResStatusEnum.NONE.getDesc();
    }
  }

}
