package com.dbappsecurity.aas.event;

import java.util.EventObject;

/**
 * 许可导入事件
 *
 * @author spike.wang
 * @ClassName LicenseImportEvent.java
 * @createTime 2025/5/21 17:14:00
 */
public class LicenseImportEvent extends EventObject {

  /**
   * Constructs a prototypical Event.
   *
   * @param source the object on which the Event initially occurred
   *
   * @throws IllegalArgumentException if source is null
   */
  public LicenseImportEvent(Object source) {
    super(source);
  }
}
