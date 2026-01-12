package com.dbappsecurity.aas.common.json;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 将英文逗号分隔拼接的字符串转换为集合对象
 *
 * @author spike.wang
 * @ClassName CommaList.java
 * @createTime 2022/5/6 14:48:00
 */
@JacksonAnnotationsInside
// @JsonDeserialize(converter = CommaStr2ListConverter.class)
// 为了实现“逗号分隔的字符串可以反序列化成任意List<?>”，这里使用Deserializer。后续有问题了再改回converter
@JsonDeserialize(using = CommaStr2ListDeserializer.class)
@JsonSerialize(converter = CommaStr2ListConverter.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface CommaStr2List {

}
