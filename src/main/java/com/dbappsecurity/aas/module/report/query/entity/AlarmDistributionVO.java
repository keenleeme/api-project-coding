package com.dbappsecurity.aas.module.report.query.entity;

import lombok.Data;

/**
 * 告警分布视图类
 *
 * @author zhen.li
 * @ClassName AlarmDistributionVO.java
 * @createTime 2022/11/24 15:15:00
 */
@Data
public class AlarmDistributionVO {

  /**
   * 策略ID
   */
  private String policyId;

  /**
   * 告警名称
   */
  private String alarmDistributionName;

  /**
   * 告警数量
   */
  private Long alarmDistributionNum;

}
