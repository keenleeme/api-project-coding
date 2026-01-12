package com.dbappsecurity.aas.module.resources.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 应用资源-应用状态枚举
 *
 * @author ning.liu
 * @ClassName ResAppStatusEnum.java
 * @createTime 2022/8/19 16:19:00
 */
@Getter
@AllArgsConstructor
public enum ResStatusEnum {
  /**
   * 空状态
   */
  NONE("", ""),
  /**
   * 不重要
   */
  UN_IMPORTANT("unimportant", "不重要"),
  /**
   * 确认
   */
  CONFIRMED("confirmed", "确认"),
  /**
   * 关键
   */
  PIVOTAL("pivotal", "关键"),
  /**
   * 未标识，应用第一次出现时自动填入此状态
   */
  UNIDENTIFIED("unidentified", "未标识");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

  public static ResStatusEnum getStatus(String value){
    switch (value){
      case "unimportant":return ResStatusEnum.UNIDENTIFIED;
      case "confirmed":return ResStatusEnum.CONFIRMED;
      case "pivotal":return ResStatusEnum.PIVOTAL;
      case "unidentified":return ResStatusEnum.UNIDENTIFIED;
      default:return null;
    }
  }
}
