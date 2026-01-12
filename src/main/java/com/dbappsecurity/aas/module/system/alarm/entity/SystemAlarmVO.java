package com.dbappsecurity.aas.module.system.alarm.entity;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 *
 * 系统告警 返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2022/06/01 17:26:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SystemAlarmVO extends SystemAlarm {


  
  private LocalDateTime systemAlarmTime;

}
