package com.dbappsecurity.aas.module.notification.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通知发送渠道枚举
 *
 * @author stream.shen
 * @ClassName NotificationChannelEnum.java
 * @createTime 2022/12/19 13:32:00
 */
@Getter
@AllArgsConstructor
public enum NotificationChannelEnum {

  /**
   * 短信
   */
  SMS("sms","短信"),
  /**
   * 邮件
   */
  MAIL("mail","邮件"),
  /**
   * 钉钉
   */
  DINGTALK("dingtalk","钉钉");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

}
