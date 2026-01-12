package com.dbappsecurity.aas.module.hengnao.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 纠偏请求数据类
 *
 * @author zhen.li
 * @ClassName CorrectDeviationReqData.java
 * @createTime 2024/4/1 19:15:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class CorrectDeviationReqData {

  /**
   * API资源ID
   */
  private String apiId;

  /**
   * 脆弱性风险ID
   */
  private String riskFragilityId;

  /**
   * 策略ID
   */
  private String policyId;

  /**
   * 审计日志ID
   */
  private String auditId;

  /**
   * 告警日志ID
   */
  private String alarmId;

  /**
   * 策略名称
   */
  private String strategy;

  /**
   * 请求报文
   */
  private String request;

  /**
   * 响应报文
   */
  private String response;

}
