package com.dbappsecurity.aas.common.json;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.databind.util.StdConverter;

/**
 * 将json格式的字符串转变为Json对象的转换器
 *
 * @author stream.shen
 * @ClassName JsonStr2ObjectConverter.java
 * @createTime 2022/5/9 10:29:00
 */
public class JsonStr2ObjectConverter extends StdConverter<String, Object> {

  @Override
  public Object convert(String value) {

    if (CharSequenceUtil.isBlank(value)) {
      return null;
    }

    if (JSONUtil.isTypeJSONObject(value)) {
      return JSONUtil.parseObj(value);
    } else if (JSONUtil.isTypeJSONArray(value)) {
      return JSONUtil.parseArray(value);
    } else {
      return value;
    }
  }
}
