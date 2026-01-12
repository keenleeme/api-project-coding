package com.dbappsecurity.aas.module.notification.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.dbappsecurity.aas.module.notification.entity.enums.NotificationChannelEnum;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2022/12/19 11:19:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class NotificationGroupQuery {

  /**
   * 通知配置分组主键ID(英文逗号间隔)
   */
  @CommaList
  private String notificationGroupId;

  /**
   * 通知配置分组名称(左右模糊)
   */
  @LikeEscape
  private String notificationGroupName;

  /**
   * 通知配置分组接收人信息(左右模糊)
   */
  @LikeEscape
  private String notificationGroupReceiver;

  /**
   * 通知配置发送渠道：dingtalk钉钉，mail邮件，sms短信（发送渠道不允许修改）
   */
  @NotNull(message = "通知配置发送渠道必填")
  private NotificationChannelEnum notificationGroupChannel;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
