package com.dbappsecurity.aas.module.policy.ssl.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * ssl证书策略配置表
 *
 * @author stream.shen

 * @createTime 2023/03/30 17:37:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_policy_ssl_cert")
public class PolicySslCert extends Model<PolicySslCert> {

  private static final long serialVersionUID = 1L;

  /**
   * ssl证书策略配置主键ID
   */
  @NotNull(message = "ssl证书配置策略主键不能为null",groups = {UpdateGroup.class, BatchEditGroup.class})
  @TableId(value = "policy_ssl_cert_id", type = IdType.ASSIGN_ID)
  private String policySslCertId;

  /**
   * ssl证书私钥名称
   */
  @NotEmpty(message = "ssl证书私钥名称不能为空",groups = {CreateGroup.class,UpdateGroup.class})
  @TableField("policy_ssl_cert_key")
  private String policySslCertKey;

  /**
   * ssl证书私钥密码
   */
  @TableField("policy_ssl_cert_password")
  private String policySslCertPassword;

  /**
   * ssl证书私钥文件路径
   */
  @NotNull(message = "ssl证书私钥文件路径不能为空")
  @TableField(value = "policy_ssl_cert_file_path",updateStrategy = FieldStrategy.NEVER)
  private String policySslCertFilePath;

  /**
   * ssl证书私钥文件MD5
   */
  @TableField(value = "policy_ssl_cert_file_md5",updateStrategy = FieldStrategy.NEVER)
  private String policySslCertFileMd5;

  /**
   * ssl证书状态：enable-启用 disable-禁用
   */
  @OrderByField
  @NotNull(message = "ssl证书配置策略状态必填", groups = {BatchEditGroup.class})
  @TableField("policy_ssl_cert_status")
  private EnableStatusEnum policySslCertStatus;

  /**
   * 创建时间
   */
  @OrderByField
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @OrderByField
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String POLICY_SSL_CERT_ID = "policy_ssl_cert_id";

  public static final String POLICY_SSL_CERT_KEY = "policy_ssl_cert_key";

  public static final String POLICY_SSL_CERT_PASSWORD = "policy_ssl_cert_password";

  public static final String POLICY_SSL_CERT_FILE_PATH = "policy_ssl_cert_file_path";

  public static final String POLICY_SSL_CERT_FILE_MD5 = "policy_ssl_cert_file_md5";

  public static final String POLICY_SSL_CERT_STATUS = "policy_ssl_cert_status";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.policySslCertId;
  }

}
