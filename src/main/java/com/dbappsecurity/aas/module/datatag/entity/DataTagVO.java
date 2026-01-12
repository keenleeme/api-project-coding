package com.dbappsecurity.aas.module.datatag.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据标签列表展示类
 *
 * @author zhen.li
 * @ClassName DataTagVO.java
 * @createTime 2022/12/22 15:21:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagVO extends DataTag {

  private static final long serialVersionUID = 599643459564510595L;

  /**
   * 数据标签分类名称
   */
  private String dataTagCategoryName;

  /**
   * 数据标签分级名称
   */
  private String dataTagGradeName;

}
