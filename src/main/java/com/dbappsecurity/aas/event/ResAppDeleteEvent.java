package com.dbappsecurity.aas.event;

import java.util.Collection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 应用资源删除事件
 *
 * @author spike.wang
 * @ClassName ResAppDeleteEvent.java
 * @createTime 2024/4/12 10:38:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class ResAppDeleteEvent {

  /**
   * 删除的应用ID列表
   */
  private Collection<String> deleteAppIds;

}
