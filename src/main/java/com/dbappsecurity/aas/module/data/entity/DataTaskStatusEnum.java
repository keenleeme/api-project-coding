package com.dbappsecurity.aas.module.data.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据任务状态枚举
 *
 * @author spike.wang
 * @ClassName DataTaskStatusEnum.java
 * @createTime 2022/7/21 23:40:00
 */
@Getter
@AllArgsConstructor
public enum DataTaskStatusEnum {

  /**
   * 未执行
   */
  UNPROCESSED("unprocessed"),

  /**
   * 执行中
   */
  PROCESSING("processing"),

  /**
   * 执行成功
   */
  SUCCESS("success"),

  /**
   * 执行失败
   */
  FAILED("failed"),

  /**
   * 自动跳过
   */
  SKIP("skip");

  /**
   * 状态枚举在数据库中的值
   */
  @JsonValue
  @EnumValue
  private final String value;
}
