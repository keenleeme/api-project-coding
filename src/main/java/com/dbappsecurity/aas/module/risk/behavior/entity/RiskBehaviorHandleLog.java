package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 行为风险处置记录表
 *
 * @author stream.shen

 * @createTime 2022/12/22 13:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_risk_behavior_handle_log")
public class RiskBehaviorHandleLog extends Model<RiskBehaviorHandleLog> {

  private static final long serialVersionUID = 1L;

  /**
   * 行为风险处置记录主键ID
   */
  @TableId(value = "risk_behavior_handle_log_id", type = IdType.ASSIGN_ID)
  private String riskBehaviorHandleLogId;

  /**
   * 行为风险主键ID
   */
  @TableField("risk_behavior_id")
  private String riskBehaviorId;

  /**
   * 行为风险处置账号主键ID
   */
  @TableField("risk_behavior_handle_user_id")
  private String riskBehaviorHandleUserId;

  /**
   * 行为风险处置状态：unhandled未处理，excluded已排除，confirmed已确认
   */
  @TableField("risk_behavior_handle_status")
  private RiskBehaviorHandleStatusEnum riskBehaviorHandleStatus;

  /**
   * 行为风险处置备注
   */
  @TableField("risk_behavior_handle_comment")
  private String riskBehaviorHandleComment;

  /**
   * 行为风险处置时间
   */
  @TableField("risk_behavior_handle_time")
  private LocalDateTime riskBehaviorHandleTime;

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


  public static final String RISK_BEHAVIOR_HANDLE_LOG_ID = "risk_behavior_handle_log_id";

  public static final String RISK_BEHAVIOR_ID = "risk_behavior_id";

  public static final String RISK_BEHAVIOR_HANDLE_USER_ID = "risk_behavior_handle_user_id";

  public static final String RISK_BEHAVIOR_HANDLE_STATUS = "risk_behavior_handle_status";

  public static final String RISK_BEHAVIOR_HANDLE_COMMENT = "risk_behavior_handle_comment";

  public static final String RISK_BEHAVIOR_HANDLE_TIME = "risk_behavior_handle_time";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.riskBehaviorHandleLogId;
  }

}
