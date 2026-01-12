package com.dbappsecurity.aas.event;

import java.util.Collection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 账号资源删除事件
 *
 * @author spike.wang
 * @ClassName ResAccountDeleteEvent.java
 * @createTime 2024/4/15 16:13:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class ResAccountDeleteEvent {

  /**
   * 删除的账号ID列表
   */
  private Collection<String> deleteAccountIds;

}
