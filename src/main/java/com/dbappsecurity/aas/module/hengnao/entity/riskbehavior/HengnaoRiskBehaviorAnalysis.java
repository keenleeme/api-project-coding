package com.dbappsecurity.aas.module.hengnao.entity.riskbehavior;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑行为风险研判表
 *
 * @author zhen.li
 * @createTime 2024/10/23 11:07:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_hengnao_risk_behavior_analysis")
public class HengnaoRiskBehaviorAnalysis extends Model<HengnaoRiskBehaviorAnalysis> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 恒脑行为风险研判ID
   */
  @TableId(value = "hengnao_risk_behavior_analysis_id", type = IdType.ASSIGN_ID)
  private String hengnaoRiskBehaviorAnalysisId;

  /**
   * 恒脑接口调用记录ID
   */
  @TableField("hengnao_api_call_log_id")
  private String hengnaoApiCallLogId;

  /**
   * 行为风险ID
   */
  @TableField("risk_behavior_id")
  private String riskBehaviorId;

  /**
   * 审计日志ID
   */
  @TableField("audit_id")
  private String auditId;

  /**
   * 行为风险策略名称
   */
  @TableField("policy_behavior_name")
  private String policyBehaviorName;

  /**
   * 研判结论 误报；真实；无法判断
   */
  @TableField("analysis_conclusion")
  private String analysisConclusion;

  /**
   * 研判理由
   */
  @TableField("analysis_reason")
  private String analysisReason;

  /**
   * 额外风险研判结论
   */
  @TableField("other_risk")
  private String otherRisk;

  /**
   * 额外风险研判理由
   */
  @TableField("other_risk_reason")
  private String otherRiskReason;

  /**
   * 状态码 0 成功 非0 失败
   */
  @TableField("status_code")
  private String statusCode;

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


  public static final String HENGNAO_RISK_BEHAVIOR_ANALYSIS_ID = "hengnao_risk_behavior_analysis_id";

  public static final String RISK_BEHAVIOR_ID = "risk_behavior_id";

  public static final String AUDIT_ID = "audit_id";

  public static final String POLICY_BEHAVIOR_NAME = "policy_behavior_name";

  public static final String ANALYSIS_CONCLUSION = "analysis_conclusion";

  public static final String ANALYSIS_REASON = "analysis_reason";

  public static final String OTHER_RISK = "other_risk";

  public static final String OTHER_RISK_REASON = "other_risk_reason";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.hengnaoRiskBehaviorAnalysisId;
  }

}
