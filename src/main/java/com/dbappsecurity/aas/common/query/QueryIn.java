package com.dbappsecurity.aas.common.query;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 查询条件操作：IN
 *
 * @author spike.wang
 * @ClassName QueryIn.java
 * @createTime 2022/7/26 10:44:00
 */
@QueryInside
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface QueryIn {

  /**
   * 执行IN的数据库列名
   *
   * @return java.lang.String 执行IN操作的数据库列名
   *
   * @author spike.wang
   * @date 2022/7/26 10:47
   */
  String value();


}
