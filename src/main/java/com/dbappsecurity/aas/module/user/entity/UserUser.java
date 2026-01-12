package com.dbappsecurity.aas.module.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 用户表
 *
 * @author stream.shen
 * @createTime 2024/10/12 14:03:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("user_user")
public class UserUser extends Model<UserUser> {

  private static final long serialVersionUID = 1L;

  /**
   * 用户ID, uuid
   */
  @TableId(value = "user_id", type = IdType.ASSIGN_ID)
  private String userId;

  /**
   * 用户名
   */
  @TableField(value = "user_name")
  private String userName;

  /**
   * 备注信息
   */
  @TableField("user_desc")
  private String userDesc;

  /**
   * 角色
   */
  @TableField("role_id")
  private String roleId;

  /**
   * 启禁用(0:禁用;1:启用)
   */
  @TableField("enable")
  private Boolean enable;

  /**
   * 密码
   */
  @TableField("password")
  private String password;

  /**
   * 手机号码
   */
  @TableField("phone")
  private String phone;

  /**
   * 邮箱地址
   */
  @TableField("email")
  private String email;

  /**
   * 认证方式
   */
  @TableField("auth_type")
  private String authType;

  /**
   * IP访问控制
   */
  @TableField("acl_ip")
  private String aclIp;

  /**
   * 时间访问控制
   */
  @TableField("acl_time")
  private String aclTime;

  /**
   * 所属租户ID
   */
  @TableField(value = "tenant_id")
  private String tenantId;

  /**
   * 扩展字段
   */
  @TableField("extend")
  private String extend;

  /**
   * 密码更改时间
   */
  @TableField("pwd_modify_time")
  private Long pwdModifyTime;

  /**
   * 用户创建时间
   */
  @TableField("created_at")
  private Long createdAt;

  /**
   * 资产权限类型
   */
  @TableField("asset_authority_type")
  private String assetAuthorityType;

  /**
   * 敏感数据脱敏状态：enable 脱敏 disable 不脱敏
   */
  @TableField("desensitization_status")
  private EnableStatusEnum desensitizationStatus;

  public static final String USER_ID = "user_id";

  public static final String USER_NAME = "user_name";

  public static final String USER_DESC = "user_desc";

  public static final String ROLE_ID = "role_id";

  public static final String ENABLE = "enable";

  public static final String PASSWORD = "password";

  public static final String PHONE = "phone";

  public static final String EMAIL = "email";

  public static final String AUTH_TYPE = "auth_type";

  public static final String ACL_IP = "acl_ip";

  public static final String ACL_TIME = "acl_time";

  public static final String TENANT_ID = "tenant_id";

  public static final String EXTEND = "extend";

  public static final String PWD_MODIFY_TIME = "pwd_modify_time";

  public static final String CREATED_AT = "created_at";

  public static final String ASSET_AUTHORITY_TYPE = "asset_authority_type";

  public static final String DESENSITIZATION_STATUS = "desensitization_status";

  @Override
  public Serializable pkVal() {
      return this.tenantId;
  }

}
