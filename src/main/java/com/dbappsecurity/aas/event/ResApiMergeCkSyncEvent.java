package com.dbappsecurity.aas.event;

import java.util.Collection;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API合并结果事件
 *
 * @author spike.wang
 * @ClassName ResApiMergeEvent.java
 * @createTime 2024/1/29 16:35:00
 */
@Data
@Accessors(chain = true)
public class ResApiMergeCkSyncEvent {

  /**
   * 合并到的API资源ID
   */
  private String mergeToApiId;

  /**
   * 被合并的API资源ID列表
   */
  private Collection<String> mergedApiIdList;

  /**
   * 这些API所属的应用ID（API合并都是在同一个应用中）
   */
  private String appId;

}
