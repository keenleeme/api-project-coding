package com.dbappsecurity.aas.common.json;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.List;

/**
 * 数组json字符串转集合转换器
 *
 * @author stream.shen
 * @ClassName JsonArray2ListConverter.java
 * @createTime 2022/11/14 16:57:00
 */
public class JsonArray2StrListConverter extends StdConverter<String, List<String>> {

  @Override
  public List<String> convert(String s) {
    if(JSONUtil.isTypeJSONArray(s)){
      return JSONUtil.toList(s, String.class);
    }else {
      return CollectionUtil.empty(List.class);
    }
  }
}
