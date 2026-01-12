package com.dbappsecurity.aas.module.system.filterRule.entity;

import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产过滤主题信息业务类
 *
 * @author zhen.li
 * @ClassName FilterBodyInfoBO.java
 * @createTime 2023/3/23 17:26:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class FilterBodyInfoBO implements Serializable {

  private static final long serialVersionUID = 3495668379938511809L;

  /**
   * 元素ID 可能为Api资源ID、脆弱性风险ID、行为风险ID、审计日志ID
   */
  private String elementId;

  /**
   * 审计日志ID集合
   */
  private String auditIds;

  /**
   * 源IP
   */
  private String sip = "";

  /**
   * 目的IP
   */
  private String dip;

  /**
   * 目的端口
   */
  private String dport;

  /**
   * 域名
   */
  private String domain;

  /**
   * URL
   */
  private String url;

  /**
   * 请求方法
   */
  private String httpMethod;

  /**
   * 响应码
   */
  private String rspCode = "";

}
