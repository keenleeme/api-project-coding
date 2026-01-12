package com.dbappsecurity.aas.module.dict.person.aop;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 刷新行为风险策略注解
 *
 * @author zhen.li
 * @ClassName RefreshBehaviorPolicy.java
 * @createTime 2023/6/1 11:11:00
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RefreshBehaviorPolicy {

}
