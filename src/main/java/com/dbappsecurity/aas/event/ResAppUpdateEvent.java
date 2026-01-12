package com.dbappsecurity.aas.event;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 应用更新事件
 *
 * @author stream.shen
 * @ClassName ResAppUpdateEvent.java
 * @createTime 2025/8/21 11:30:00
 */
@Data
@AllArgsConstructor
public class ResAppUpdateEvent {

  /**
   * 应用主键ID集合
   */
  private List<Long> appIds;

}
