package com.dbappsecurity.aas.module.resources.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 资源统计CK数据二次聚合结果详情类
 *
 * @author stream.shen
 * @ClassName ResStatisticsAggDesc.java
 * @createTime 2024/11/11 19:50:00
 */
@AllArgsConstructor
@Data
public class ResStatisticsAggDesc {
  /**
   * 聚合成功数量
   */
  private Integer aggSuccessCount;

  /**
   * 聚合异常数量
   */
  private Integer aggErrorCount;

  /**
   * 聚合总耗时
   */
  private Long aggTime;
}
