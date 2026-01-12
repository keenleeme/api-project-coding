package com.dbappsecurity.aas.i18n.annotation;

import com.dbappsecurity.aas.i18n.serializer.LocalizedToStringSerializer;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 多语言环境下的json字段 - 根据用户语言不同，取对象中的不同字段
 *
 * @author spike.wang
 * @ClassName LocalizedToString.java
 * @createTime 2021/3/30 10:02:00
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@JacksonAnnotationsInside
@JsonSerialize(using = LocalizedToStringSerializer.class)
public @interface LocalizedToString {

  /**
   *
   * 中文字段名
   *
   * @return java.lang.String 中文字段名
   *
   * @author spike.wang
   * @date 2021/3/29 21:35
   */
  String cnField();

  /**
   * 英文字段名
   *
   * @return java.lang.String 英文字段名
   *
   * @author spike.wang
   * @date 2021/3/29 21:36
   */
  String enField();

}
