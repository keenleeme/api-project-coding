package com.dbappsecurity.aas.module.report.query.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.cache.annotation.Cacheable;

/**
 * 报表查询结果数据，用于注册reportDataCode和执行逻辑之间的对应关系。
 *
 * 此注解标注在报表数据的查询方法之上，报表数据查询时会根据前端传入的reportDataCode来动态调用此方法，方法只能有一个入参，即ReportQueryDTO
 *
 * 如果查询的时间范围为过去的时间，则报表数据会缓存起来
 *
 * @author spike.wang
 * @ClassName ReportData.java
 * @createTime 2022/6/21 10:31:00
 */
@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Cacheable(value = ReportData.CACHE_NAME, condition = "@reportCacheConditionHelper.cacheable(#root.method, #root.args)")
public @interface ReportData {

  /**
   * 报表缓存名称
   */
  String CACHE_NAME = "REPORT";

  /**
   * 报表数据编码
   *
   * @return java.lang.String 报表数据编码
   *
   * @author spike.wang
   * @date 2022/6/21 10:33
   */
  String value();

  /**
   * 报表数据是否可被缓存（查询时间范围包含了现在和未来时，一定不走缓存）
   *
   * @return boolean true - 报表数据可被缓存，false - 报表数据不能被缓存
   *
   * @author spike.wang
   * @date 2022/6/22 14:17
   */
  boolean cacheable() default true;

}
