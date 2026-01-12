package com.dbappsecurity.aas.common.json;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 追溯APP合并历史出现所有APP主键ID
 *
 * @author stream.shen
 * @ClassName GGG.java
 * @createTime 2025/12/12 18:36:00
 */
@JacksonAnnotationsInside
@JsonDeserialize(converter = TraceAppMergedRecordConverter.class, contentConverter = TraceAppMergedRecordConverter.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface TraceAppMergedRecord {

}
