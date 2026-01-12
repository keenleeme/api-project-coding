package com.dbappsecurity.aas.module.audit.log.entity.excel;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.util.Pair;

/**
 * 原始日志rspTime字段excel转换器
 * @author stream.shen
 * @ClassName LogRspTimeConverter.java
 * @createTime 2024/10/18 15:35:00
 */
public class LogRspTimeConverter implements Converter<String> {

  private static final List<Pair<String,Long>> TIME_CONVERT_BASE_LIST = new ArrayList<>();

  static {
    TIME_CONVERT_BASE_LIST.add(Pair.of("微秒",1L));
    TIME_CONVERT_BASE_LIST.add(Pair.of("毫秒",1000L));
    TIME_CONVERT_BASE_LIST.add(Pair.of("秒",1000L));
    TIME_CONVERT_BASE_LIST.add(Pair.of("分钟",60L));
    TIME_CONVERT_BASE_LIST.add(Pair.of("小时",60L));
  }

  @Override
  public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) throws Exception {
    String result = "0微秒";
    if(CharSequenceUtil.isNotBlank(value)&&CharSequenceUtil.isNumeric(value)){
      Double rspTime = Double.parseDouble(value);
      Pair<String,Long> prePair = TIME_CONVERT_BASE_LIST.get(0);
      for (Pair<String, Long> pair : TIME_CONVERT_BASE_LIST) {

        double temp = rspTime/pair.getSecond();
        if(temp < 1){
          result = String.format("%.3f",rspTime) + prePair.getFirst();
          break;
        }else {
          rspTime = temp;
        }
        prePair = pair;
      }
    }
    return new WriteCellData<>(result);
  }

}
