package com.dbappsecurity.aas.event;

import java.util.EventObject;

/**
 * 配置导入成功事件
 *
 * @author spike.wang
 * @ClassName ConfigImportEvent.java
 * @createTime 2023/9/13 11:44:00
 */
public class ConfigImportEvent extends EventObject {

  /**
   * Constructs a prototypical Event.
   *
   * @param source the object on which the Event initially occurred
   *
   * @throws IllegalArgumentException if source is null
   */
  public ConfigImportEvent(Object source) {
    super(source);
  }
}
