package com.dbappsecurity.aas.module.datatag.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;

import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;

/**
 *
 * 数据标签分级
 *
 *
 * @author zhen.li

 * @createTime 2022/12/22 15:17:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_data_tag_grade")
public class DataTagGrade extends Model<DataTagGrade> {

  private static final long serialVersionUID = 1L;

  /**
   * 数据标签分级主键ID
   */
  @NotBlank(message = "数据标签分级主键ID不能为空", groups = {UpdateGroup.class})
  @TableId(value = "data_tag_grade_id", type = IdType.ASSIGN_ID)
  private String dataTagGradeId;

  /**
   * 数据标签分级级别
   */
  @NotBlank(message = "数据标签分级级别不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "data_tag_grade_level")
  private String dataTagGradeLevel;

  /**
   * 数据标签分级名称
   */
  @NotBlank(message = "数据标签分级名称不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "data_tag_grade_name")
  private String dataTagGradeName;

  /**
   * 数据标签分级描述
   */
  @TableField("data_tag_grade_comment")
  private String dataTagGradeComment;

  /**
   * 数据标签分级来源 system 系统内置 user 用户创建
   */
  @TableField("data_tag_grade_source")
  private String dataTagGradeSource;

  /**
   * 创建时间
   */
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除，0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String DATA_TAG_GRADE_ID = "data_tag_grade_id";

  public static final String DATA_TAG_GRADE_LEVEL = "data_tag_grade_level";

  public static final String DATA_TAG_GRADE_NAME = "data_tag_grade_name";

  public static final String DATA_TAG_GRADE_COMMENT = "data_tag_grade_comment";

  public static final String DATA_TAG_GRADE_SOURCE = "data_tag_grade_source";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.dataTagGradeName;
  }

}
