package com.dbappsecurity.aas.module.risk.behavior;

import java.util.Set;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 维护行为风险与API资源的关联关系事件
 *
 * @author zhen.li
 * @ClassName RiskBehaviorRelateResApiEvent.java
 * @createTime 2024/10/24 14:13:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorRelateResApiEvent {

  /**
   * 审计日志ID
   */
  private Set<Long> auditIdAll;

  /**
   * 行为风险ID
   */
  private String riskBehaviorId;

}
