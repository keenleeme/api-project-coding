package com.dbappsecurity.aas.module.audit.log.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 审计日志行为风险API信息
 *
 * @author zhen.li
 * @ClassName AuditLogRiskBehaviorApiInfo.java
 * @createTime 2023/9/13 14:03:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AuditLogRiskBehaviorApiInfo implements Serializable {

  private static final long serialVersionUID = 7000960130374621749L;

  /**
   * API资源ID
   */
  private String apiId;

  /**
   * API路径
   */
  private String apiPath;

  /**
   * API接口方法
   */
  private String apiMethod;

  /**
   * API资源数量
   */
  private Long auditLogNum;

  /**
   * APP资源ID
   */
  private String appId;

  /**
   * APP资源名称
   */
  private String appName;

  /**
   * APP资源状态
   */
  private String appStatus;

  /**
   * APP域名
   */
  private String appDomain;

  /**
   * API接口路径分段信息
   */
  private String apiPathSegments;

}
