package com.dbappsecurity.aas.module.policy.behavior.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.DataEyeRuleTypeEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 行为风险策略表
 *
 * @author stream.shen

 * @createTime 2022/12/21 17:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_policy_behavior")
public class PolicyBehavior extends Model<PolicyBehavior> {

  private static final long serialVersionUID = 1L;

  /**
   * 行为风险策略主键ID
   */
  @NotBlank(message = "行为风险策略主键ID(policyBehaviorId)必填", groups = {UpdateGroup.class, BatchEditGroup.class})
  @TableId(value = "policy_behavior_id", type = IdType.ASSIGN_ID)
  private String policyBehaviorId;

  /**
   * 行为风险策略名称
   */
  @NotBlank(message = "行为风险策略名称不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "policy_behavior_name",updateStrategy = FieldStrategy.NOT_EMPTY, insertStrategy = FieldStrategy.NOT_EMPTY)
  private String policyBehaviorName;

  /**
   * 行为风险策略状态：disable未启用，enable启用
   */
  @OrderByField
  @NotNull(message = "行为风险策略状态必填", groups = {BatchEditGroup.class})
  @TableField("policy_behavior_status")
  private StatusEnum policyBehaviorStatus;

  /**
   * 行为风险策略来源：system系统内置，user用户添加
   */
  @OrderByField
  @Null(message = "行为风险策略来源不可指定", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "policy_behavior_source", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
  private SourceEnum policyBehaviorSource;

  /**
   * 行为风险策略描述
   */
  @TableField("policy_behavior_desc")
  private String policyBehaviorDesc;

  /**
   * 行为风险策略等级：1低风险，2中风险，3高风险
   */
  @OrderByField
  @NotNull(message = "", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("policy_behavior_level")
  private RiskPolicyLevelEnum policyBehaviorLevel;

  /**
   * 行为风险策略主体
   */
  @NotBlank(message = "行为风险策略主体必填",groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("policy_behavior_body")
  private String policyBehaviorBody;

  /**
   * 行为风险指定API
   */
  @NotBlank(message = "行为风险指定API必填",groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("policy_behavior_api")
  private String policyBehaviorApi;

  /**
   * 行为风险通知方式
   */
  @NotBlank(message = "行为风险通知方式必填",groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("policy_behavior_notification")
  private String policyBehaviorNotification;

  /**
   * 行为风险策略检测规则配置
   */
  @NotBlank(message = "行为风险策略检测规则必填",groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("policy_behavior_check_rule")
  private String policyBehaviorCheckRule;

  /**
   * 行为风险策略例外规则配置
   */
  @NotBlank(message = "行为风险策略例外规则必填",groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("policy_behavior_ignore_rule")
  private String policyBehaviorIgnoreRule;

  /**
   * 行为风险指定协议
   */
  @TableField("policy_behavior_protocol")
  private String policyBehaviorProtocol;

  /**
   * 行为风险指定日志类型
   */
  @TableField("policy_behavior_log_type")
  private String policyBehaviorLogType;

  /**
   * 行为风险策略类型 aas, dataEye
   */
  @TableField("policy_behavior_type")
  private DataEyeRuleTypeEnum policyBehaviorType;

  /**
   * 策略类型
   * @see com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyBehaviorRiskTypeEnum
   */
  @TableField(value = "policy_behavior_risk_type")
  private String policyBehaviorRiskType;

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


  public static final String POLICY_BEHAVIOR_ID = "policy_behavior_id";

  public static final String POLICY_BEHAVIOR_NAME = "policy_behavior_name";

  public static final String POLICY_BEHAVIOR_STATUS = "policy_behavior_status";

  public static final String POLICY_BEHAVIOR_SOURCE = "policy_behavior_source";

  public static final String POLICY_BEHAVIOR_DESC = "policy_behavior_desc";

  public static final String POLICY_BEHAVIOR_LEVEL = "policy_behavior_level";

  public static final String POLICY_BEHAVIOR_BODY = "policy_behavior_body";

  public static final String POLICY_BEHAVIOR_API = "policy_behavior_api";

  public static final String POLICY_BEHAVIOR_NOTIFICATION = "policy_behavior_notification";

  public static final String POLICY_BEHAVIOR_CHECK_RULE = "policy_behavior_check_rule";

  public static final String POLICY_BEHAVIOR_IGNORE_RULE = "policy_behavior_ignore_rule";

  public static final String POLICY_BEHAVIOR_TYPE = "policy_behavior_type";

  public static final String POLICY_BEHAVIOR_RISK_TYPE = "policy_behavior_risk_type";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.policyBehaviorId;
  }

}
