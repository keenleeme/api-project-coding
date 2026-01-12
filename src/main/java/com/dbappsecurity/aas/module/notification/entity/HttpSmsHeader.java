package com.dbappsecurity.aas.module.notification.entity;

import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 短信HTTP头信息
 *
 * @author ning.liu
 * @ClassName HttpSmsHeader.java
 * @createTime 2022/7/14 10:00:00
 */
@Data
@Accessors(chain = true)
@ToString
public class HttpSmsHeader {
  /**
   * HTTP短信请求头名称
   */
  String httpSmsHeaderName;
  /**
   * HTTP短信请求头值
   */
  String httpSmsHeaderValue;

}
