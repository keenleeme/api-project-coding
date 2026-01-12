package com.dbappsecurity.aas.common.json;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.List;

/**
 * JSON反序列化逗号分隔的列表值转换器：规整列表格式，去掉多余的逗号、逗号前后的空格等字符，如果规整后没有元素，则置为null
 *
 * @author spike.wang
 * @ClassName CommaListConverter.java
 * @createTime 2022/5/6 14:52:00
 */
public class CommaListConverter extends StdConverter<String, String> {

  @Override
  public String convert(String value) {
    List<String> splitList = CharSequenceUtil.split(value, ',', true, true);

    return CollUtil.isEmpty(splitList) ? null : String.join(",", splitList);
  }
}
