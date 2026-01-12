package com.dbappsecurity.aas.module.resources.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API分类枚举类
 *
 * @author zhen.li
 * @ClassName ApiClassEnum.java
 * @createTime 2023/1/6 14:31:00
 */
@Getter
@AllArgsConstructor
public enum ApiClassEnum {

  API("api", "API"),
  URL("url", "URL");

  @JsonValue
  @EnumValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

  public static ApiClassEnum convert(Integer isApiAudit) {
    if (isApiAudit.equals(1)) {
      return ApiClassEnum.API;
    }
    return ApiClassEnum.URL;
  }

}
