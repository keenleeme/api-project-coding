package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityAiInterpretationMaliciousEnumExcelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityAiInterpretationSuccessEnumExcelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityPolicyLevelExcelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityAiInterpretationMaliciousEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityAiInterpretationSuccessEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import java.io.Serializable;
import java.time.LocalDateTime;

import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityHandleStatusExcelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 脆弱性风险
 *
 *
 * @author zhen.li

 * @createTime 2022/12/08 14:07:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_risk_fragility")
public class RiskFragility extends Model<RiskFragility> {

  private static final long serialVersionUID = 1L;

  /**
   * 脆弱性风险主键ID
   */
  @TableId(value = "risk_fragility_id", type = IdType.ASSIGN_ID)
  private String riskFragilityId;

  /**
   * 应用资源ID
   */
  @TableField("app_id")
  private String appId;

  /**
   * API资源ID
   */
  @TableField(value = "api_id")
  private String apiId;

  /**
   * 告警ID
   */
  @TableField("alarm_id")
  private String alarmId;

  /**
   * 脆弱性策略ID
   */
  @TableField(value = "policy_fragility_id")
  private String policyFragilityId;

  /**
   * 脆弱性策略名称
   */
  @TableField("policy_fragility_name")
  private String policyFragilityName;

  /**
   * 脆弱性策略严重等级 1-低 2-中 3-高
   */
  @TableField("policy_fragility_level")
  @ExcelProperty(converter = RiskFragilityPolicyLevelExcelConverter.class)
  private RiskPolicyLevelEnum policyFragilityLevel;

  /**
   * 发现时间
   */
  @TableField("discover_time")
  @OrderByField(name = "discoverTime", orderSql = "discoverTime")
  private LocalDateTime discoverTime;

  /**
   * 最近活跃时间
   */
  @TableField("last_active_time")
  @OrderByField(name = "lastActiveTime", orderSql = "lastActiveTime")
  private LocalDateTime lastActiveTime;

  /**
   * 脆弱性风险当前处理状态 unhandled 未处理，excluded 已排除，confirmed 已确认，issued 已下发，verifiable 可验证，repaired 已修复
   */
  @TableField("risk_fragility_curr_handle_status")
  @ExcelProperty(converter = RiskFragilityHandleStatusExcelConverter.class)
  private RiskFragilityHandleStatusEnum riskFragilityCurrHandleStatus;

  /**
   * 脆弱性风险当前处理备注说明
   */
  @TableField("risk_fragility_curr_handle_comment")
  private String riskFragilityCurrHandleComment;

  /**
   * 脆弱性风险当前处理用户ID
   */
  @TableField("risk_fragility_curr_handle_user_id")
  private String riskFragilityCurrHandleUserId;

  /**
   * 脆弱性风险当前处理时间
   */
  @TableField("risk_fragility_curr_handle_time")
  private LocalDateTime riskFragilityCurrHandleTime;

  /**
   * 是否不再告警 0 否 1 是
   */
  @TableField("is_no_more_alarm")
  private Integer isNoMoreAlarm;
  /**
   * 脆弱风险最后一次响应状态 默认1，成功1，失败0,尝试2
   */
  @JsonIgnore
  @TableField("risk_fragility_rsp_success")
  private Integer riskFragilityRspSuccess;

  /**
   *AI解读是否为攻击行为 0 未知 1 正常 2 恶意
   */
  @TableField("ai_interpretation_is_malicious")
  @ExcelProperty(converter = RiskFragilityAiInterpretationMaliciousEnumExcelConverter.class)
  private RiskFragilityAiInterpretationMaliciousEnum aiInterpretationIsMalicious;

  /**
   * AI解读是否攻击成功 0 是 1 否 2 未知
   */
  @TableField("ai_interpretation_is_success")
  @ExcelProperty(converter = RiskFragilityAiInterpretationSuccessEnumExcelConverter.class)
  private RiskFragilityAiInterpretationSuccessEnum aiInterpretationIsSuccess;

  /**
   * AI解读研判信息汇总
   */
  @TableField("ai_interpretation_result")
  private String aiInterpretationResult;

  /**
   * AI解读研判处置建议
   */
  @TableField("ai_interpretation_advisor")
  private String aiInterpretationAdvisor;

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

  /**
   * 当前脆弱性风险是否已修复
   */
  @TableField(exist = false)
  private YesNoEnum riskFragilityCurrHandleIsRepaired;

  public static final String RISK_FRAGILITY_ID = "risk_fragility_id";

  public static final String APP_ID = "app_id";

  public static final String API_ID = "api_id";

  public static final String ALARM_ID = "alarm_id";

  public static final String POLICY_FRAGILITY_ID = "policy_fragility_id";

  public static final String RISK_FRAGILITY_CURR_HANDLE_STATUS = "risk_fragility_curr_handle_status";

  public static final String RISK_FRAGILITY_CURR_HANDLE_COMMENT = "risk_fragility_curr_handle_comment";

  public static final String DISCOVER_TIME = "discover_time";

  public static final String LAST_ACTIVE_TIME = "last_active_time";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.policyFragilityId;
  }

}
