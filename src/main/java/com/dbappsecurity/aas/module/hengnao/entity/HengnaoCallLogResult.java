package com.dbappsecurity.aas.module.hengnao.entity;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑调用返回结果类
 *
 * @author zhen.li
 * @ClassName HengnaoCallLogResult.java
 * @createTime 2024/5/17 17:52:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class HengnaoCallLogResult {

  /**
   * 恒脑调用请求报文
   */
  private String request;

  /**
   * 恒脑调用返回结果
   */
  private String response;

  /**
   * 恒脑调用请求时间
   */
  private LocalDateTime requestTime;

  /**
   * 恒脑调用响应时间
   */
  private LocalDateTime responseTime;

  /**
   * 恒脑调用日志ID
   */
  private String apiCallLogId;

}
