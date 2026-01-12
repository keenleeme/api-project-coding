package com.dbappsecurity.aas.module.notification.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.notification.entity.enums.NotificationChannelEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 通知分组配置 实体类
 *
 * @author stream.shen
 * @createTime 2022/12/19 11:19:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_notification_group")
public class NotificationGroup extends Model<NotificationGroup> {

  private static final long serialVersionUID = 1L;

  /**
   * 通知配置分组主键ID
   */
  @NotBlank(message = "通知分组配置主键ID(notificationGroupId)必填", groups = {UpdateGroup.class})
  @TableId(value = "notification_group_id", type = IdType.ASSIGN_ID)
  private String notificationGroupId;

  /**
   * 通知配置分组名称
   */
  @NotBlank(message = "通知分组配置名称不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "notification_group_name", updateStrategy = FieldStrategy.NOT_EMPTY, insertStrategy = FieldStrategy.NOT_EMPTY)
  private String notificationGroupName;

  /**
   * 通知配置分组备注说明
   */
  @TableField("notification_group_comment")
  private String notificationGroupComment;

  /**
   * 通知配置发送渠道：dingtalk钉钉，mail邮件，sms短信（发送渠道不允许修改）
   */
  @Null(message = "通知配置发送渠道不可修改",groups = {UpdateGroup.class})
  @NotNull(message = "通知配置发送渠道必填", groups = {CreateGroup.class})
  @TableField(value = "notification_group_channel", updateStrategy = FieldStrategy.NEVER)
  private NotificationChannelEnum notificationGroupChannel;

  /**
   * 通知配置
   *
   *     "dingtalkActionConfig":
   *         {
   *             "dingtalkTo": "15157143857,173546473874",
   *             "dingtalkTemplate": "发现时间: ${timestampFmt}\n严重等级: ${alarmLevel}\n触发策略: ${alarmName}\n来源IP: ${sip}"
   *         }
   *
   *     "mailActionConfig":
   *         {
   *             "mailTo": "1452909091@qq.com,11111@163.com",
   *             "mailBodyTemplate": "发现时间: ${timestampFmt}\n严重等级: ${alarmLevel}\n触发策略: ${alarmName}\n来源IP: ${sip}",
   *             "mailSubjectTemplate": "敏感内容审计通知"
   *         }
   *
   *     "smsActionConfig":
   *         {
   *             "smsTo": "15157143857,34324342",
   *             "smsTemplate": "发现时间: ${timestampFmt}\n严重等级: ${alarmLevel}\n触发策略: ${alarmName}\n来源IP: ${sip}"
   *         }
   */
  @NotBlank(message = "通知配置必填", groups = {CreateGroup.class,UpdateGroup.class})
  @TableField("notification_group_config")
  private String notificationGroupConfig;

  /**
   * 创建时间
   */
  @OrderByField
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @OrderByField
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String NOTIFICATION_GROUP_ID = "notification_group_id";

  public static final String NOTIFICATION_GROUP_NAME = "notification_group_name";

  public static final String NOTIFICATION_GROUP_COMMENT = "notification_group_comment";

  public static final String NOTIFICATION_GROUP_CHANNEL = "notification_group_channel";

  public static final String NOTIFICATION_GROUP_CONFIG = "notification_group_config";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.notificationGroupId;
  }

}
