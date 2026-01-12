package com.dbappsecurity.aas.event;

import java.util.Collection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * URL合并事件（用于应用合并的情况下合并URL）
 *
 * @author spike.wang
 * @ClassName ResUrlMergeEvent.java
 * @createTime 2024/3/26 16:08:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class ResUrlMergeEvent {

  /**
   * 从哪些URL合并
   */
  private Collection<String> fromUrlIds;

  /**
   * 合并到哪个URL
   */
  private String toUrlId;

}
