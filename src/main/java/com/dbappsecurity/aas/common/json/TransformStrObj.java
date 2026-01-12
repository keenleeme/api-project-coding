package com.dbappsecurity.aas.common.json;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 实现 json格式字符串 同 对象 之间的转变
 *
 * @author stream.shen
 * @ClassName Object2Str.java
 * @createTime 2022/5/9 9:55:00
 */
@JacksonAnnotationsInside
@JsonRawValue
@JsonDeserialize(converter = Object2JsonStrConverter.class, contentConverter = Object2JsonStrConverter.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface TransformStrObj {

}
