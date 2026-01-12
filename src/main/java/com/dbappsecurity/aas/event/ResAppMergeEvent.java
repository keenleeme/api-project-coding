package com.dbappsecurity.aas.event;

import java.util.Collection;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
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
@NoArgsConstructor
public class ResAppMergeEvent {

  /**
   * 从哪些应用合并
   */
  private List<String> fromAppIds;

  /**
   * 合并到哪个应用
   */
  private String toAppId;

  /**
   * 合并后的应用域名
   */
  private String toAppDomain;

  public ResAppMergeEvent(List<String> fromAppIds, String toAppId) {
    this.fromAppIds = fromAppIds;
    this.toAppId = toAppId;
  }

  public ResAppMergeEvent(List<String> fromAppIds, String toAppId,String toAppDomain) {
    this.fromAppIds = fromAppIds;
    this.toAppId = toAppId;
    this.toAppDomain = toAppDomain;
  }
}
