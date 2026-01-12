package com.dbappsecurity.aas.module.risk.behavior.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险热力图趋势业务类
 *
 * @author zhen.li
 * @ClassName RiskBehaviorTrendVo.java
 * @createTime 2023/9/14 11:27:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorTrendBO {

  /**
   * 时间(Unix毫秒)
   */
  private Long trendTime;

  /**
   * 日期
   */
  private String trendDate;

  /**
   * 数值
   */
  private Long trendValue;

}
