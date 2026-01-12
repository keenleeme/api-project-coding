package com.dbappsecurity.aas.common.json;


import cn.hutool.core.text.CharSequenceUtil;

/**
 * JSON反序列化逗号分隔的列表值转换器：规整列表格式，去掉多余的逗号、逗号前后的空格等字符，如果规整后没有元素，则置为null
 *
 * @author spike.wang
 * @ClassName CommaListConverter.java
 * @createTime 2022/5/6 14:52:00
 */
public class LikeEscapeConverter extends CommaListConverter {

  @Override
  public String convert(String value) {
    String str = CharSequenceUtil.replace(value,"%","\\%");
    str = CharSequenceUtil.replace(str,"_","\\_");
    str = CharSequenceUtil.replace(str,"[","\\[");
    str = CharSequenceUtil.replace(str,"]","\\]");
    str = CharSequenceUtil.replace(str,"^","\\^");
    str = CharSequenceUtil.replace(str,"!","\\!");
    return super.convert(str);
  }

}
