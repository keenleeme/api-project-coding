package com.dbappsecurity.aas.module.asset.group.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产分组表
 *
 * @author zhen.li
 * @createTime 2024/07/11 16:55:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_asset_group")
public class AssetGroup extends Model<AssetGroup> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 资产组主键ID
   */
  @NotBlank(message = "资产分组ID不能为空", groups = {UpdateGroup.class})
  @TableId(value = "asset_group_id", type = IdType.ASSIGN_ID)
  private String assetGroupId;

  /**
   * 资产组名称
   */
  @NotBlank(message = "资产分组名称不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "asset_group_name")
  private String assetGroupName;

  /**
   * 授权截止时间类型 1：无限制 2：自定义截止
   */
  @NotNull(message = "授权截止时间类型不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("authorization_deadline_type")
  private Integer authorizationDeadlineType;

  /**
   * 授权截止时间
   */
  @TableField("authorization_deadline")
  private LocalDateTime authorizationDeadline;

  /**
   * 资产组状态 enable：启用 disable：禁用
   */
  @NotNull(message = "资产组状态不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("asset_group_status")
  private String assetGroupStatus;

  /**
   * 资产组说明
   */
  @TableField("asset_group_desc")
  private String assetGroupDesc;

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
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;

  public static final String ASSET_GROUP_ID = "asset_group_id";

  public static final String ASSET_GROUP_NAME = "asset_group_name";

  public static final String AUTHORIZATION_DEADLINE_TYPE = "authorization_deadline_type";

  public static final String AUTHORIZATION_DEADLINE = "authorization_deadline";

  public static final String ASSET_GROUP_STATUS = "asset_group_status";

  public static final String ASSET_GROUP_DESC = "asset_group_desc";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.assetGroupName;
  }

}
