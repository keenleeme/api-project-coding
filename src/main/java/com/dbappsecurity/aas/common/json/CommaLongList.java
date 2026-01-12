package com.dbappsecurity.aas.common.json;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * json值反序列化时，规整逗号分隔的列表格式：规整列表格式，去掉多余的逗号、逗号前后的空格等字符，如果规整后没有元素，则置为null
 *
 * @author spike.wang
 * @ClassName CommaList.java
 * @createTime 2022/5/6 14:48:00
 */
@JacksonAnnotationsInside
@JsonDeserialize(converter = CommaLongListConverter.class, contentConverter = CommaLongListConverter.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface CommaLongList {

}
