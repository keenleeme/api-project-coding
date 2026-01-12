package com.dbappsecurity.aas.module.audit.log.entity;

import com.dbappsecurity.aas.module.audit.log.entity.json.Ip2QueryConverter;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * IP转换查询条件
 * 允许使用通配符*和网段范围、子网掩码格式，支持联想
 *
 * @author stream.shen
 * @ClassName Ip2Query.java
 * @createTime 2024/10/21 13:41:00
 */
@JacksonAnnotationsInside
@JsonDeserialize(converter = Ip2QueryConverter.class, contentConverter = Ip2QueryConverter.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Ip2Query {

}
