package com.dbappsecurity.aas.module.datatag.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 数据标签分类选择器
 *
 * @author zhen.li
 * @ClassName DataTagCategorySelectVO.java
 * @createTime 2022/12/26 13:58:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagCategorySelectVO implements Serializable {

  private static final long serialVersionUID = 9175767539268630390L;

  /**
   * 数据标签分类ID
   */
  private String dataTagCategoryId;

  /**
   * 数据标签分类名称
   */
  private String dataTagCategoryName;

}
