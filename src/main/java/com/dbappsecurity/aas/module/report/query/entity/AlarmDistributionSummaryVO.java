package com.dbappsecurity.aas.module.report.query.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 告警分布汇总类
 *
 * @author zhen.li
 * @ClassName AlarmDistributionSummaryVO.java
 * @createTime 2023/1/11 13:59:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AlarmDistributionSummaryVO implements Serializable {

  private static final long serialVersionUID = 7444516752489677643L;

  /**
   * 脆弱性风险告警分布
   */
  private List<AlarmDistributionVO> riskFragilityDistribution;

  /**
   * 行为风险告警分布
   */
  private List<AlarmDistributionVO> riskBehaviorDistribution;

}
