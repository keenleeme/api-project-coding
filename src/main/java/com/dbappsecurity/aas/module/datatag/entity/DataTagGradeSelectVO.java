package com.dbappsecurity.aas.module.datatag.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 数据标签分级选择器
 *
 * @author zhen.li
 * @ClassName DataTagGradeSelectVO.java
 * @createTime 2022/12/26 14:02:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagGradeSelectVO implements Serializable {

  private static final long serialVersionUID = -1912972924888615095L;

  /**
   * 数据标签分级ID
   */
  private String dataTagGradeId;

  /**
   * 数据标签分级级别
   */
  private Integer dataTagGradeLevel;

  /**
   * 数据标签分级名称
   */
  private String dataTagGradeName;

}
