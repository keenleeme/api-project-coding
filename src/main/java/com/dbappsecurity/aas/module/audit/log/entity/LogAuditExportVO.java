package com.dbappsecurity.aas.module.audit.log.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.dbappsecurity.aas.module.audit.log.entity.excel.JsonList2SpiltStrConverter;
import com.dbappsecurity.aas.module.audit.log.entity.excel.LogHeaderConverter;
import com.dbappsecurity.aas.module.audit.log.entity.excel.LogRspTimeConverter;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 审计日志Excel导出视图类
 * 
 * @author stream.shen
 * @ClassName LogAlarmExportVO.java
 * @createTime 2024/10/18 15:08:00
 */
@Data
@Accessors(chain = true)
public class LogAuditExportVO implements Serializable {

  /**
   * 请求体
   */
  private String reqBody;

  /**
   * 响应体
   */
  private String rspBody;

  /**
   * 物化字段：发生时间（微秒，格式化）
   */
  private LocalDateTime eventTimeFmt;

  /**
   * HTTP方法，HTTP、HTTPS请求方式
   */
  private String httpMethod;

  /**
   * HTTP、HTTPS请求URL
   */
  private String reqUrl;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用IP
   */
  private String dip;

  /**
   * 应用端口
   */
  private Integer dport;

  /**
   * 来源IP(访问者IP)
   */
  private String sip;

  /**
   * 来源端口
   */
  private Integer sport;

  /**
   * 请求行
   */
  private String reqLine;

  /**
   * 响应行
   */
  private String rspLine;

  /**
   * 请求头全部内容
   */
  @ExcelProperty(converter = LogHeaderConverter.class)
  private String reqHeaderAll;

  /**
   * 响应头全部内容
   */
  @ExcelProperty(converter = LogHeaderConverter.class)
  private String rspHeaderAll;

  /**
   * 请求数据标签
   */
  @ExcelProperty(converter = JsonList2SpiltStrConverter.class)
  private String reqDataTagNameAll;

  /**
   * 返回数据标签
   */
  @ExcelProperty(converter = JsonList2SpiltStrConverter.class)
  private String rspDataTagNameAll;

  /**
   * 抓包网卡
   */
  private String ethx;

  /**
   * 会话ID
   */
  private String sessionId;

  /**
   * 响应耗时（单位微秒）
   */
  @ExcelProperty(converter = LogRspTimeConverter.class)
  private String rspTime;

  /**
   * 响应内容是否成功 默认1，成功1，失败0
   */
  private String rspSuccess;

  /**
   * 协议
   */
  private String protoApp;

  /**
   * 流量VLAN ID
   */
  private String vlanId;

  /**
   * 文件名称
   */
  @ExcelProperty(converter = JsonList2SpiltStrConverter.class)
  private String fileNameAll;

  /**
   * 文件md5
   */
  @ExcelProperty(converter = JsonList2SpiltStrConverter.class)
  private String fileMd5All;

  /**
   * 审计日志ID
   */
  private String auditId;

}
