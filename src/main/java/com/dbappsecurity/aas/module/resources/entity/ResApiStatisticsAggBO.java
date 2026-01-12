package com.dbappsecurity.aas.module.resources.entity;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * 审计日志API资源统计聚合业务类
 *
 *
 * @author stream.shen
 * @ClassName ResApiStatisticsAggBO.java
 * @createTime 2024/11/7 15:22:00
 */
@Data
public class ResApiStatisticsAggBO {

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
  private String apiPath;

  /**
   * API路径分片 Map(String, String) map字符串 /api/user/1234 - {‘0’:‘api’,‘1’: ‘user’,‘2’: ‘1234’}
   */
  private Map<String,String> apiPathSegments;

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
   * API类型
   */
  private List<String> apiType;

  /**
   * API类型对应策略主键ID
   */
  private List<String> apiTypeId;

  /**
   * api访问量
   */
  private Long apiVisitNum;

  /**
   * api返回类型
   */
  private List<String> apiContentType;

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
   * 数据标签命中详情信息
   */
  private Map<String, List<String>> dataTagHitDetails;

  /**
   * 审计日志入库时间
   */
  private LocalDateTime createTime;

}
