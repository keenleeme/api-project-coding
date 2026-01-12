package com.dbappsecurity.aas.module.resources.entity;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 应用合并通知视图类
 *
 * @author stream.shen
 * @ClassName ResAppMergeEventVO.java
 * @createTime 2025/7/11 10:33:00
 */
@Data
@Accessors(chain = true)
public class ResAppMergeEventVO {

  /**
   *
   */
  private List<String> oldApplicationHashKey;

  /**
   * 被删除的应用(由拆分而来的应用) 拆分来源应用哈希::拆分后应用的URL前缀
   */
  private List<String> deleteApplications;

  /**
   * 新应用主键ID
   */
  private String newApplicationId;

}
