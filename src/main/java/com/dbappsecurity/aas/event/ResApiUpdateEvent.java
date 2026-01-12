package com.dbappsecurity.aas.event;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * API更新事件
 *
 * @author stream.shen
 * @ClassName ResApiUpdateEvent.java
 * @createTime 2025/8/21 11:30:00
 */
@Data
@AllArgsConstructor
public class ResApiUpdateEvent {

  /**
   * API主键ID集合
   */
  private List<Long> apiIds;

}
