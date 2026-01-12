package com.dbappsecurity.aas.common.json;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 追溯API合并历史出现所有API主键ID
 *
 * @author stream.shen
 * @ClassName GGG.java
 * @createTime 2025/12/12 18:36:00
 */
@JacksonAnnotationsInside
@JsonDeserialize(converter = TraceApiMergedRecordConverter.class, contentConverter = TraceApiMergedRecordConverter.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface TraceApiMergedRecord {

}
