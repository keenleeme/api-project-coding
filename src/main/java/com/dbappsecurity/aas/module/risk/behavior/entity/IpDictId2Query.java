package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 网段ID转换查询条件
 *
 * @author stream.shen
 * @ClassName IpDictId2Query.java
 * @createTime 2024/1/10 9:56:00
 */
@JacksonAnnotationsInside
@JsonDeserialize(converter = IpDictId2QueryConverter.class, contentConverter = IpDictId2QueryConverter.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface IpDictId2Query {

}
