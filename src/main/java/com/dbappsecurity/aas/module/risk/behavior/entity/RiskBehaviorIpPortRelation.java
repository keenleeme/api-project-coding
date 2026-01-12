package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 行为风险映射ip和port关联关系表
 *
 *
 * @author zhen.li

 * @createTime 2023/12/26 17:24:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_risk_behavior_ip_port_relation")
public class RiskBehaviorIpPortRelation extends Model<RiskBehaviorIpPortRelation> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 行为风险映射ip和port关联关系主键ID
   */
  @TableId(value = "risk_behavior_ip_port_relation_id", type = IdType.ASSIGN_ID)
  private String riskBehaviorIpPortRelationId;

  /**
   * 行为风险主键ID
   */
  @TableField("risk_behavior_id")
  private Long riskBehaviorId;

  /**
   * 应用资源ID
   */
  @TableField("app_id")
  private String appId;

  /**
   * 应用IP
   */
  @TableField("app_ip")
  private String appIp;

  /**
   * 应用端口
   */
  @TableField("app_port")
  private Integer appPort;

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


  public static final String RISK_BEHAVIOR_IP_PORT_RELATION_ID = "risk_behavior_ip_port_relation_id";

  public static final String RISK_BEHAVIOR_ID = "risk_behavior_id";

  public static final String APP_IP = "app_ip";

  public static final String APP_PORT = "app_port";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.riskBehaviorIpPortRelationId;
  }

}
