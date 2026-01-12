package com.dbappsecurity.aas.module.policy.behavior.entity;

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
 * 行为策略指定API和API关联表
 *
 * @author stream.shen

 * @createTime 2023/02/14 12:31:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_policy_behavior_api_api_relation")
public class PolicyBehaviorApiApiRelation extends Model<PolicyBehaviorApiApiRelation> {

  private static final long serialVersionUID = 1L;

  /**
   * 行为策略指定API和API关联主键ID
   */
  @TableId(value = "t_policy_behavior_api_api_relation_id", type = IdType.ASSIGN_ID)
  private String tPolicyBehaviorApiApiRelationId;

  /**
   * API资源主键ID
   */
  @TableField("api_id")
  private String apiId;

  /**
   * 行为风险策略主键ID
   */
  @TableField("policy_behavior_id")
  private String policyBehaviorId;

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


  public static final String T_POLICY_BEHAVIOR_API_API_RELATION_ID = "t_policy_behavior_api_api_relation_id";

  public static final String API_ID = "api_id";

  public static final String POLICY_BEHAVIOR_ID = "policy_behavior_id";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.tPolicyBehaviorApiApiRelationId;
  }

}
