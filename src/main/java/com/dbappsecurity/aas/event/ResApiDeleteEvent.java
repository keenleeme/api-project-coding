package com.dbappsecurity.aas.event;

import java.util.Collection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API资源删除事件
 *
 * @author spike.wang
 * @ClassName ResApiDeleteEvent.java
 * @createTime 2024/4/12 13:59:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class ResApiDeleteEvent {

  /**
   * 删除的API ID列表
   */
  private Collection<String> deleteApiIds;

  /**
   * 删除的API涉及到的应用ID列表
   */
  private Collection<Long> deleteAppIds;

}
