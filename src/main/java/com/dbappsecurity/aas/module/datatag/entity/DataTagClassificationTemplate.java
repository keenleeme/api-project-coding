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
 * 数据标签分类分级模板
 *
 *
 * @author zhen.li

 * @createTime 2022/12/22 15:17:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_data_tag_classification_template")
public class DataTagClassificationTemplate extends Model<DataTagClassificationTemplate> {

  private static final long serialVersionUID = 1L;

  /**
   * 数据标签分类分级模板ID
   */
  @TableId(value = "data_tag_classification_template_id", type = IdType.ASSIGN_ID)
  private String dataTagClassificationTemplateId;

  /**
   * 数据标签分类分级模板名称
   */
  @TableField(value = "data_tag_classification_template_name")
  private String dataTagClassificationTemplateName;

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

  /**
   * 数据标签分类分级模板状态 enable 启用 disable 禁用
   */
  @TableField("data_tag_classification_template_status")
  private String dataTagClassificationTemplateStatus;


  public static final String DATA_TAG_CLASSIFICATION_TEMPLATE_ID = "data_tag_classification_template_id";

  public static final String DATA_TAG_CLASSIFICATION_TEMPLATE_NAME = "data_tag_classification_template_name";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  public static final String DATA_TAG_CLASSIFICATION_TEMPLATE_STATUS = "data_tag_classification_template_status";

  @Override
  public Serializable pkVal() {
      return this.dataTagClassificationTemplateName;
  }

}
