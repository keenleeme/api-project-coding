package com.dbappsecurity.aas.module.report.query.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 访问流向梳理视图类
 *
 * @author zhen.li
 * @ClassName AccessFlowDirectionVO.java
 * @createTime 2023/8/1 19:32:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AccessFlowDirectionVO {

  /**
   * 账号
   */
  private String account;

  /**
   * IP
   */
  private String ip;

  /**
   * 应用
   */
  private String app;

  /**
   * 访问数量
   */
  private Long accessValue;

  /**
   * 访问应用ID
   */
  private String accessId;

}
