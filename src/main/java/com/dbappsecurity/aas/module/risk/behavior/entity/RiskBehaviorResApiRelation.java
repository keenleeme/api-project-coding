package com.dbappsecurity.aas.module.risk.behavior.entity;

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
 * 行为风险与API资源关联表
 *
 * @author zhen.li
 * @createTime 2024/09/14 17:10:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_risk_behavior_res_api_relation")
public class RiskBehaviorResApiRelation extends Model<RiskBehaviorResApiRelation> {

  private static final long serialVersionUID = 1L;

  /**
   * 行为风险与API资源关联表的主键ID
   */
  @TableId(value = "risk_behavior_res_api_relation_id", type = IdType.ASSIGN_ID)
  private String riskBehaviorResApiRelationId;

  /**
   * 行为风险ID
   */
  @TableField("risk_behavior_id")
  private String riskBehaviorId;

  /**
   * API资源ID
   */
  @TableField("api_id")
  private String apiId;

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


  public static final String RISK_BEHAVIOR_RES_API_RELATION_ID = "risk_behavior_res_api_relation_id";

  public static final String RISK_BEHAVIOR_ID = "risk_behavior_id";

  public static final String API_ID = "api_id";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.riskBehaviorResApiRelationId;
  }

}
