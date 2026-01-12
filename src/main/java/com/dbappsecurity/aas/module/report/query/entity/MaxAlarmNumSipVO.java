package com.dbappsecurity.aas.module.report.query.entity;

import lombok.Data;

/**
 * 最大风险数源IP视图类
 *
 * @author zhen.li
 * @ClassName MaxAlarmNumSip.java
 * @createTime 2022/11/24 16:12:00
 */
@Data
public class MaxAlarmNumSipVO {

  /**
   * 风险源IP
   */
  private String alarmSip;

  /**
   * 风险数
   */
  private Long alarmSipNum;

}
