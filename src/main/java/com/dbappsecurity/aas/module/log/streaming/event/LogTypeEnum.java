package com.dbappsecurity.aas.module.log.streaming.event;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 日志类型枚举
 *
 * @author spike.wang
 * @ClassName LogTypeEnum.java
 * @createTime 2022/5/27 14:58:00
 */
@AllArgsConstructor
public enum LogTypeEnum {

  AUDIT("审计日志", "audit"),

  ALARM("告警日志", "alarm"),

  FILE("文件日志", "file"),

  ENRICHED_AUDIT("富化的审计日志", "enriched_audit"),

  ENRICHED_ALARM("富化的告警日志", "enriched_alarm");

  /**
   * 日志类型中文名
   */
  private final String typeCnName;

  /**
   * 日志类型枚举编码
   */
  @JsonValue
  @Getter
  private final String typeCode;

  @Override
  public String toString() {
    return this.typeCnName;
  }
}
