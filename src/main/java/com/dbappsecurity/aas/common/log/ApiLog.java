package com.dbappsecurity.aas.common.log;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 记录API接口日志
 *
 * @author DemonJun
 * @ClassName ApiLog.java
 * @createTime 2019-07-22 13:38:00
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiLog {

  /**
   * 日志等级：trace
   */
  String LEVEL_TRACE = "TRACE";

  /**
   * 日志等级：debug
   */
  String LEVEL_DEBUG = "DEBUG";

  /**
   * 日志等级：info
   */
  String LEVEL_INFO = "INFO";

  /**
   * 日志等级：warn
   */
  String LEVEL_WARN = "WARN";

  /**
   * 日志等级：错误
   */
  String LEVEL_ERROR = "ERROR";


  /**
   * 是否输出日志，默认输出
   *
   * @return boolean true（默认） - 输出日志，false - 不输出日志（仅用来做接口注释）
   *
   * @author spike.wang
   * @date 2022/4/12 14:02
   */
  boolean loggable() default true;

  /**
   * 接口名称描述
   *
   * @return java.lang.String 接口名称描述
   *
   * @author spike.wang
   * @date 2022/4/12 14:05
   */
  String value();

  /**
   * 日志等级
   *
   * @return java.lang.String 日志等级，常量枚举在此注解中
   *
   * @author spike.wang
   * @date 2022/4/12 14:06
   */
  String level() default LEVEL_INFO;

  /**
   * 是否记录请求信息，默认记录请求信息
   *
   * @return boolean true - 记录请求信息，false - 不记录请求信息
   *
   * @author spike.wang
   * @date 2022/4/12 14:08
   */
  boolean logRequest() default true;

  /**
   * 是否记录响应报文，默认记录响应
   *
   * @return boolean true - 记录响应报文，false - 不记录响应报文
   *
   * @author spike.wang
   * @date 2022/4/12 14:08
   */
  boolean logResponse() default true;

}
