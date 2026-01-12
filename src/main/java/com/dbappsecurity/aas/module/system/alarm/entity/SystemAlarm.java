package com.dbappsecurity.aas.module.system.alarm.entity;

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
 * 系统告警
 *
 *
 * @author spike.wang

 * @createTime 2022/05/30 21:47:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_system_alarm")
public class SystemAlarm extends Model<SystemAlarm> {

  private static final long serialVersionUID = 1L;

  /**
   * 系统告警主键ID
   */
  @TableId(value = "system_alarm_id", type = IdType.ASSIGN_ID)
  private String systemAlarmId;

  /**
   * 系统告警发生时间（Unix时间戳毫秒）
   */
  @TableField("system_alarm_time")
  private LocalDateTime systemAlarmTime;

  /**
   * 系统告警来源主机
   */
  @TableField("system_alarm_from_host")
  private String systemAlarmFromHost;

  /**
   * 系统告警的节点实例ID
   */
  @TableField("system_alarm_instance_id")
  private String systemAlarmInstanceId;

  /**
   * 产生系统告警的组件名称
   */
  @TableField("system_alarm_component")
  private String systemAlarmComponent;

  /**
   * 系统告警详情
   */
  @TableField("system_alarm_desc")
  private String systemAlarmDesc;

  /**
   * 系统告警等级：1低风险，2中风险，3高风险
   */
  @TableField("system_alarm_level")
  private Integer systemAlarmLevel;

  /**
   * 系统告警类型：1-通信日志，2-异常日志，3-CPU超过阈值 4-内存超过阈值 5-磁盘超过阈值
   */
  @TableField("system_alarm_type")
  private Integer systemAlarmType;

  /**
   * 系统告警是否被确认：0未被确认，1已被确认
   */
  @TableField("system_alarm_check")
  private Integer systemAlarmCheck;

  /**
   * 系统告警确认备注
   */
  @TableField("system_alarm_check_desc")
  private String systemAlarmCheckDesc;

  /**
   * 系统告警扩展字段a1
   */
  @TableField("system_alarm_a1")
  private Long systemAlarmA1;

  /**
   * 系统告警扩展字段a2
   */
  @TableField("system_alarm_a2")
  private Long systemAlarmA2;

  /**
   * 系统告警扩展字段a3
   */
  @TableField("system_alarm_a3")
  private Long systemAlarmA3;

  /**
   * 系统告警扩展字段s1
   */
  @TableField("system_alarm_s1")
  private String systemAlarmS1;

  /**
   * 系统告警扩展字段s2
   */
  @TableField("system_alarm_s2")
  private String systemAlarmS2;

  /**
   * 系统告警扩展字段s3
   */
  @TableField("system_alarm_s3")
  private String systemAlarmS3;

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


  public static final String SYSTEM_ALARM_ID = "system_alarm_id";

  public static final String SYSTEM_ALARM_TIME = "system_alarm_time";

  public static final String SYSTEM_ALARM_FROM_HOST = "system_alarm_from_host";

  public static final String SYSTEM_ALARM_INSTANCE_ID = "system_alarm_instance_id";

  public static final String SYSTEM_ALARM_COMPONENT = "system_alarm_component";

  public static final String SYSTEM_ALARM_DESC = "system_alarm_desc";

  public static final String SYSTEM_ALARM_LEVEL = "system_alarm_level";

  public static final String SYSTEM_ALARM_TYPE = "system_alarm_type";

  public static final String SYSTEM_ALARM_CHECK = "system_alarm_check";

  public static final String SYSTEM_ALARM_CHECK_DESC = "system_alarm_check_desc";

  public static final String SYSTEM_ALARM_A1 = "system_alarm_a1";

  public static final String SYSTEM_ALARM_A2 = "system_alarm_a2";

  public static final String SYSTEM_ALARM_A3 = "system_alarm_a3";

  public static final String SYSTEM_ALARM_S1 = "system_alarm_s1";

  public static final String SYSTEM_ALARM_S2 = "system_alarm_s2";

  public static final String SYSTEM_ALARM_S3 = "system_alarm_s3";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.systemAlarmTime;
  }

}
