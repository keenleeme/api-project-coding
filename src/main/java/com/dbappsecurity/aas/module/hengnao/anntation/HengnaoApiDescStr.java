package com.dbappsecurity.aas.module.hengnao.anntation;

import com.dbappsecurity.aas.module.hengnao.entity.convert.HengnaoApiDescStrDeserializeConverter;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 恒脑API接口描述字符串转换注解
 *
 * @author zhen.li
 * @ClassName HengnaoApiDescStr.java
 * @createTime 2024/8/12 19:30:00
 */
@JacksonAnnotationsInside
@JsonDeserialize(converter = HengnaoApiDescStrDeserializeConverter.class, contentConverter = HengnaoApiDescStrDeserializeConverter.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD})
@Documented
public @interface HengnaoApiDescStr {

}
