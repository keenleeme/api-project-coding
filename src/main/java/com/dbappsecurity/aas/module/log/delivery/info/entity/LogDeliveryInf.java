package com.dbappsecurity.aas.module.log.delivery.info.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.fasterxml.jackson.annotation.JsonValue;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 *
 * 日志外送接口
 *
 * @author stream.shen

 * @createTime 2022/05/26 20:13:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_log_delivery_inf")
public class LogDeliveryInf extends Model<LogDeliveryInf> {

  private static final long serialVersionUID = 1L;

  /**
   * 日志外送接口ID
   */
  @NotBlank(message = "日志外送接口ID(logDeliveryInfId)必填", groups = {UpdateGroup.class})
  @TableId(value = "log_delivery_inf_id", type = IdType.ASSIGN_ID)
  private String logDeliveryInfId;

  /**
   * 日志外送接口名称
   */
  @NotBlank(message = "日志外送接口名称不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("log_delivery_inf_name")
  private String logDeliveryInfName;

  /**
   * 日志外送接口类型：kafka、syslog
   */
  @NotNull(message = "日志外送接口类型(logDeliveryInfType)必填", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("log_delivery_inf_type")
  private LogDeliveryInfTypeEnum logDeliveryInfType;

  /**
   * 日志外送配置JSON，不同的接口类型的配置不一样
   */
  @NotBlank(message = "日志外送配置JSON(logDeliveryInfConfig)必填", groups = {CreateGroup.class,UpdateGroup.class})
  @TableField("log_delivery_inf_config")
  private String logDeliveryInfConfig;

  /**
   * 审计日志外送模板
   */
  @TableField("audit_log_delivery_template")
  private String auditLogDeliveryTemplate;

  /**
   * 告警日志外送模板
   */
  @TableField("alarm_log_delivery_template")
  private String alarmLogDeliveryTemplate;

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


  public static final String LOG_DELIVERY_INF_ID = "log_delivery_inf_id";

  public static final String LOG_DELIVERY_INF_NAME = "log_delivery_inf_name";

  public static final String LOG_DELIVERY_INF_TYPE = "log_delivery_inf_type";

  public static final String LOG_DELIVERY_INF_CONFIG = "log_delivery_inf_config";

  public static final String AUDIT_LOG_DELIVERY_TEMPLATE = "audit_log_delivery_template";

  public static final String ALARM_LOG_DELIVERY_TEMPLATE = "alarm_log_delivery_template";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.logDeliveryInfType;
  }



  /**
   * 日志外送接口类型
   */
  @Getter
  @AllArgsConstructor
  public enum LogDeliveryInfTypeEnum {
    /**
     * kafka
     */
    KAFKA("kafka"),

    /**
     * syslog
     */
    SYSLOG("syslog");

    /**
     * 状态值
     */
    @EnumValue
    @JsonValue
    private final String value;

    @Override
    public String toString() {
      return this.value;
    }
  }

}
