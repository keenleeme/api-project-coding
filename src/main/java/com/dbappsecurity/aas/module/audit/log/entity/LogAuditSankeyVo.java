package com.dbappsecurity.aas.module.audit.log.entity;

import java.io.Serializable;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 桑基图返回视图类
 *
 * @author stream.shen
 * @ClassName SankeyVo.java
 * @createTime 2022/9/24 14:50:00
 */
@Data
@Accessors(chain = true)
public class LogAuditSankeyVo implements Serializable {

  /**
   * 应用主键ID
   */
  private String appId;

  /**
   * 应用名称
   */
  private String appName;

  /**
   *源IP
   */
  private String sip;

  /**
   * 账号字面量
   */
  private String loginUser;

  /**
   * 数量
   */
  private Long count;
}
