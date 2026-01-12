package com.dbappsecurity.aas.event;

import java.util.Collection;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * URL资源转到API资源事件
 *
 * @author spike.wang
 * @ClassName ResUrlToApiEvent.java
 * @createTime 2024/3/11 16:44:00
 */
@Data
@AllArgsConstructor
public class ResUrlToApiEvent {

  /**
   * URL ID与API ID对应关系
   */
  private Map<String, String> urlApiIdMapping;

  /**
   * 这些API和URL涉及到的应用ID列表
   */
  private Collection<String> appIds;

}
