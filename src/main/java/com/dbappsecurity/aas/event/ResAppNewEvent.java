package com.dbappsecurity.aas.event;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 应用新增事件
 *
 * @author stream.shen
 * @ClassName ResAppUpdateEvent.java
 * @createTime 2025/8/21 11:30:00
 */
@Data
@AllArgsConstructor
public class ResAppNewEvent {

  /**
   * 应用主键ID
   */
  private Long appId;

}
