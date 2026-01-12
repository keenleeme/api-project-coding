package com.dbappsecurity.aas.event;

import java.util.Collection;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API转URL事件
 *
 * @author spike.wang
 * @ClassName ResApiToUrlEvent.java
 * @createTime 2024/3/8 17:16:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class ResApiToUrlEvent {

  /**
   * API ID与URL ID对应关系
   */
  private Map<String, String> apiUrlIdMapping;

  /**
   * 这些API和URL涉及到的应用ID列表
   */
  private Collection<String> appIds;

}
