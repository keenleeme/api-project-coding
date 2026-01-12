package com.dbappsecurity.aas.module.system.alarm.entity;

import com.alibaba.fastjson.annotation.JSONField;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 系统告警日志入库传输对象
 *
 * @author stream.shen
 * @ClassName SystemAlarmDto.java
 * @createTime 2022/6/2 10:28:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SystemAlarmDto {

  /**
   * 系统告警主键ID
   */
  @JSONField(name = "system_alarm_id")
  private String systemAlarmId;

  /**
   * 系统告警发生时间（Unix时间戳毫秒）
   */
  
  @JSONField(name = "system_alarm_time")
  private LocalDateTime systemAlarmTime;


  /**
   * 系统告警来源主机
   */
  @JSONField(name = "system_alarm_from_host")
  private String systemAlarmFromHost;

  /**
   * 系统告警的节点实例ID
   */
  @JSONField(name = "system_alarm_instance_id")
  private String systemAlarmInstanceId;

  /**
   * 产生系统告警的组件名称
   */
  @JSONField(name = "system_alarm_component")
  private String systemAlarmComponent;

  /**
   * 系统告警详情
   */
  @JSONField(name = "system_alarm_desc")
  private String systemAlarmDesc;

  /**
   * 系统告警等级：1低风险，2中风险，3高风险
   */
  @JSONField(name = "system_alarm_level")
  private Integer systemAlarmLevel;

  /**
   * 系统告警类型：1通信日志，2异常日志
   */
  @JSONField(name = "system_alarm_type")
  private Integer systemAlarmType;

  /**
   * 系统告警是否被确认：0未被确认，1已被确认
   */
  @JSONField(name = "system_alarm_check")
  private Integer systemAlarmCheck;

  /**
   * 系统告警确认备注
   */
  @JSONField(name = "system_alarm_check_desc")
  private String systemAlarmCheckDesc;

  /**
   * 系统告警扩展字段a1
   */
  @JSONField(name = "system_alarm_a1")
  private Long systemAlarmA1;

  /**
   * 系统告警扩展字段a2
   */
  @JSONField(name = "system_alarm_a2")
  private Long systemAlarmA2;

  /**
   * 系统告警扩展字段a3
   */
  @JSONField(name = "system_alarm_a3")
  private Long systemAlarmA3;

  /**
   * 系统告警扩展字段s1
   */
  @JSONField(name = "system_alarm_s1")
  private String systemAlarmS1;

  /**
   * 系统告警扩展字段s2
   */
  @JSONField(name = "system_alarm_s2")
  private String systemAlarmS2;

  /**
   * 系统告警扩展字段s3
   */
  @JSONField(name = "system_alarm_s3")
  private String systemAlarmS3;


  /**
   * 转换成系统告警实体类
   *
   * @return com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarm
   *
   * @author stream.shen
   * @date 2022/6/2 10:51
   */
  public SystemAlarm toSystemAlarm() {
    return new SystemAlarm()
        .setSystemAlarmTime(this.systemAlarmTime)
        .setSystemAlarmFromHost(this.systemAlarmFromHost)
        .setSystemAlarmInstanceId(this.systemAlarmInstanceId)
        .setSystemAlarmComponent(this.systemAlarmComponent)
        .setSystemAlarmDesc(this.systemAlarmDesc)
        .setSystemAlarmLevel(this.systemAlarmLevel)
        .setSystemAlarmType(this.systemAlarmType)
        .setSystemAlarmCheck(this.systemAlarmCheck)
        .setSystemAlarmCheckDesc(this.systemAlarmCheckDesc)
        .setSystemAlarmA1(this.systemAlarmA1)
        .setSystemAlarmA2(this.systemAlarmA2)
        .setSystemAlarmA3(this.systemAlarmA3)
        .setSystemAlarmS1(this.systemAlarmS1)
        .setSystemAlarmS2(this.systemAlarmS2)
        .setSystemAlarmS3(this.systemAlarmS3)
        .setDeleted(0);
  }
}
