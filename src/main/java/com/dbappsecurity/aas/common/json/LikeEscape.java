package com.dbappsecurity.aas.common.json;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据库模糊查询字符转义
 *
 * @author spike.wang
 * @ClassName CommaList.java
 * @createTime 2022/5/6 14:48:00
 */
@JacksonAnnotationsInside
@JsonDeserialize(converter = LikeEscapeConverter.class, contentConverter = LikeEscapeConverter.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface LikeEscape {

}
