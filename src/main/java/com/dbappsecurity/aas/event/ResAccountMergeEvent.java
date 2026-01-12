package com.dbappsecurity.aas.event;

import java.util.Collection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 账号资源合并事件
 *
 * @author spike.wang
 * @ClassName ResAccountMergeEvent.java
 * @createTime 2024/3/18 10:15:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class ResAccountMergeEvent {

  /**
   * 从哪些账号合并
   */
  private Collection<String> fromAccountIds;

  /**
   * 合并到哪个账号
   */
  private String toAccountId;

}
