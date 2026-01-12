package com.dbappsecurity.aas.module.policy.behavior.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 策略与ACCOUNT资源例外关联表
 *
 * @author stream.shen

 * @createTime 2023/02/15 11:13:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_policy_res_account_ignore_relation")
public class PolicyResAccountIgnoreRelation extends Model<PolicyResAccountIgnoreRelation> {

  private static final long serialVersionUID = 1L;

  /**
   * 策略与ACCOUNT资源例外关联表ID
   */
  @TableId(value = "t_policy_res_account_ignore_relation_id", type = IdType.ASSIGN_ID)
  private String tPolicyResAccountIgnoreRelationId;

  /**
   * 策略ID
   */
  @TableField(value = "policy_id")
  private String policyId;

  /**
   * 策略类型 fragility 脆弱性风险策略 behavior 行为风险策略
   */
  @TableField("policy_class")
  private PolicyClassEnum policyClass;

  /**
   * ACCOUNT资源ID
   */
  @TableField(value = "account_id")
  private String accountId;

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


  public static final String T_POLICY_RES_ACCOUNT_IGNORE_RELATION_ID = "t_policy_res_account_ignore_relation_id";

  public static final String POLICY_ID = "policy_id";

  public static final String POLICY_CLASS = "policy_class";

  public static final String ACCOUNT_ID = "account_id";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.accountId;
  }

}
