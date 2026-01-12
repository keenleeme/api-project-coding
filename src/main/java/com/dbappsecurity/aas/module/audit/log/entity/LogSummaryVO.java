package com.dbappsecurity.aas.module.audit.log.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 日志总量视图类
 *
 * @author stream.shen
 * @ClassName LogSummaryVO.java
 * @createTime 2023/9/20 9:42:00
 */
@Data
@Accessors(chain = true)
public class LogSummaryVO implements Serializable {

  /**
   * 审计日志数量
   */
  private Long auditLogNum;

  /**
   * 审计日志本日新增数量
   */
  private Long auditLogTodayNum;

  /**
   * 告警日志数量
   */
  private Long alarmLogNum;

  /**
   * 告警日志本日新增数量
   */
  private Long alarmLogTodayNum;

}
