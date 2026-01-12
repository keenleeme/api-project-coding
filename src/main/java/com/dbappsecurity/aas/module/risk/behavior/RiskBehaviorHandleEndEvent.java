package com.dbappsecurity.aas.module.risk.behavior;

import java.util.EventObject;

/**
 *
 * 行为风险处置结束事件
 *
 * @author stream.shen
 * @ClassName RiskBehaviorHandleEndEvent.java
 * @createTime 2023/7/7 14:57:00
 */
public class RiskBehaviorHandleEndEvent extends EventObject {

  /**
   * Constructs a prototypical Event.
   *
   * @param source the object on which the Event initially occurred
   *
   * @throws IllegalArgumentException if source is null
   */
  public RiskBehaviorHandleEndEvent(Object source) {
    super(source);
  }
}
