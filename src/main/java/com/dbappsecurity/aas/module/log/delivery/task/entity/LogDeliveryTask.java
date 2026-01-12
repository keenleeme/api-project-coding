package com.dbappsecurity.aas.module.log.delivery.task.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 日志外送任务
 *
 * @author stream.shen
 * @createTime 2022/05/26 20:13:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_log_delivery_task")
public class LogDeliveryTask extends Model<LogDeliveryTask> {

  private static final long serialVersionUID = 1L;

  /**
   * 日志外送任务主键ID
   */
  @NotBlank(message = "日志外送任务主键ID(logDeliveryTaskId)必填", groups = {UpdateGroup.class})
  @TableId(value = "log_delivery_task_id", type = IdType.ASSIGN_ID)
  private String logDeliveryTaskId;

  /**
   * 日志外送任务名称
   */
  @NotBlank(message = "日志外送任务名称(logDeliveryTaskName)不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("log_delivery_task_name")
  private String logDeliveryTaskName;

  /**
   * 日志外送接口ID
   */
  @NotBlank(message = "日志外送接口ID(logDeliveryInfId)不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("log_delivery_inf_id")
  private String logDeliveryInfId;

  /**
   * 日志外送的日志类型：audit审计日志，alarm告警日志，多个日志类型用逗号分隔
   */
  @NotBlank(message = "日志外送的日志类型(logDeliveryLogType)不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("log_delivery_log_type")
  private String logDeliveryLogType;

  /**
   * 日志外送任务匹配条件：json对象key值：protoApp应用层协议
   */
  @NotEmpty(message = "日志外送任务匹配条件JSON(logDeliveryMatchConfig)不能为空或null", groups = {CreateGroup.class,
      UpdateGroup.class})

  @TableField("log_delivery_match_config")
  private String logDeliveryMatchConfig;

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


  public static final String LOG_DELIVERY_TASK_ID = "log_delivery_task_id";

  public static final String LOG_DELIVERY_TASK_NAME = "log_delivery_task_name";

  public static final String LOG_DELIVERY_INF_ID = "log_delivery_inf_id";

  public static final String LOG_DELIVERY_LOG_TYPE = "log_delivery_log_type";

  public static final String LOG_DELIVERY_MATCH_CONFIG = "log_delivery_match_config";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.logDeliveryInfId;
  }

}
