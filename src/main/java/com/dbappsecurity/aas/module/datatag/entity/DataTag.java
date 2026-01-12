package com.dbappsecurity.aas.module.datatag.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import java.io.Serializable;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 数据标签
 *
 *
 * @author zhen.li

 * @createTime 2022/12/22 15:17:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_data_tag")
public class DataTag extends Model<DataTag> {

  private static final long serialVersionUID = 1L;

  /**
   * 数据标签主键ID
   */
  @TableId(value = "data_tag_id", type = IdType.ASSIGN_ID)
  private String dataTagId;

  /**
   * 数据标签名称
   */
  @TableField("data_tag_name")
  private String dataTagName;

  /**
   * 数据标签描述
   */
  @TableField("data_tag_comment")
  private String dataTagComment;

  /**
   * 数据标签分类ID
   */
  @TableField("data_tag_category_id")
  private String dataTagCategoryId;

  /**
   * 数据标签分级ID
   */
  @TableField("data_tag_grade_id")
  private String dataTagGradeId;

  /**
   * 数据标签状态 disable 禁用，enable 启用
   */
  @OrderByField(orderSql = "t1.data_tag_status")
  @TableField("data_tag_status")
  private String dataTagStatus;

  /**
   * 数据标签来源 system 系统内置，user 用户添加
   */
  @TableField("data_tag_source")
  private String dataTagSource;

  /**
   * 数据标签规则ID
   */
  @TableField("data_tag_rule_id")
  private Integer dataTagRuleId;

  /**
   * 数据标签识别规则
   */
  @TableField("data_tag_recognition_rule")
  private String dataTagRecognitionRule;

  /**
   * 数据标签二次校验规则
   */
  @TableField("data_tag_sec_value_check_rule")
  private String dataTagSecValueCheckRule;

  /**
   * 数据标签过滤规则
   */
  @TableField("data_tag_filter_rule")
  private  String dataTagFilterRule;

  /**
   * 创建时间
   */
  @OrderByField(orderSql = "t1.create_time")
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @OrderByField(orderSql = "t1.update_time")
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除，0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String DATA_TAG_ID = "data_tag_id";

  public static final String DATA_TAG_NAME = "data_tag_name";

  public static final String DATA_TAG_COMMENT = "data_tag_comment";

  public static final String DATA_TAG_CATEGORY_ID = "data_tag_category_id";

  public static final String DATA_TAG_GRADE_ID = "data_tag_grade_id";

  public static final String DATA_TAG_STATUS = "data_tag_status";

  public static final String DATA_TAG_SOURCE = "data_tag_source";

  public static final String DATA_TAG_RULE_ID = "data_tag_rule_id";

  public static final String DATA_TAG_RECOGNITION_RULE = "data_tag_recognition_rule";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.dataTagId;
  }

}
