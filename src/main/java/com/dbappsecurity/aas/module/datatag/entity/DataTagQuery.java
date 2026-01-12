package com.dbappsecurity.aas.module.datatag.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.Valid;
import java.io.Serializable;

/**
 * 数据标签查询条件类
 *
 * @author zhen.li
 * @ClassName DataTagQuery.java
 * @createTime 2022/12/22 15:26:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagQuery implements Serializable {

  private static final long serialVersionUID = 6234607560615600283L;

  /**
   * 数据标签名称
   */
  private String dataTagName;

  /**
   * 数据标签分类ID，多个用逗号拼接
   */
  @CommaList
  private String dataTagCategoryId;

  /**
   * 数据标签分级ID，多个用逗号拼接
   */
  @CommaList
  private String dataTagGradeId;

  /**
   * 数据标签ID，多个用逗号拼接
   */
  @CommaList
  private String dataTagId;

  /**
   * 数据标签状态，多个用逗号拼接
   */
  @CommaList
  private String dataTagStatus;

  /**
   * 分页数据
   */
  @Valid
  @JsonUnwrapped
  private Pages<DataTagVO> pages;

}
