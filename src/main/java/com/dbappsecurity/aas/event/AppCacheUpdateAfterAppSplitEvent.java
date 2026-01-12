package com.dbappsecurity.aas.event;

import com.dbappsecurity.aas.module.resources.entity.ResApp;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 应用拆分后，更新应用hashKey缓存事件
 *
 * @author zhen.li
 * @ClassName AppCacheUpdateAfterAppSplitEvent.java
 * @createTime 2025/11/27 16:13:00
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class AppCacheUpdateAfterAppSplitEvent {

  /**
   * 新拆分的应用信息，需要维护appCache缓存
   */
  private List<ResApp> newSplitApps;

}
