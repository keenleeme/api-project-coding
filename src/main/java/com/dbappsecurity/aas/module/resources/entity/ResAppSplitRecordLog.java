package com.dbappsecurity.aas.module.resources.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * 应用拆分记录
 *
 *
 * @author yunke.cao

 * @createTime 2025/07/04 14:07:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_res_app_split_record_log")
public class ResAppSplitRecordLog extends Model<ResAppSplitRecordLog> {

  private static final long serialVersionUID = 1L;

  /**
   * 应用拆分记录日志主键Id
   */
  @TableId(value = "res_app_split_record_log_id", type = IdType.ASSIGN_ID)
  private String resAppSplitRecordLogId;

  /**
   * 应用名称
   */
  @TableField("app_name")
  private String appName;

  /**
   * 应用IP端口集合
   */
  @TableField("app_ip_port")
  private String appIpPort;

  /**
   * 应用域名(即host)
   */
  @TableField("app_domain")
  private String appDomain;

  /**
   * 应用状态
   */
  @TableField("app_status")
  private ResStatusEnum appStatus;

  /**
   * 应用拆分规则条件
   */
  @TableField("app_split_rule_condition")
  private String appSplitRuleCondition;

  /**
   * 应用拆分详情
   */
  @TableField("app_split_desc")
  private String appSplitDesc;

  /**
   * 应用拆分时间
   */
  @TableField("app_split_time")
  private LocalDateTime appSplitTime;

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


  public static final String RES_APP_SPLIT_RECORD_LOG_ID = "res_app_split_record_log_id";

  public static final String APP_NAME = "app_name";

  public static final String APP_IP_PORT = "app_ip_port";

  public static final String APP_DOMAIN = "app_domain";

  public static final String APP_STATUS = "app_status";

  public static final String APP_SPLIT_RULE_CONDITION = "app_split_rule_condition";

  public static final String APP_SPLIT_TIME = "app_split_time";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.resAppSplitRecordLogId;
  }

}
