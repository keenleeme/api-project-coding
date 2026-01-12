package com.dbappsecurity.aas.module.resources.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 大模型类型枚举
 *
 * @author system
 * @ClassName LlmTypeEnum.java
 * @createTime 2024/12/21
 */
@Getter
@AllArgsConstructor
public enum LlmTypeEnum {

  NONE("", ""),
  /**
   * Ollama
   */
  OLLAMA("Ollama", "Ollama大模型"),
  /**
   * OpenAI
   */
  OPENAI("OpenAI", "OpenAI大模型"),
  /**
   * Dify
   */
  DIFY("Dify", "Dify大模型");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

  /**
   * 根据值获取枚举
   */
  public static LlmTypeEnum getByValue(String value) {
    if (value == null) {
      return null;
    }
    for (LlmTypeEnum typeEnum : LlmTypeEnum.values()) {
      if (typeEnum.getValue().equals(value)) {
        return typeEnum;
      }
    }
    return null;
  }
}