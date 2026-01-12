package com.dbappsecurity.aas.module.system.config.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 系统配置字段
 *
 * @author spike.wang
 * @ClassName SystemConfigField.java
 * @createTime 2022/6/7 22:02:00
 */
@Target({ElementType.ANNOTATION_TYPE, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface SystemConfigField {

  /**
   * 系统配置项的组名称
   *
   * @return java.lang.String 系统配置项的组名称
   *
   * @author spike.wang
   * @date 2022/6/7 22:05
   */
  String group();

  /**
   * 系统配置项的键名称
   *
   * @return java.lang.String 系统配置项的键名称
   *
   * @author spike.wang
   * @date 2022/6/7 22:05
   */
  String key();

  /**
   * 此配置项是否加密保存。如果设为true，则此配置项在数据库中加密保存，从数据库中读出之后自动解密成明文，更新至数据库时也自动加密成密文
   *
   * @return boolean true - 此配置项在数据库中加密保存，false - 此配置项在数据库中不加密保存
   *
   * @author spike.wang
   * @date 2022/8/9 14:25
   */
  boolean encrypt() default false;

  /**
   * 此配置是否只读
   *
   * @return boolean true - 此配置项只读，把系统配置值更新到数据库时，会忽略此字段；false - 此配置项可读可写
   *
   * @author spike.wang
   * @date 2022/7/21 16:13
   */
  boolean readonly() default false;

  /**
   * 把系统配置值更新到数据库中时，是否要忽略空值。
   *
   * @return boolean true - 当此注解修饰的字段值为null时，值不会更新到数据库；false - 无论如何都会把此值更新到数据库
   *
   * @author spike.wang
   * @date 2022/7/21 16:00
   */
  boolean ignoreNullUpdate() default false;

  /**
   * 查询此配置项时，是否要要查询此配置项的默认值，而非配置值。由于配置默认值不允许更新，所以当设为true时，此配置项自动变为只读。
   *
   * @return boolean true - 查询此配置项时，查询此配置项的默认值而非配置值，且此字段变成只读；false - 查询此配置项时，查询此配置项的配置值
   *
   * @author spike.wang
   * @date 2022/7/21 16:15
   */
  boolean queryDefaultValue() default false;
}
