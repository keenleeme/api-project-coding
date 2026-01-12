package com.dbappsecurity.aas.module.schedule.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 定时任务日志记录表
 *
 * @author stream.shen

 * @createTime 2023/02/21 16:32:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_schedule_job_log")
public class ScheduleJobLog extends Model<ScheduleJobLog> {

  private static final long serialVersionUID = 1L;

  /**
   * 定时任务日志记录主键ID
   */
  @TableId(value = "schedule_job_log_id", type = IdType.ASSIGN_ID)
  private String scheduleJobLogId;

  /**
   * 定时任务主键ID
   */
  @TableField("schedule_job_id")
  private String scheduleJobId;

  /**
   * 定时任务spring bean名称
   */
  @TableField("schedule_job_bean_name")
  private String scheduleJobBeanName;

  /**
   * 定时任务日志操作类型：新增create、启动start、停止stop、重启restart、更新update、删除delete、执行exec
   */
  @TableField("schedule_job_log_operate_class")
  private ScheduleJobLogOperateClassEnum scheduleJobLogOperateClass;

  /**
   * 定时任务执行结果 0-失败 1-成功
   */
  @TableField("schedule_job_exec_result")
  private Integer scheduleJobExecResult;

  /**
   * 定时任务执行详情
   */
  @TableField("schedule_job_exec_detail")
  private String scheduleJobExecDetail;

  /**
   * 定时任务执行开始时间
   */
  @TableField("schedule_job_exec_start_time")
  private LocalDateTime scheduleJobExecStartTime;

  /**
   * 定时任务执行结束时间
   */
  @TableField("schedule_job_exec_end_time")
  private LocalDateTime scheduleJobExecEndTime;

  /**
   * 定时任务执行消耗时间(毫秒)
   */
  @TableField("schedule_job_exec_millis")
  private Long scheduleJobExecMillis;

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

  /**
   * 是否写入系统告警日志:true 写入 false 不写入
   */
  @JsonIgnore
  @TableField(exist=false)
  private boolean writeSystemAlarm = true;

  public static final String SCHEDULE_JOB_LOG_ID = "schedule_job_log_id";

  public static final String SCHEDULE_JOB_ID = "schedule_job_id";

  public static final String SCHEDULE_JOB_BEAN_NAME = "schedule_job_bean_name";

  public static final String SCHEDULE_JOB_LOG_OPERATE_CLASS = "schedule_job_log_operate_class";

  public static final String SCHEDULE_JOB_EXEC_RESULT = "schedule_job_exec_result";

  public static final String SCHEDULE_JOB_EXEC_DETAIL = "schedule_job_exec_detail";

  public static final String SCHEDULE_JOB_EXEC_START_TIME = "schedule_job_exec_start_time";

  public static final String SCHEDULE_JOB_EXEC_END_TIME = "schedule_job_exec_end_time";

  public static final String SCHEDULE_JOB_EXEC_MILLIS = "schedule_job_exec_millis";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.scheduleJobLogId;
  }

}
