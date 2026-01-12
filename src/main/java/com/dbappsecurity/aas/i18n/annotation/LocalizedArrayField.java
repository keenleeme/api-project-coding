package com.dbappsecurity.aas.i18n.annotation;

import com.dbappsecurity.aas.i18n.serializer.LocalizedArrayFieldSerializer;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 多语言环境下的json字段：修饰数组，数组中会根据字段名取值并拼接成字符串
 *
 * @author spike.wang
 * @ClassName LocalizedArrayField.java
 * @createTime 2021/3/30 9:20:00
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@JacksonAnnotationsInside
@JsonSerialize(using = LocalizedArrayFieldSerializer.class)
public @interface LocalizedArrayField {


  /**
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

  /**
   * 元素拼接时的前缀
   *
   * @return java.lang.String 元素拼接的前缀
   *
   * @author spike.wang
   * @date 2021/3/30 16:34
   */
  String prefix() default "";

  /**
   * 元素拼接时的分隔符
   *
   * @return java.lang.String 元素拼接的分隔符
   *
   * @author spike.wang
   * @date 2021/3/30 16:34
   */
  String delimiter() default ",";

  /**
   * 元素拼接的后缀
   *
   * @return java.lang.String 元素拼接的后缀
   *
   * @author spike.wang
   * @date 2021/3/30 16:34
   */
  String suffix() default "";

}
