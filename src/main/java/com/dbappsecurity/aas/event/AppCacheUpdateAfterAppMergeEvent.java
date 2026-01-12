package com.dbappsecurity.aas.event;

import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelation;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 应用合并后，更新hashKey缓存事件
 *
 * @author zhen.li
 * @ClassName AppCacheUpdateAfterAppMergeEvent.java
 * @createTime 2025/11/27 16:13:00
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class AppCacheUpdateAfterAppMergeEvent {

  /**
   * 新创建的应用资源hashKey关联关系集合
   */
  List<ResAppHashKeyRelation> newResAppHashKeyRelations;

}
