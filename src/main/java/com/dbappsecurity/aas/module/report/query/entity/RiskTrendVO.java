package com.dbappsecurity.aas.module.report.query.entity;

import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 新增风险趋势视图类
 *
 * @author zhen.li
 * @ClassName RiskTrendVO.java
 * @createTime 2023/2/6 11:03:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskTrendVO implements Serializable {

  private static final long serialVersionUID = -7188361681101873810L;

  /**
   * 脆弱性风险新增趋势
   */
  private List<RiskTrendStatisticsVO> riskFragilityTrend;

  /**
   * 行为风险新增趋势
   */
  private List<RiskTrendStatisticsVO> riskBehaviorTrend;

}
