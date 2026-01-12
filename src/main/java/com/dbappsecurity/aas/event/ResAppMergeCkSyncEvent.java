package com.dbappsecurity.aas.event;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 应用资源合并事件
 *
 * @author spike.wang
 * @ClassName ResAppMergeEvent.java
 * @createTime 2024/3/18 10:15:00
 */
@Data
@Accessors(chain = true)
public class ResAppMergeCkSyncEvent {

  /**
   * 从哪些应用合并
   */
  private List<String> fromAppIds;

  /**
   * 合并到哪个应用
   */
  private String toAppId;

  public ResAppMergeCkSyncEvent(List<String> fromAppIds, String toAppId) {
    this.fromAppIds = fromAppIds;
    this.toAppId = toAppId;
  }
}
