package com.dbappsecurity.aas.common.json;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.util.StdConverter;

/**
 * 将对象转变为json格式字符串的转换器
 *
 * @author stream.shen
 * @ClassName Object2StrConverter.java
 * @createTime 2022/5/9 9:56:00
 */
public class Object2JsonStrConverter extends StdConverter<Object, String> {

  @Override
  public String convert(Object value) {
    return JSONUtil.toJsonStr(value);
  }
}
