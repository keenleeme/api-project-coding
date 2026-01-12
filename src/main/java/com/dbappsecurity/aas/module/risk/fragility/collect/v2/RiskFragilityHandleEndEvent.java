package com.dbappsecurity.aas.module.risk.fragility.collect.v2;

import java.util.EventObject;

/**
 * 脆弱性风险处置结束事件
 *
 * @author zhen.li
 * @ClassName RiskFragilityHandleEndEvent.java
 * @date 2023/8/21 14:03
 */
public class RiskFragilityHandleEndEvent extends EventObject {

  private static final long serialVersionUID = 2322535341782732084L;

  /**
   * Constructs a prototypical Event.
   *
   * @param source the object on which the Event initially occurred
   *
   * @throws IllegalArgumentException if source is null
   */
  public RiskFragilityHandleEndEvent(Object source) {
    super(source);
  }
}
