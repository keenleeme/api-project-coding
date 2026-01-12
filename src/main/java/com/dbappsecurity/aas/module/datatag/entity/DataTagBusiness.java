package com.dbappsecurity.aas.module.datatag.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 业务数据标签表
 *
 * @author zhen.li
 * @createTime 2024/07/18 20:31:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_data_tag_business")
public class DataTagBusiness extends Model<DataTagBusiness> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 业务数据标签主键ID
   */
  @NotBlank(message = "业务数据标签主键ID不能为空", groups = {UpdateGroup.class})
  @TableId(value = "data_tag_business_id", type = IdType.ASSIGN_ID)
  private String dataTagBusinessId;

  /**
   * 业务数据标签名称
   */
  @NotBlank(message = "业务数据标签名称不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "data_tag_business_name")
  private String dataTagBusinessName;

  /**
   * 业务数据标签描述
   */
  @NotBlank(message = "业务数据标签描述不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("data_tag_business_desc")
  private String dataTagBusinessDesc;

  /**
   * 业务数据标签状态 enable：启用 disable：禁用
   */
  @TableField("data_tag_business_status")
  private String dataTagBusinessStatus;

  /**
   * 业务数据标签来源 system：系统内置 user：用户添加
   */
  @TableField("data_tag_business_source")
  private String dataTagBusinessSource;

  /**
   * 创建时间
   */
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  @OrderByField(name = "lastActiveTime", orderSql = "create_time")
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;

  public static final String DATA_TAG_BUSINESS_ID = "data_tag_business_id";

  public static final String DATA_TAG_BUSINESS_NAME = "data_tag_business_name";

  public static final String DATA_TAG_BUSINESS_DESC = "data_tag_business_desc";

  public static final String DATA_TAG_BUSINESS_STATUS = "data_tag_business_status";

  public static final String DATA_TAG_BUSINESS_SOURCE = "data_tag_business_source";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.dataTagBusinessName;
  }

}
