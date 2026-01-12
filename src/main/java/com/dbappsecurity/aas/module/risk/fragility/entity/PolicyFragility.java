package com.dbappsecurity.aas.module.risk.fragility.entity;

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
 * 脆弱性策略配置
 *
 *
 * @author zhen.li

 * @createTime 2022/12/08 14:07:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_policy_fragility")
public class PolicyFragility extends Model<PolicyFragility> {

  private static final long serialVersionUID = 1L;

  /**
   * 脆弱性策略主键ID
   */
  @TableId(value = "policy_fragility_id", type = IdType.ASSIGN_ID)
  private String policyFragilityId;

  /**
   * 脆弱性策略名称
   */
  @TableField("policy_fragility_name")
  private String policyFragilityName;

  /**
   * 脆弱性策略处置建议
   */
  @TableField("policy_fragility_handle_proposal")
  private String policyFragilityHandleProposal;

  /**
   * 脆弱性策略可被利用方式
   */
  @TableField("policy_fragility_usable_way")
  private String policyFragilityUsableWay;

  /**
   * 脆弱性策略状态 disable 禁用，enable 启用
   */
  @TableField("policy_fragility_status")
  private String policyFragilityStatus;

  /**
   * 脆弱性策略严重等级 1-低 2-中 3-高
   */
  @TableField("policy_fragility_level")
  private Integer policyFragilityLevel;

  /**
   * 脆弱性策略通知方式
   */
  @TableField("policy_fragility_notification")
  private String policyFragilityNotification;

  /**
   * 脆弱性策略来源 system 系统内置，user 用户创建
   */
  @TableField("policy_fragility_source")
  private String policyFragilitySource;

  /**
   * 脆弱性策略检测规则配置信息
   */
  @TableField("policy_fragility_check_rule")
  private String policyFragilityCheckRule;

  /**
   * 脆弱性策略例外规则配置信息
   */
  @TableField("policy_fragility_ignore_rule")
  private String policyFragilityIgnoreRule;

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
   * 是否被删除，0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;

  /**
   * ids规则标签ID
   */
  @TableField("ids_tag_id")
  private Integer idsTagId;

  /**
   * ids详细规则数量
   */
  @TableField("ids_rule_count")
  private Integer idsRuleCount;

  /**
   * 脆弱性策略默认告警结果
   */
  @TableField("default_alarm_result")
  private String defaultAlarmResult;

  /**
   * 策略类型
   * @see com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum
   */
  @TableField("policy_fragility_risk_type")
  private String policyFragilityRiskType;

  public static final String POLICY_FRAGILITY_ID = "policy_fragility_id";

  public static final String POLICY_FRAGILITY_NAME = "policy_fragility_name";

  public static final String POLICY_FRAGILITY_HANDLE_PROPOSAL = "policy_fragility_handle_proposal";

  public static final String POLICY_FRAGILITY_USABLE_WAY = "policy_fragility_usable_way";

  public static final String POLICY_FRAGILITY_STATUS = "policy_fragility_status";

  public static final String POLICY_FRAGILITY_LEVEL = "policy_fragility_level";

  public static final String POLICY_FRAGILITY_NOTIFICATION = "policy_fragility_notification";

  public static final String POLICY_FRAGILITY_SOURCE = "policy_fragility_source";

  public static final String POLICY_FRAGILITY_CHECK_RULE = "policy_fragility_check_rule";

  public static final String POLICY_FRAGILITY_CHECK_RULE_EXPRESSION = "policy_fragility_check_rule_expression";

  public static final String POLICY_FRAGILITY_IGNORE_RULE = "policy_fragility_ignore_rule";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  public static final String POLICY_FRAGILITY_RISK_TYPE = "policy_fragility_risk_type";

  @Override
  public Serializable pkVal() {
      return this.policyFragilityId;
  }

}
