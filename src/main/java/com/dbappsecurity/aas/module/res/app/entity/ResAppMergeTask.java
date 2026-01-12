package com.dbappsecurity.aas.module.res.app.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.module.res.app.service.AppMergeConfigTypeHandler;
import com.dbappsecurity.aas.module.resources.entity.enums.TaskStatusEnum;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * APP资源合并化任务表
 *
 * @author stream.shen
 * @createTime 2025/9/22 9:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_res_app_merge_task", autoResultMap = true)
public class ResAppMergeTask extends Model<ResAppMergeTask> {

  private static final long serialVersionUID = 1L;

  /**
   * APP合并任务主键ID
   */
  @TableId(value = "app_merge_task_id", type = IdType.ASSIGN_ID)
  private Long appMergeTaskId;

  /**
   * APP合并任务配置
   */
  @TableField(value = "app_merge_task_config",typeHandler = AppMergeConfigTypeHandler.class)
  private AppMergeTaskConfig appMergeTaskConfig;

  /**
   * 合并结果详情
   */
  @TableField("app_merge_result_detail")
  private String appMergeResultDetail;

  /**
   * 合并任务状态:待执行-toBeExecuted 执行中-executing  执行完成-executionCompleted 执行失败-executionFailed
   */
  @TableField("app_merge_status")
  private TaskStatusEnum appMergeStatus;

  /**
   * 提交时间
   */
  @TableField("app_merge_submit_time")
  private LocalDateTime appMergeSubmitTime;

  /**
   * 运行时长(毫秒)
   */
  @TableField("app_merge_run_duration")
  private Long appMergeRunDuration;

  /**
   * 运行开始时间
   */
  @TableField("app_merge_run_start_time")
  private LocalDateTime appMergeRunStartTime;

  /**
   * 运行结束时间
   */
  @TableField("app_merge_run_end_time")
  private LocalDateTime appMergeRunEndTime;

  /**
   * 创建时间
   */
  @TableField("create_time")
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @TableField("update_time")
  private LocalDateTime updateTime;

  /**
   * 是否被删除，0未被删除，1已被删除
   */
  @TableField("deleted")
  private Integer deleted;

  public ResAppMergeTask() {
  }

  /**
   * API参数化任务状态常量
   */
  public static final String APP_MERGE_TASK_ID = "app_merge_task_id";
  public static final String APP_MERGE_TASK_CONFIG = "app_merge_task_config";
  public static final String APP_MERGE_RESULT_DETAIL = "app_merge_result_detail";
  public static final String APP_MERGE_STATUS = "app_merge_status";
  public static final String APP_MERGE_SUBMIT_TIME = "app_merge_submit_time";
  public static final String APP_MERGE_RUN_DURATION = "app_merge_run_duration";
  public static final String APP_MERGE_RUN_START_TIME = "app_merge_run_start_time";
  public static final String APP_MERGE_RUN_END_TIME = "app_merge_run_end_time";
  public static final String CREATE_TIME = "create_time";
  public static final String UPDATE_TIME = "update_time";
  public static final String DELETED = "deleted";
}