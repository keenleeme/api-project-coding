package com.dbappsecurity.aas.module.hengnao.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 风险行为纠偏表
 *
 * @author stream.shen

 * @createTime 2024/04/09 10:55:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_correct_deviation_risk_fragility")
public class CorrectDeviationRiskFragility extends Model<CorrectDeviationRiskFragility> {

  private static final long serialVersionUID = 1L;

  /**
   * 风险行为纠偏主键ID
   */
  @NotBlank(message = "风险行为纠偏表主键ID不能为空", groups = {UpdateGroup.class})
  @TableId("correct_deviation_risk_fragility_id")
  private String correctDeviationRiskFragilityId;

  /**
   * 恒脑接口调用记录ID
   */
  @TableField("hengnao_api_call_log_id")
  private String hengnaoApiCallLogId;

  /**
   * 脆弱性风险ID
   */
  @TableField("risk_fragility_id")
  private String riskFragilityId;

  /**
   * 告警日志ID
   */
  @TableField("alarm_id")
  private String alarmId;

  /**
   * API资源ID
   */
  @TableField("api_id")
  private String apiId;

  /**
   * 研判信息汇总
   */
  @TableField("result")
  private String result;

  /**
   * 风险研判处置建议
   */
  @TableField("advisor")
  private String advisor;

  /**
   * 风险等级 0 未知 1 正常 2 恶意
   */
  @TableField("risk_level")
  private Integer riskLevel;

  /**
   * 是否恶意攻击 0 未知 1 正常 2 恶意
   */
  @TableField("is_malicious")
  private Integer isMalicious;

  /**
   * 攻击类型
   */
  @TableField("attack_type")
  private String attackType;

  /**
   * 攻击载荷
   */
  @TableField("attack_payload")
  private String attackPayload;

  /**
   * 攻击载荷解读信息
   */
  @TableField("attack_analyze")
  private String attackAnalyze;

  /**
   * 攻击意图
   * <p>正常业务 扫面探测 真实攻击</p>
   */
  @TableField("attack_intent")
  private String attackIntent;

  /**
   * 攻击是否成功 0 否 1 是 2 未知
   */
  @TableField("is_success")
  private Integer isSuccess;

  /**
   * 状态码 0成功 非0失败
   */
  @TableField("status_code")
  private String statusCode;

  /**
   * 处理状态 unhandled 未处理 ignored 已忽略 handled 已处理
   */
  @TableField("handle_status")
  private HengnaoHandleStatusEnum handleStatus;

  /**
   * API接口路径
   */
  @TableField(exist = false)
  private String apiPath;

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
   * API风险纠偏原因
   */
  @TableField(exist = false)
  private String correctionReason;

  /**
   * 脆弱性风险策略名称
   */
  @TableField(exist = false)
  private String policyFragilityName;

  /**
   * 操作用户主键ID
   */
  @TableField(exist = false)
  private String handleUserId;

  /**
   * 请求报文
   */
  @TableField(exist = false)
  private String reqBody;

  /**
   * 响应报文
   */
  @TableField(exist = false)
  private String rspBody;

  /**
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String CORRECT_DEVIATION_RISK_FRAGILITY_ID = "correct_deviation_risk_fragility_id";

  public static final String HENGNAO_API_CALL_LOG_ID = "hengnao_api_call_log_id";

  public static final String RISK_FRAGILITY_ID = "risk_fragility_id";

  public static final String API_ID = "api_id";

  public static final String RESULT = "result";

  public static final String RISK_LEVEL = "risk_level";

  public static final String IS_MALICIOUS = "is_malicious";

  public static final String ATTACK_TYPE = "attack_type";

  public static final String ATTACK_PAYLOAD = "attack_payload";

  public static final String ATTACK_ANALYZE = "attack_analyze";

  public static final String ATTACK_INTENT = "attack_intent";

  public static final String IS_SUCCESS = "is_success";

  public static final String STATUS_CODE = "status_code";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.correctDeviationRiskFragilityId;
  }

}
