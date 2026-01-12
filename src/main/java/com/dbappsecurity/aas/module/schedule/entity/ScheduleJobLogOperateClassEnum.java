package com.dbappsecurity.aas.module.schedule.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 定时任务日志操作类型枚举
 *
 * @author stream.shen
 * @ClassName ScheduleJobLogOperateClassEnum.java
 * @createTime 2023/2/21 16:34:00
 */
@Getter
@AllArgsConstructor
public enum ScheduleJobLogOperateClassEnum {

  CREATE("create", "新增"),
  START("start", "启动"),
  STOP("stop", "停止"),
  RESTART("restart", "重启"),
  UPDATE("update", "更新"),
  DELETE("delete", "删除"),
  EXEC("exec", "执行");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

}
