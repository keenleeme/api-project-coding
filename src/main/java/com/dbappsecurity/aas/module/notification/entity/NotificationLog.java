package com.dbappsecurity.aas.module.notification.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 通知发送日志
 *
 * @author spike.wang
 * @createTime 2022/07/11 20:22:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_notification_log")
public class NotificationLog extends Model<NotificationLog> {

  private static final long serialVersionUID = 1L;

  /**
   * 通知日志主键ID
   */
  @TableId(value = "notification_log_id", type = IdType.ASSIGN_ID)
  private String notificationLogId;

  /**
   * 通知发送渠道（dingtalk钉钉，mail邮件，sms短信）
   */
  @TableField("notification_channel")
  private String notificationChannel;

  /**
   * 通知消息来源
   */
  @TableField("notification_source")
  private String notificationSource;

  /**
   * 通知优先级，数字越大，越优先
   */
  @JsonIgnore
  @TableField("notification_priority")
  private Integer notificationPriority;

  /**
   * 通知生成时间
   */
  @TableField("notification_create_time")
  private LocalDateTime notificationCreateTime;

  /**
   * 通知发送时间戳
   */
  @TableField("notification_send_time")
  private String notificationSendTime;

  /**
   * 通知发送耗时（毫秒）
   */
  @TableField("notification_send_cost")
  private Long notificationSendCost;

  /**
   * 通知接收人
   */
  @TableField("message_receiver")
  private String messageReceiver;

  /**
   * 通知发送状态（success发送成功，failed发送失败，sending发送中，queuing排队中，cancel已取消）
   */
  @TableField("notification_send_status")
  private NotificationStatusEnum notificationSendStatus;

  /**
   * 通知发送内容
   */
  @TableField("notification_content")
  private String notificationContent;

  /**
   * 通知请求详情
   */
  @JsonIgnore
  @TableField("notification_request_detail")
  private String notificationRequestDetail;

  /**
   * 通知发送结果
   */
  @TableField("notification_send_result")
  private String notificationSendResult;

  /**
   * 通知响应详情
   */
  @JsonIgnore
  @TableField("notification_response_detail")
  private String notificationResponseDetail;

  /**
   * 创建时间
   */
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String NOTIFICATION_LOG_ID = "notification_log_id";

  public static final String NOTIFICATION_CHANNEL = "notification_channel";

  public static final String NOTIFICATION_SOURCE = "notification_source";

  public static final String NOTIFICATION_PRIORITY = "notification_priority";

  public static final String NOTIFICATION_CREATE_TIME = "notification_create_time";

  public static final String NOTIFICATION_SEND_TIME = "notification_send_time";

  public static final String NOTIFICATION_SEND_COST = "notification_send_cost";

  public static final String MESSAGE_RECEIVER = "message_receiver";

  public static final String NOTIFICATION_SEND_STATUS = "notification_send_status";

  public static final String NOTIFICATION_CONTENT = "notification_content";

  public static final String NOTIFICATION_REQUEST_DETAIL = "notification_request_detail";

  public static final String NOTIFICATION_SEND_RESULT = "notification_send_result";

  public static final String NOTIFICATION_RESPONSE_DETAIL = "notification_response_detail";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.notificationSendStatus;
  }

}
