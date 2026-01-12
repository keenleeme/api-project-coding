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
 * 脆弱性风险处理记录表
 *
 *
 * @author zhen.li

 * @createTime 2022/12/08 14:07:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_risk_fragility_handle_log")
public class RiskFragilityHandleLog extends Model<RiskFragilityHandleLog> {

  private static final long serialVersionUID = 1L;

  /**
   * 脆弱性风险处理记录主键ID
   */
  @TableId(value = "risk_fragility_handle_log_id", type = IdType.ASSIGN_ID)
  private String riskFragilityHandleLogId;

  /**
   * 脆弱性风险主键ID
   */
  @TableField("risk_fragility_id")
  private Long riskFragilityId;

  /**
   * 脆弱性风险处理状态 unhandled 未处理，excluded 已排除，confirmed 已确认，issued 已下发，verifiable 可验证，repaired 已修复
   */
  @TableField("risk_fragility_handle_status")
  private String riskFragilityHandleStatus;

  /**
   * 脆弱性风险处理备注说明
   */
  @TableField("risk_fragility_handle_comment")
  private String riskFragilityHandleComment;

  /**
   * 处理用户ID
   */
  @TableField("handle_user_id")
  private String handleUserId;

  /**
   * 脆弱性风险处理时间
   */
  @TableField("risk_fragility_handle_time")
  private LocalDateTime riskFragilityHandleTime;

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
   * 脆弱性风险测录主键ID
   */
  @JsonIgnore
  @TableField(exist = false)
  private String policyFragilityId;


  public static final String RISK_FRAGILITY_HANDLE_LOG_ID = "risk_fragility_handle_log_id";

  public static final String RISK_FRAGILITY_ID = "risk_fragility_id";

  public static final String RISK_FRAGILITY_HANDLE_STATUS = "risk_fragility_handle_status";

  public static final String RISK_FRAGILITY_HANDLE_COMMENT = "risk_fragility_handle_comment";

  public static final String HANDLE_USER_ID = "handle_user_id";

  public static final String RISK_FRAGILITY_HANDLE_TIME = "risk_fragility_handle_time";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.riskFragilityHandleLogId;
  }

}
