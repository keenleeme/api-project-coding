package com.dbappsecurity.aas.module.agent.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Agent升级命令枚举
 *
 * @author spike.wang
 * @ClassName AgentUpgradeCmdEnum.java
 * @createTime 2023/10/19 10:36:00
 */
@Getter
@AllArgsConstructor
public enum AgentUpgradeCmdEnum {


  /**
   * 升级
   */
  UPGRADE("upgrade", 0),

  /**
   * 回退
   */
  ROLLBACK("rollback", 6);

  /**
   * 升级命令枚举名称
   */
  @JsonValue
  @EnumValue
  private final String cmdString;

  /**
   * 升级命令码
   */
  private final Integer cmdCode;



}
