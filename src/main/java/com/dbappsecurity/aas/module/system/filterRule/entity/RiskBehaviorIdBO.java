package com.dbappsecurity.aas.module.system.filterRule.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险ID信息业务类
 *
 * @author zhen.li
 * @ClassName RiskBehaviorIdBO.java
 * @createTime 2024/8/2 15:46:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorIdBO {

  /**
   * 行为风险ID
   */
  private String riskBehaviorId;

  /**
   * 告警日志ID
   */
  private String alarmId;

}
