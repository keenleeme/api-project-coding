package com.dbappsecurity.aas.module.hengnao.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 恒脑处理状态枚举
 *
 * @author stream.shen
 * @ClassName HengnaoHandleStatusEnum.java
 * @createTime 2024/4/8 20:29:00
 */
@Getter
@AllArgsConstructor
public enum HengnaoHandleStatusEnum {

  UNHANDLED("unhandled", "未处理"),
  IGNORED("ignored", "已忽略"),
  HANDLED("handled", "已处理");

  @JsonValue
  @EnumValue
  private final String code;

  private final String desc;

}
