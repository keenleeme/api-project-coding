package com.dbappsecurity.aas.module.notification.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.EnumSet;
import java.util.Set;
import lombok.AllArgsConstructor;

/**
 * 通知状态枚举
 *
 * @author spike.wang
 * @ClassName NotificationStatusEnum.java
 * @createTime 2022/7/12 16:06:00
 */
@AllArgsConstructor
public enum NotificationStatusEnum {

  /**
   * 发送成功
   */
  SUCCESS("success"),

  /**
   * 发送失败
   */
  FAILED("failed"),

  /**
   * 发送中
   */
  SENDING("sending"),

  /**
   * 排队中
   */
  QUEUING("queuing"),

  /**
   * 已取消
   */
  CANCEL("cancel")
  ;


  /**
   * 发送状态的状态码
   */
  @EnumValue
  @JsonValue
  private final String statusCode;

  /**
   * 已经处理过的通知状态列表
   */
  public static final Set<NotificationStatusEnum> PROCESSED_STATUS = EnumSet.of(SUCCESS, FAILED, SENDING, CANCEL);

  /**
   * 排队中的通知状态
   */
  public static final Set<NotificationStatusEnum> QUEUING_STATUS = EnumSet.of(QUEUING);

}
