package com.dbappsecurity.aas.module.resources.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 审计日志URL资源统计聚合业务类
 *
 * @author stream.shen
 * @ClassName ResUrlStatisticsAggBO.java
 * @createTime 2024/11/12 15:35:00
 */
@Data
public class ResUrlStatisticsAggBO {


  /**
   * 应用主键ID
   */
  private Long appId;

  /**
   * 应用IP
   */
  private List<String> dip;

  /**
   * 请求方式
   */
  private String httpMethod;

  /**
   *
   */
  private String urlPath;

  /**
   * API路径分片 Map(String, String) map字符串 /api/user/1234 - {‘0’:‘api’,‘1’: ‘user’,‘2’: ‘1234’}
   */
  private Map<String,String> urlPathSegments;

  /**
   * 请求数据标签
   */
  private List<String> reqDataTagName;

  /**
   * 响应数据标签
   */
  private List<String> rspDataTagName;

  /**
   * 最近活跃时间
   */
  private Long lastActiveTime;

  /**
   * url类型
   */
  private List<String> urlType;

  /**
   * url访问量
   */
  private Long urlVisitNum;

  /**
   * url返回类型
   */
  private List<String> urlContentType;

  /**
   * 访问来源IP
   */
  private List<String> sip;

  /**
   * 响应码
   */
  private List<String> rspCode;

  /**
   * 是否响应成功，任意rspSuccess=1说明为非扫描资产
   */
  private Integer rspSuccess;

  /**
   * 审计日志入库时间
   */
  private LocalDateTime createTime;

}
