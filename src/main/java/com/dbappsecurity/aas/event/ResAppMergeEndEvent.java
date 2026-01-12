package com.dbappsecurity.aas.event;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 应用合并结束事件
 *
 * @author stream.shen
 * @ClassName ResAppMergeEndEvent.java
 * @createTime 2025/7/21 16:54:00
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class ResAppMergeEndEvent {

  /**
   * 从哪些应用合并
   */
  private List<String> fromAppIds;

  /**
   * 合并到哪个应用
   */
  private String toAppId;

}
