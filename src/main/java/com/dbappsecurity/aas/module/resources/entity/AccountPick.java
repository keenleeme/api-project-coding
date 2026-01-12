package com.dbappsecurity.aas.module.resources.entity;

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
 * 账号提取配置
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_account_pick")
public class AccountPick extends Model<AccountPick> {

  private static final long serialVersionUID = 1L;

  /**
   * 账号提取配置ID
   */
  @TableId(value = "account_pick_id", type = IdType.ASSIGN_ID)
  private String accountPickId;

  /**
   * 账号提取配置注释说明
   */
  @TableField("account_pick_comment")
  private String accountPickComment;

  /**
   * 应用资源ID
   */
  @TableField(value = "app_id")
  private Long appId;

  /**
   * API资源ID
   */
  @TableField("api_id")
  private Long apiId;

  /**
   * 账号提取配置状态：1启用，0禁用
   */
  @TableField("account_pick_status")
  private Integer accountPickStatus;

  /**
   * 账号提取位置配置
   */
  @TableField("account_pick_location")
  private String accountPickLocation;

  /**
   * 账号登录凭证位置配置
   */
  @TableField("account_token_location")
  private String accountTokenLocation;

  /**
   * 账号提取配置来源：auto自动设置，user用户添加
   */
  @TableField("account_pick_source")
  private String accountPickSource;

  /**
   * 账号提取配置创建时间
   */
  @TableField("account_pick_create_time")
  private LocalDateTime accountPickCreateTime;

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


  public static final String ACCOUNT_PICK_ID = "account_pick_id";

  public static final String ACCOUNT_PICK_COMMENT = "account_pick_comment";

  public static final String APP_ID = "app_id";

  public static final String API_ID = "api_id";

  public static final String ACCOUNT_PICK_STATUS = "account_pick_status";

  public static final String ACCOUNT_PICK_LOCATION = "account_pick_location";

  public static final String ACCOUNT_TOKEN_LOCATION = "account_token_location";

  public static final String ACCOUNT_PICK_SOURCE = "account_pick_source";

  public static final String ACCOUNT_PICK_CREATE_TIME = "account_pick_create_time";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.appId;
  }

}
