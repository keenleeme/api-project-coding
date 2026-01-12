package com.dbappsecurity.aas.module.log.delivery.info.entity;

import java.util.EventObject;

/**
 * 日志外送事件类
 *
 * @author zhen.li
 * @ClassName LogDeliveryEvent.java
 * @createTime 2023/10/24 17:20:00
 */
public class LogDeliveryEvent extends EventObject {

  private static final long serialVersionUID = -6703303017797569941L;

  public LogDeliveryEvent(Object source) {
    super(source);
  }
}
