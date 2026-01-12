package com.dbappsecurity.aas.module.log.streaming.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 日志topic类注解
 *
 * @author zhen.li
 * @ClassName LogTopicType.java
 * @createTime 2025/10/22 15:45:00
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogTopicType {

  /**
   * 支持的topic类型
   */
  String[] value() default {};

}
