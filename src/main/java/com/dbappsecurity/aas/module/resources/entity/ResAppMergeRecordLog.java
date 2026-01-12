package com.dbappsecurity.aas.module.resources.entity;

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
 *
 * 应用合并记录
 *
 *
 * @author stream.shen
 * @createTime 2025/07/14 17:36:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_res_app_merge_record_log")
public class ResAppMergeRecordLog extends Model<ResAppMergeRecordLog> {

  private static final long serialVersionUID = 1L;

  /**
   * 应用合并记录日志主键Id
   */
  @TableId(value = "res_app_merge_record_log_id", type = IdType.ASSIGN_ID)
  private String resAppMergeRecordLogId;

  /**
   * 合并来源应用主键ID
   */
  @TableField("src_app_id")
  private Long srcAppId;

  /**
   * 合并后应用主键ID
   */
  @TableField("target_app_id")
  private Long targetAppId;

  /**
   * 应用合并事件标识
   */
  @TableField("app_merge_event_id")
  private Long appMergeEventId;

  /**
   * 应用合并时间
   */
  @TableField("app_merge_time")
  private LocalDateTime appMergeTime;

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


  public static final String RES_APP_MERGE_RECORD_LOG_ID = "res_app_merge_record_log_id";

  public static final String SRC_APP_ID = "src_app_id";

  public static final String TARGET_APP_ID = "target_app_id";

  public static final String APP_MERGE_EVENT_ID = "app_merge_event_id";

  public static final String APP_MERGE_TIME = "app_merge_time";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.resAppMergeRecordLogId;
  }

}
