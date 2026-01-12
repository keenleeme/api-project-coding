package com.dbappsecurity.aas.module.datatag.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 数据标签分类分级关联表
 *
 *
 * @author zhen.li

 * @createTime 2022/12/28 16:23:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_data_tag_category_grade_relation")
public class DataTagCategoryGradeRelation extends Model<DataTagCategoryGradeRelation> {

  private static final long serialVersionUID = 1L;

  /**
   * 数据标签分类分级关联表ID
   */
  @TableId(value = "data_tag_category_grade_relation_id", type = IdType.ASSIGN_ID)
  private String dataTagCategoryGradeRelationId;

  /**
   * 数据标签ID
   */
  @TableField(value = "data_tag_id")
  private String dataTagId;

  /**
   * 数据标签分类ID
   */
  @TableField(value = "data_tag_category_id")
  private String dataTagCategoryId;

  /**
   * 数据标签分级ID
   */
  @TableField("data_tag_grade_id")
  private String dataTagGradeId;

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


  public static final String DATA_TAG_CATEGORY_GRADE_RELATION_ID = "data_tag_category_grade_relation_id";

  public static final String DATA_TAG_ID = "data_tag_id";

  public static final String DATA_TAG_CATEGORY_ID = "data_tag_category_id";

  public static final String DATA_TAG_GRADE_ID = "data_tag_grade_id";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.dataTagCategoryGradeRelationId;
  }

}
