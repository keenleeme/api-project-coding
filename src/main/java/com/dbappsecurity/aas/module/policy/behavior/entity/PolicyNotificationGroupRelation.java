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
 * 策略与通知配置分组关联表
 *
 * @author stream.shen

 * @createTime 2023/02/02 16:30:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_policy_notification_group_relation")
public class PolicyNotificationGroupRelation extends Model<PolicyNotificationGroupRelation> {

  private static final long serialVersionUID = 1L;

  /**
   * 策略与通知配置分组关联主键ID
   */
  @TableId(value = "t_policy_notification_group_relation_id", type = IdType.ASSIGN_ID)
  private String tPolicyNotificationGroupRelationId;

  /**
   * 通知分组配置ID
   */
  @TableField("notification_group_id")
  private String notificationGroupId;

  /**
   * 策略主键ID
   */
  @TableField("policy_id")
  private String policyId;

  /**
   * 策略类型 fragility 脆弱性风险策略 behavior 行为风险策
   */
  @TableField("policy_class")
  private PolicyClassEnum policyClass;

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


  public static final String T_POLICY_NOTIFICATION_GROUP_RELATION_ID = "t_policy_notification_group_relation_id";

  public static final String NOTIFICATION_GROUP_ID = "notification_group_id";

  public static final String POLICY_ID = "policy_id";

  public static final String POLICY_CLASS = "policy_class";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.tPolicyNotificationGroupRelationId;
  }

}
