package com.dbappsecurity.aas.module.api.type.mark.entity;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API类型打标清理历史打标数据事件实体类
 *
 * @author stream.shen
 * @ClassName ApiTypeMarkRuleClearEvent.java
 * @createTime 2024/3/25 10:03:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class ApiTypeMarkRuleClearEvent {

  /**
   * API资源主键ID
   */
  private Long apiId;

  /**
   * API类型主键集合
   */
  private Set<String> apiTypeIdSet;

}
