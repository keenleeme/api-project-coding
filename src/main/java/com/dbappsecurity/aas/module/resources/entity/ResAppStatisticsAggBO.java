package com.dbappsecurity.aas.module.resources.entity;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 审计日志APP资源统计聚合业务类
 *
 * @author stream.shen
 * @ClassName ResAppStatisticsAggBO.java
 * @createTime 2024/11/11 20:40:00
 */
@Data
public class ResAppStatisticsAggBO {

  /**
   * 应用主键ID
   */
  private Long appId;

  /**
   * 应用IP
   */
  private List<String> dip;

  /**
   * 应用IP端口
   */
  private List<String> dipPort;

  /**
   * 应用名称
   */
  private List<String> appName;

  /**
   * 请求数据标签
   */
  private List<String> reqDataTagName;

  /**
   * 响应数据标签
   */
  private List<String> rspDataTagName;

  /**
   * 应用层协议
   */
  private List<String> protoApp;

  /**
   * 应用域名
   */
  private List<String> appDomain;

  /**
   * 最近活跃时间
   */
  private Long lastActiveTime;

  /**
   * app访问量
   */
  private Long appVisitNum;

  /**
   * 访问来源IP
   */
  private List<String> sip;

  /**
   * 是否响应成功，任意rspSuccess=1说明为非扫描资产
   */
  private Integer rspSuccess;

  /**
   * event_time *10 + is_depart_frontier
   */
  private Long isDepartFrontier;

  /**
   * event_time *10 + is_depart_security_domain
   */
  private Long isDepartSecurityDomain;

  /**
   * 尝试聚合重试次数，超过一定次数做特殊处理
   */
  private int numberOfRetries;

  /**
   * 审计日志入库时间
   */
  private LocalDateTime createTime;

}
