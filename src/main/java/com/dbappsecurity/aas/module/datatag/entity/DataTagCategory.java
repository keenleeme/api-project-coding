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
 * 数据标签分类
 *
 *
 * @author zhen.li

 * @createTime 2022/12/22 15:17:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_data_tag_category")
public class DataTagCategory extends Model<DataTagCategory> {

  private static final long serialVersionUID = 1L;

  /**
   * 数据标签分类ID
   */
  @TableId(value = "data_tag_category_id", type = IdType.ASSIGN_ID)
  private String dataTagCategoryId;

  /**
   * 数据标签分类分级模板ID
   */
  @TableField("data_tag_classification_template_id")
  private String dataTagClassificationTemplateId;

  /**
   * 数据标签分类一级子类
   */
  @TableField("data_tag_category_first_sub_class")
  private String dataTagCategoryFirstSubClass;

  /**
   * 数据标签分类二级子类
   */
  @TableField("data_tag_category_second_sub_class")
  private String dataTagCategorySecondSubClass;

  /**
   * 数据标签分类三级子类
   */
  @TableField("data_tag_category_third_sub_class")
  private String dataTagCategoryThirdSubClass;

  /**
   * 数据标签分类四级子类
   */
  @TableField("data_tag_category_fourth_sub_class")
  private String dataTagCategoryFourthSubClass;

  /**
   * 数据标签分类名称
   */
  @TableField(value = "data_tag_category_name")
  private String dataTagCategoryName;

  /**
   * 数据标签分类编码
   */
  @TableField("data_tag_category_code")
  private String dataTagCategoryCode;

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


  public static final String DATA_TAG_CATEGORY_ID = "data_tag_category_id";

  public static final String DATA_TAG_CLASSIFICATION_TEMPLATE_ID = "data_tag_classification_template_id";

  public static final String DATA_TAG_CATEGORY_FIRST_SUB_CLASS = "data_tag_category_first_sub_class";

  public static final String DATA_TAG_CATEGORY_SECOND_SUB_CLASS = "data_tag_category_second_sub_class";

  public static final String DATA_TAG_CATEGORY_THIRD_SUB_CLASS = "data_tag_category_third_sub_class";

  public static final String DATA_TAG_CATEGORY_FOURTH_SUB_CLASS = "data_tag_category_fourth_sub_class";

  public static final String DATA_TAG_CATEGORY_NAME = "data_tag_category_name";

  public static final String DATA_TAG_CATEGORY_CODE = "data_tag_category_code";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.dataTagCategoryName;
  }

}
