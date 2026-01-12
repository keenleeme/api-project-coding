package com.dbappsecurity.aas.module.system.monitor.annotation;

import com.dbappsecurity.aas.common.json.MailExtraction;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.*;

/**
 * @Classname :  SystemResourceItem
 * @Description : TODO
 * @Date :2023/9/15 16:56
 * @Created by   : lion.li
 */
@JacksonAnnotationsInside
@JsonSerialize(converter = MailExtraction.MailExtractionConvertor.class, contentConverter = MailExtraction.MailExtractionConvertor.class)
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface SystemResourceItemKey {
  /**
   * 系统监控项
   */
  String column() default "";
  /**
   *是否默认查询
   */
  boolean isDefaultQuery() default true;
}
