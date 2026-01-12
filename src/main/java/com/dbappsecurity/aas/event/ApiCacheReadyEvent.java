package com.dbappsecurity.aas.event;

import java.util.EventObject;

public class ApiCacheReadyEvent extends EventObject {

  /**
   * Constructs a prototypical Event.
   *
   * @param source the object on which the Event initially occurred
   *
   * @throws IllegalArgumentException if source is null
   */
  public ApiCacheReadyEvent(Object source) {
    super(source);
  }
}

