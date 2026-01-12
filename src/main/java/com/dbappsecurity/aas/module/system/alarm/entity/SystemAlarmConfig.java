package com.dbappsecurity.aas.module.system.alarm.entity;

import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 系统告警配置类
 *
 * @author stream.shen
 * @ClassName SystemConfig.java
 * @createTime 2022/6/9 15:15:00
 */
@Data
@Accessors(chain = true)
public class SystemAlarmConfig implements Serializable {

  /**
   * 系统告警配置组
   */
  private static final String SYSTEM_ALARM_CONFIG_GROUP = "systemAlarm";

  /**
   * 系统告警保存天数
   */
  @SystemConfigField(group = SYSTEM_ALARM_CONFIG_GROUP, key = "saveDays")
  private String systemAlarmSaveDays;

  /**
   * 系统告警配置
   */
  @SystemConfigField(group = SYSTEM_ALARM_CONFIG_GROUP, key = "systemAlarmConfig")
  private String systemAlarmConfig;

  /**
   * 系统告警统计游标
   */
  @SystemConfigField(group = SYSTEM_ALARM_CONFIG_GROUP, key = "systemAlarmCursor")
  private Integer systemAlarmCursor;

  @Data
  public static class SystemAlarmConfigJson {

    /**
     * CPU告警配置
     */
    private AlarmConfig cpu;

    /**
     * 内存告警配置
     */
    private AlarmConfig memory;

    /**
     * 磁盘告警配置
     */
    private AlarmConfig disk;

    /**
     * 告警统计周期时间数值
     */
    @NotNull(message = "通知周期不能为空")
    private Integer notifyPeriodValue;

    /**
     * 告警统计周期时间单位
     */
    private String notifyPeriodUnit;

  }

  @Data
  public static class AlarmConfig{

    /**
     * 是否启用 true-启用 false-禁用
     */
    private Boolean enable;

    /**
     * 告警触发阈值
     */
    private Integer threshold;

    /**
     * 告警的等级
     */
    private AlarmLog.AlarmLevelEnum alarmLevel;
  }


}
