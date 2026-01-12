package com.dbappsecurity.aas.module.risk.fragility.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 脆弱性风险AI解读业务类
 *
 * @author zhen.li
 * @ClassName RiskFragilityAiInterpretationBO.java
 * @createTime 2025/12/15 11:05:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityAiInterpretationBO {

  /**
   * API资源ID
   */
  private String apiId;

  /**
   * 脆弱性风险ID
   */
  @NotBlank(message = "脆弱性风险主键ID不能为空")
  private String riskFragilityId;

  /**
   * 策略ID
   */
  private String policyId;
  /**
   * 告警日志ID
   */
  private String alarmId;

  /**
   * 请求行
   */
  private String reqLine;

  /**
   * 响应行
   */
  private String rspLine;

  /**
   * 请求头全部内容，Map(LowCardinality(String), String)
   * {‘Host’: ‘192.168.36.163:8000’, ‘User-Agent’:  ‘Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)’}
   */
  private String reqHeaderAll;

  /**
   * 响应头全部内容，Map(LowCardinality(String), String) map字符串
   * {'Connection':  'keep-alive', 'Content-Length':  '2890', 'Content-Type':  'application/json; charset=utf-8'}
   */
  private String rspHeaderAll;

  /**
   * 请求体
   */
  private String reqBody;

  /**
   * 响应体
   */
  private String rspBody;

}
