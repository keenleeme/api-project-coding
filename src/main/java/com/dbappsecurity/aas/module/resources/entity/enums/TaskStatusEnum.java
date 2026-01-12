package com.dbappsecurity.aas.module.resources.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API资源参数化任务状态枚举
 *
 * @author stream.shen
 * @ClassName ResApiParamTaskStatusEnum.java
 * @createTime 2025/9/22 9:56:00
 */
@Getter
@AllArgsConstructor
public enum TaskStatusEnum {

  TO_BE_EXECUTED("toBeExecuted", "待执行"),
  EXECUTING("executing", "执行中"),
  EXECUTION_COMPLETED("executionCompleted", "执行完成"),
  EXECUTION_FAILED("executionFailed", "执行失败");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

}
