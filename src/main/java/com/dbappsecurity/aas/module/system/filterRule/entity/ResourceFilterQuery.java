package com.dbappsecurity.aas.module.system.filterRule.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产过滤查询类
 *
 * @author zhen.li
 * @ClassName ResourceFilterQuery.java
 * @createTime 2024/8/20 16:45:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResourceFilterQuery {

  /**
   * 偏移量
   */
  private Long offset;

  /**
   * 最大的资产ID
   */
  private Long maxAssetId;

  /**
   * 是否包含 sip 配置
   */
  private Boolean hasSipConfig;

  /**
   * 是否包含 dip 配置
   */
  private Boolean hasDipConfig;

}
