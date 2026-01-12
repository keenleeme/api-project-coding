package com.dbappsecurity.aas.module.data.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 在线数据状态枚举
 *
 * @author spike.wang
 * @ClassName OnlineDataStatusEnum.java
 * @createTime 2022/7/21 22:18:00
 */
@Getter
@AllArgsConstructor
public enum OnlineDataStatusEnum {

  /**
   * 数据在线
   */
  ONLINE("online"),

  /**
   * 在线数据已清理
   */
  CLEARED("cleared"),

  /**
   * 数据已恢复
   */
  RESTORED("restored"),

  /**
   * 数据恢复中
   */
  RESTORING("restoring");

  /**
   * 状态枚举在数据库中的值
   */
  @EnumValue
  @JsonValue
  private final String value;

}
