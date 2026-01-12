package com.dbappsecurity.aas.module.hengnao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 请求响应返回结果
 *
 * @author zhen.li
 * @ClassName ReqRspResultData.java
 * @createTime 2024/4/2 11:18:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ReqRspResultData {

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
   * 请求行
   */
  @TableField("req_line")
  private String reqLine;

  /**
   * 响应行
   */
  @TableField("rsp_line")
  private String rspLine;

  /**
   * 请求头全部内容，Map(LowCardinality(String), String)
   * {‘Host’: ‘192.168.36.163:8000’, ‘User-Agent’:  ‘Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)’}
   */
  @TableField("req_header_all")
  private String reqHeaderAll;

  /**
   * 响应头全部内容，Map(LowCardinality(String), String) map字符串
   * {'Connection':  'keep-alive', 'Content-Length':  '2890', 'Content-Type':  'application/json; charset=utf-8'}
   */
  @TableField("rsp_header_all")
  private String rspHeaderAll;

  /**
   * 请求体
   */
  @TableField("req_body")
  private String reqBody;

  /**
   * 响应体
   */
  @TableField("rsp_body")
  private String rspBody;

}
