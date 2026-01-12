package com.dbappsecurity.aas.module.report.query.registry;

import java.lang.reflect.Method;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 报表编码查询方法注册项
 *
 * @author spike.wang
 * @ClassName ReportQueryableEntry.java
 * @createTime 2022/6/21 16:14:00
 */
@Data
@Accessors(chain = true)
public class ReportQueryableEntry {

  /**
   * 报表查询方法所在的bean
   */
  private Object bean;

  /**
   * 报表查询方法
   */
  private Method method;

  /**
   * 报表数据编码
   */
  private String reportCode;

  /**
   * 报表查询方法是否有入参
   */
  private boolean hasParameter;

}
