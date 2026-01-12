package com.dbappsecurity.aas.module.datatag.entity;

import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

/**
 * 数据标签新增编辑业务类
 *
 * @author zhen.li
 * @ClassName DataTagSaveBO.java
 * @createTime 2022/12/26 10:01:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagSaveBO extends DataTag {

  private static final long serialVersionUID = 8499886769005876393L;

  /**
   * 数据标签主键ID
   */
  @NotBlank(message = "数据标签主键ID不能为空", groups = {UpdateGroup.class})
  private String dataTagId;

  /**
   * 数据标签名称
   */
  @NotBlank(message = "数据标签名称不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  private String dataTagName;

  /**
   * 数据标签状态 disable 禁用，enable 启用
   */
  @NotBlank(message = "数据标签状态不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  private String dataTagStatus;

  /**
   * 数据标签识别规则
   */
  @NotBlank(message = "数据标签识别规则不能为空", groups = {CreateGroup.class, UpdateGroup.class, DataTagTestCheckGroup.class})
  private String dataTagRecognitionRule;

  /**
   * 数据标签二次校验规则
   */
  private String dataTagSecValueCheckRule;

  /**
   * 数据标签过滤规则
   */
  private  String dataTagFilterRule;

  /**
   * 数据标签分类
   */
  private String dataTagCategory;

  /**
   * 数据标签分级
   */
  private String dataTagGrade;

  /**
   * 数据标签测试文本
   */
  @NotBlank(message = "数据标签测试文本不能为空", groups = {DataTagTestCheckGroup.class})
  @Length(message = "数据标签测试文本最大长度为200",min = 1, max = 200, groups = {DataTagTestCheckGroup.class})
  private String dataTagCheckValue;

}
