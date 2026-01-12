package com.dbappsecurity.aas.common.json;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数组json字符串转集合
 *
 * @author stream.shen
 * @ClassName JsonArray2List.java
 * @createTime 2022/11/14 16:56:00
 */
@JacksonAnnotationsInside
@JsonDeserialize(converter = JsonArray2StrListConverter.class)
@JsonSerialize(converter = JsonArray2StrListConverter.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface JsonArray2StrList {

}
