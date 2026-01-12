package com.dbappsecurity.aas.module.resources.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号资源
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_res_account")
public class ResAccount extends Model<ResAccount> {

  private static final long serialVersionUID = 1L;

  /**
   * 账号资源ID
   */
  @TableId(value = "account_id", type = IdType.ASSIGN_ID)
  private String accountId;

  /**
   * 账号内容
   */
  @TableField(value = "account_value")
  private String accountValue;

  /**
   * 账号备注说明
   */
  @TableField("account_comment")
  private String accountComment;

  /**
   * 生命周期：新发现/new、活跃/active、复活/relive、疑似下线/offline
   */
  @TableField(value = "account_life_cycle")
  private ResLifeCycleEnum accountLifeCycle;

  /**
   * 账号关联的应用ID
   */
  @TableField("app_id")
  private String appId;

  /**
   * 请求数据标签，多个以逗号分隔
   */
  @TableField(value = "req_data_tag_name", updateStrategy = FieldStrategy.NOT_NULL)
  private String reqDataTagName;

  /**
   * 返回数据标签，多个以逗号分隔
   */
  @TableField(value = "rsp_data_tag_name", updateStrategy = FieldStrategy.NOT_NULL)
  private String rspDataTagName;

  /**
   * 发现时间
   */
  @TableField("discover_time")
  private LocalDateTime discoverTime;

  /**
   * 最近活跃时间
   */
  @TableField("last_active_time")
  private LocalDateTime lastActiveTime;

  /**
   * 最近复活时间
   */
  @TableField("last_relive_time")
  private LocalDateTime lastReliveTime;

  /**
   * 是否出境(0-未出境 1-出境)
   */
  @TableField("is_depart_frontier")
  private Integer isDepartFrontier;

  /**
   * 是否出域(0-未出域 1-出域)
   */
  @TableField("is_depart_security_domain")
  private Integer isDepartSecurityDomain;

  /**
   * 是否有效账号(0-否 1-是)
   */
  @TableField("is_valid_login_user")
  private Integer isValidLoginUser;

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

  public static final String ACCOUNT_ID = "account_id";

  public static final String ACCOUNT_VALUE = "account_value";

  public static final String ACCOUNT_COMMENT = "account_comment";

  public static final String ACCOUNT_LIFE_CYCLE = "accountLifeCycle";

  public static final String APP_ID = "app_id";

  public static final String REQ_DATA_TAG_NAME = "req_data_tag_name";

  public static final String RSP_DATA_TAG_NAME = "rsp_data_tag_name";

  public static final String DISCOVER_TIME = "discover_time";

  public static final String LAST_ACTIVE_TIME = "last_active_time";

  public static final String IS_DEPART_FRONTIER = "is_depart_frontier";

  public static final String IS_DEPART_SECURITY_DOMAIN = "is_depart_security_domain";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.accountValue;
  }

}
