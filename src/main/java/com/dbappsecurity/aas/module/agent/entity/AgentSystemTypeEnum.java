package com.dbappsecurity.aas.module.agent.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Agent操作系统类型枚举
 *
 * @author spike.wang
 * @ClassName AgentSystemTypeEnum.java
 * @createTime 2023/10/20 16:13:00
 */
@Getter
@AllArgsConstructor
public enum AgentSystemTypeEnum implements Serializable {

  WINDOWS("windows", 0),

  LINUX("linux", 1);

  /**
   * 操作系统类型
   */
  @JsonValue
  @EnumValue
  private final String systemName;

  /**
   * 操作系统编码
   */
  private final Integer systemCode;

  /**
   * 根据操作系统编码获取操作系统枚举
   *
   * @param systemCode 操作系统编码
   *
   * @return java.util.Optional<com.dbappsecurity.aas.module.agent.entity.AgentSystemTypeEnum> 对应的操作系统枚举
   *
   * @author spike.wang
   * @date 2023/11/1 10:07
   */
  public static Optional<AgentSystemTypeEnum> getByCode(Integer systemCode) {
    return Arrays.stream(AgentSystemTypeEnum.values())
        .filter(systemType -> systemType.getSystemCode().equals(systemCode))
        .findFirst();
  }

}
