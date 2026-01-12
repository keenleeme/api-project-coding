package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoConfig;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorBodyClassEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorBodyInfoConverter;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorBodyInfoHandler;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskHandleStatusConverter;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskPolicyLevelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityAiInterpretationMaliciousEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 行为风险表
 *
 * @author stream.shen
 * @createTime 2022/12/22 13:11:00
 */
@Data
@Slf4j
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_risk_behavior")
public class RiskBehavior extends Model<RiskBehavior> {

  private static final long serialVersionUID = 1L;

  /**
   * 行为风险主键ID
   */
  @CommaList
  @NotBlank(message = "行为风险主键ID(riskBehaviorId)必填", groups = {BatchEditGroup.class})
  @TableId(value = "risk_behavior_id", type = IdType.ASSIGN_ID)
  private String riskBehaviorId;

  /**
   * 行为策略主键ID
   */
  @TableField("policy_behavior_id")
  private String policyBehaviorId;

  /**
   * 行为风险策略名称
   */
  @TableField(value = "policy_behavior_name")
  private String policyBehaviorName;

  /**
   * 行为风险策略等级：1低风险，2中风险，3高风险
   */
  @TableField("policy_behavior_level")
  @ExcelProperty(converter = RiskPolicyLevelConverter.class)
  private RiskPolicyLevelEnum policyBehaviorLevel;

  /**
   * 告警日志主键ID
   */
  @TableField("alarm_id")
  private String alarmId;

  /**
   * 行为风险触发主体信息
   */
  @ExcelProperty(converter = RiskBehaviorBodyInfoConverter.class)
  @JsonSerialize(converter = RiskBehaviorBodyInfoHandler.class)
  @TableField("risk_behavior_body_info")
  private String riskBehaviorBodyInfo;

  /**
   * 行为风险触发主体类别：ip IP，account 账号
   */
  @OrderByField(orderSql ="t1.risk_behavior_body_class")
  @TableField("risk_behavior_body_class")
  private RiskBehaviorBodyClassEnum riskBehaviorBodyClass;

  /**
   * 行为风险命中数
   */
  @OrderByField(orderSql ="t1.risk_behavior_hit_num")
  @TableField("risk_behavior_hit_num")
  private Long riskBehaviorHitNum;

  /**
   * 行为风险数据量
   */
  @OrderByField(orderSql ="t1.risk_behavior_data_tag_num")
  @TableField("risk_behavior_data_tag_num")
  private Long riskBehaviorDataTagNum;

  /**
   * 行为风险请求数据标签
   */
  @OrderByField(orderSql ="t1.risk_behavior_req_data_tag_name")
  @TableField("risk_behavior_req_data_tag_name")
  private String riskBehaviorReqDataTagName;

  /**
   * 行为风险返回数据标签
   */
  @OrderByField(orderSql ="t1.risk_behavior_rsp_data_tag_name")
  @TableField("risk_behavior_rsp_data_tag_name")
  private String riskBehaviorRspDataTagName;

  /**
   * 行为风险访问IP所属地域名称
   */
  @TableField("risk_behavior_sip_region_name")
  private String riskBehaviorSipRegionName;

  /**
   * 行为风险当前处置状态：unhandled未处理，excluded已排除，confirmed已确认
   */
  @OrderByField(orderSql ="t1.risk_behavior_curr_handle_status")
  @ExcelProperty(converter = RiskHandleStatusConverter.class)
  @TableField("risk_behavior_curr_handle_status")
  private RiskBehaviorHandleStatusEnum riskBehaviorCurrHandleStatus;

  /**
   * 行为风险当前处置备注
   */
  @TableField("risk_behavior_curr_handle_comment")
  private String riskBehaviorCurrHandleComment;

  /**
   * 行为风险处置账号主键ID
   */
  @TableField("risk_behavior_curr_handle_user_id")
  private String riskBehaviorCurrHandleUserId;

  /**
   * 行为风险当前处置时间
   */
  @OrderByField(orderSql ="t1.risk_behavior_curr_handle_time")
  @TableField("risk_behavior_curr_handle_time")
  private LocalDateTime riskBehaviorCurrHandleTime;

  /**
   * AI解读研判结论 0 待人工研判 1 误报 2 真实
   */
  @TableField("ai_interpretation_analysis_conclusion")
  private RiskFragilityAiInterpretationMaliciousEnum aiInterpretationAnalysisConclusion;

  /**
   * AI解读研判理由
   */
  @TableField("ai_interpretation_analysis_reason")
  private String aiInterpretationAnalysisReason;

  /**
   * AI解读额外风险研判结论
   */
  @TableField("ai_interpretation_other_risk")
  private String aiInterpretationOtherRisk;

  /**
   * AI解读额外风险研判理由
   */
  @TableField("ai_interpretation_other_risk_reason")
  private String aiInterpretationOtherRiskReason;

  /**
   * AI解读额外风险关联的审计日志ID
   */
  @TableField("ai_interpretation_audit_id")
  private String aiInterpretationAuditId;

  /**
   * 发现时间
   */
  @OrderByField(orderSql ="t1.discover_time")
  @TableField("discover_time")
  private LocalDateTime discoverTime;

  /**
   * 最近活跃时间
   */
  @OrderByField(orderSql ="t1.last_active_time")
  @TableField("last_active_time")
  private LocalDateTime lastActiveTime;

  /**
   * 是否不再告警 0 否 1 是
   */
  @TableField("is_no_more_alarm")
  private YesNoEnum isNoMoreAlarm;

  /**
   * 创建时间
   */
  @OrderByField(orderSql ="t1.create_time")
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @OrderByField(orderSql = "t1.update_time")
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;

  @TableField(exist = false)
  @JsonIgnore
  private String riskBehaviorIdAll;

  public static final String RISK_BEHAVIOR_ID = "risk_behavior_id";

  public static final String POLICY_BEHAVIOR_ID = "policy_behavior_id";

  public static final String ALARM_ID = "alarm_id";

  public static final String RISK_BEHAVIOR_BODY_INFO = "risk_behavior_body_info";

  public static final String RISK_BEHAVIOR_BODY_CLASS = "risk_behavior_body_class";

  public static final String RISK_BEHAVIOR_HIT_NUM = "risk_behavior_hit_num";

  public static final String RISK_BEHAVIOR_DATA_TAG_NUM = "risk_behavior_data_tag_num";

  public static final String RISK_BEHAVIOR_DATA_TAG_NAME = "risk_behavior_data_tag_name";

  public static final String RISK_BEHAVIOR_CURR_HANDLE_STATUS = "risk_behavior_curr_handle_status";

  public static final String RISK_BEHAVIOR_CURR_HANDLE_COMMENT = "risk_behavior_curr_handle_comment";

  public static final String RISK_BEHAVIOR_CURR_HANDLE_USER_ID = "risk_behavior_curr_handle_user_id";

  public static final String RISK_BEHAVIOR_CURR_HADNLE_TIME = "risk_behavior_curr_hadnle_time";

  public static final String DISCOVER_TIME = "discover_time";

  public static final String LAST_ACTIVE_TIME = "last_active_time";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.riskBehaviorBodyInfo;
  }

  public RiskBehaviorBodyInfoConfig getBodyInfoConfig(){
    return JSONObject.parseObject(this.getRiskBehaviorBodyInfo(),RiskBehaviorBodyInfoConfig.class);
  }

}
