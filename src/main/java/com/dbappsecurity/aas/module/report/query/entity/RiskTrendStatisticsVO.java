package com.dbappsecurity.aas.module.report.query.entity;

import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 风险趋势统计视图类
 *
 * @author zhen.li
 * @ClassName RiskTrendStatisticsVO.java
 * @createTime 2023/2/6 11:19:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskTrendStatisticsVO implements Serializable {

  private static final long serialVersionUID = -8893806123236161231L;

  /**
   * 风险统计日期
   */
  private String riskDate;

  /**
   * 风险统计数量
   */
  private Long riskNum;

  /**
   * 开始时间戳
   */
  private long startTimeLong;

  /**
   * 结束时间戳
   */
  private long endTimeLong;

}
