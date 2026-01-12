package com.dbappsecurity.aas.common.json;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.ArrayList;
import java.util.List;

/**
 * 将英文逗号分隔拼接的字符串转换为集合对象 转换器
 *
 * @author stream.shen
 * @ClassName CommaStr2CollectionConverter.java
 * @createTime 2022/5/9 15:12:00
 */
public class CommaStr2ListConverter extends StdConverter<String, List<Object>> {

  @Override
  public List<Object> convert(String value) {
    List<Object> list = new ArrayList<>(0);
    if (CharSequenceUtil.isNotBlank(value)) {
      list.addAll(CharSequenceUtil.split(value, StringPool.COMMA, 0, true, true));
    }
    return list;
  }
}
