package com.dbappsecurity.aas.module.risk.behavior;

import java.util.EventObject;

/**
 * 行为风险处置开始事件
 *
 * @author stream.shen
 * @ClassName RiskBehaviorHandleStartEvent.java
 * @createTime 2023/7/7 14:56:00
 */
public class RiskBehaviorHandleStartEvent extends EventObject {

  /**
   * Constructs a prototypical Event.
   *
   * @param source the object on which the Event initially occurred
   *
   * @throws IllegalArgumentException if source is null
   */
  public RiskBehaviorHandleStartEvent(Object source) {
    super(source);
  }
}
