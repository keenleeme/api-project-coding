package com.dbappsecurity.aas.common.query;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 抽象的查询字段注解，每个查询条件操作注解中都包含此注解，用于快速判断字段中是否含有查询条件操作注解
 *
 * @author spike.wang
 * @ClassName QueryInside.java
 * @createTime 2022/7/26 11:10:00
 */
@Target({ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@interface QueryInside {

}
