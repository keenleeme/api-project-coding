package com.dbappsecurity.aas.common.order;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 可排序的字段。放在被@TableField注解修饰的字段上，标识此字段可被Pages中的条件排序
 *
 * @author spike.wang
 * @ClassName OrderByField.java
 * @createTime 2022/7/25 14:27:00
 */
@Target({ElementType.ANNOTATION_TYPE, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface OrderByField {

  /**
   * 排序条件值名称名称，前端传进来排序条件时orderBy字段的值为此名称。默认取@JsonProperty的字段值，如果没有则取字段属性名
   *
   * @return java.lang.String 排序条件值名称
   *
   * @author spike.wang
   * @date 2022/7/25 14:35
   */
  String name() default "";

  /**
   * 排序时的SQL列语句，默认取@TableField中的value，如果需要更复杂的排序条件可指定此字段
   *
   * @return java.lang.String 排序时的SQL列语句
   *
   * @author spike.wang
   * @date 2022/7/25 14:36
   */
  String orderSql() default "";

}
