package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;

import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 策略与API资源例外关联表
 *
 *
 * @author zhen.li

 * @createTime 2023/01/10 16:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_policy_res_api_ignore_relation")
public class PolicyResApiIgnoreRelation extends Model<PolicyResApiIgnoreRelation> {

  private static final long serialVersionUID = 1L;

  /**
   * 策略与API资源例外关联表ID
   */
  @TableId(value = "t_policy_res_api_ignore_relation_id", type = IdType.ASSIGN_ID)
  private String tPolicyResApiIgnoreRelationId;

  /**
   * 策略ID
   */
  @TableField("policy_id")
  private String policyId;

  /**
   * 策略类型 fragility 脆弱性风险策略 behavior 行为风险策略
   */
  @TableField("policy_class")
  private PolicyClassEnum policyClass;

  /**
   * API资源ID
   */
  @TableField("api_id")
  private String apiId;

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


  public static final String T_POLICY_RES_API_IGNORE_RELATION_ID = "t_policy_res_api_ignore_relation_id";

  public static final String POLICY_ID = "policy_id";

  public static final String POLICY_CLASS = "policy_class";

  public static final String API_ID = "api_id";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.tPolicyResApiIgnoreRelationId;
  }

}
