package com.dbappsecurity.aas.module.agent.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Agent状态命令
 *
 * @author spike.wang
 * @ClassName AgentStateCmdEnum.java
 * @createTime 2023/10/19 10:34:00
 */
@Getter
@AllArgsConstructor
public enum AgentStateCmdEnum {

  /**
   * 启动
   */
  RUN("run", 1,"启动"),

  /**
   * 挂起
   */
  SUSPEND("suspend", 2,"挂起"),

  /**
   * 停止
   */
  STOP("stop", 3,"停止");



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

  /**
   * 枚举中文名称
   */
  private final String cmdName;

}
