package com.dbappsecurity.aas.module.hengnao.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 恒脑驾驶舱页面列表查询tab页标识枚举
 *
 * @author stream.shen
 * @ClassName HengnaoQueryTabCode.java
 * @createTime 2024/4/18 16:42:00
 */
@Getter
@AllArgsConstructor
public enum HengnaoQueryTabCodeEnum {

  CONFIRM("confirm", "已确认"),
  EXCLUDE("exclude", "已排除");

  @JsonValue
  @EnumValue
  private final String code;

  private final String desc;

}
