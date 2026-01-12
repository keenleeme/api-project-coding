package com.dbappsecurity.aas.common.query;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 查询条件操作：LIKE
 *
 * @author spike.wang
 * @ClassName QueryLike.java
 * @createTime 2022/7/26 10:48:00
 */
@QueryInside
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface QueryLike {


  /**
   * 执行LIKE的数据库列名
   *
   * @return java.lang.String 执行LIKE操作的数据库列名
   *
   * @author spike.wang
   * @date 2022/7/26 10:47
   */
  String value();

  /**
   * 左模糊查询，即在like值的左边自动加入%
   *
   * @return boolean 是否开启左模糊查询
   *
   * @author spike.wang
   * @date 2022/7/26 10:50
   */
  boolean leftFuzzy() default true;

  /**
   * 右模糊查询，即在like值的右边自动加入%
   *
   * @return boolean 是否开启右模糊查询
   *
   * @author spike.wang
   * @date 2022/7/26 10:51
   */
  boolean rightFuzzy() default true;

}
