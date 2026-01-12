package com.dbappsecurity.aas.event;

import java.util.Collection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * URL资源删除事件
 *
 * @author spike.wang
 * @ClassName ResUrlDeleteEvent.java
 * @createTime 2024/4/12 13:59:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class ResUrlDeleteEvent {

  /**
   * 删除的URL ID列表
   */
  private Collection<String> deleteUrlIds;

}
