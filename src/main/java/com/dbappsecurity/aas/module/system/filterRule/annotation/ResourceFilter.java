package com.dbappsecurity.aas.module.system.filterRule.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 资产过滤注解
 *
 * @author zhen.li
 * @ClassName ResourceFilter.java
 * @createTime 2023/3/23 16:01:00
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ResourceFilter {

}
