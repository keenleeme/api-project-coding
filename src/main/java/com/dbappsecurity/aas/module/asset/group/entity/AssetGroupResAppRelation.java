package com.dbappsecurity.aas.module.asset.group.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产组和应用的关联关系表
 *
 * @author zhen.li
 * @createTime 2024/07/11 16:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_asset_group_res_app_relation")
public class AssetGroupResAppRelation extends Model<AssetGroupResAppRelation> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 资产组和应用的关联关系表主键ID
   */
  @TableId(value = "asset_group_res_app_relation_id", type = IdType.ASSIGN_ID)
  private String assetGroupResAppRelationId;

  /**
   * 资产组ID
   */
  @TableField("asset_group_id")
  private String assetGroupId;

  /**
   * 应用ID
   */
  @TableField("app_id")
  private String appId;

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

  public static final String ASSET_GROUP_RES_APP_RELATION_ID = "asset_group_res_app_relation_id";

  public static final String ASSET_GROUP_ID = "asset_group_id";

  public static final String APP_ID = "app_id";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.assetGroupResAppRelationId;
  }

}
