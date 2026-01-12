package com.dbappsecurity.aas.module.risk.fragility.collect.v2;

import java.util.EventObject;

/**
 * 脆弱性风险处置开始事件
 *
 * @author zhen.li
 * @ClassName RiskFragilityHandleStartEvent.java
 * @date 2023/8/21 14:03
 */
public class RiskFragilityHandleStartEvent extends EventObject {

  private static final long serialVersionUID = 940702464608208163L;

  /**
   * Constructs a prototypical Event.
   *
   * @param source the object on which the Event initially occurred
   *
   * @throws IllegalArgumentException if source is null
   */
  public RiskFragilityHandleStartEvent(Object source) {
    super(source);
  }
}
