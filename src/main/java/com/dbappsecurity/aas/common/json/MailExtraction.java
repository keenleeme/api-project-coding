package com.dbappsecurity.aas.common.json;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.StrPool;
import com.dbappsecurity.aas.common.json.MailExtraction.MailExtractionConvertor;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 邮件地址提取
 *
 * @author stream.shen
 * @ClassName MailExtraction.java
 * @createTime 2022/7/1 11:46:00
 */
@JacksonAnnotationsInside
@JsonSerialize(converter = MailExtractionConvertor.class, contentConverter = MailExtractionConvertor.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface MailExtraction {


  public class MailExtractionConvertor extends StdConverter<String, String> {

    private static final Pattern PATTERN = Pattern.compile("[.\\w]+@\\w+\\.(com\\.cn)|\\w+@\\w+\\.(com|cn)");

    @Override
    public String convert(String value) {
      Matcher matcher = PATTERN.matcher(value);

      List<String> list = new ArrayList<>(0);
      if (matcher.find()) {
        list.add(matcher.group());
      }
      return CollectionUtil.isNotEmpty(list) ? String.join(StrPool.COMMA, list) : value;
    }
  }


}
