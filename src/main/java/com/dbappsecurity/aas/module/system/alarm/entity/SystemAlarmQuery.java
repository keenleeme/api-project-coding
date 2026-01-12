package com.dbappsecurity.aas.module.system.alarm.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.time.LocalDateTime;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 *
 * 系统告警分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2022/06/01 17:26:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SystemAlarmQuery {

  /**
   * 系统告警ID：精确查询，多个条件用逗号隔开
   */
  @CommaList
  private String systemAlarmId;

  /**
   * 系统告警时间范围开始时间戳（Unix毫秒）
   */
  
  private LocalDateTime systemAlarmTimeStart;

  /**
   * 系统告警时间范围结束时间戳（Unix毫秒）
   */
  
  private LocalDateTime systemAlarmTimeEnd;

  /**
   * 系统告警等级：精确查询，多个等级用逗号隔开
   */
  private String systemAlarmLevel;

  /**
   * 系统告警类型：精确查询，多个类型用逗号隔开
   */
  private String systemAlarmType;

  /**
   * 系统告警是否被确认：精确查询，多个条件用逗号隔开
   */
  private String systemAlarmCheck;

  /**
   * 系统告警组件名称：前后模糊查询
   */
  @LikeEscape
  private String systemAlarmComponent;

  /**
   * 系统告警详情：前后模糊查询
   */
  @LikeEscape
  private String systemAlarmDesc;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
