package com.dbappsecurity.aas.module.schedule.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 定时任务表
 *
 * @author stream.shen

 * @createTime 2023/02/21 16:32:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_schedule_job")
public class ScheduleJob extends Model<ScheduleJob> {

  private static final long serialVersionUID = 1L;

  /**
   * 定时任务主键ID
   */
  @TableId(value = "schedule_job_id", type = IdType.ASSIGN_ID)
  private String scheduleJobId;

  /**
   * 定时任务名称
   */
  @TableField("schedule_job_name")
  private String scheduleJobName;

  /**
   * 定时任务bean对象名称
   */
  @TableField("schedule_job_bean_name")
  private String scheduleJobBeanName;

  /**
   * cron 表达式
   */
  @TableField("schedule_job_cron")
  private String scheduleJobCron;

  /**
   * 定时任务参数对象
   */
  @TableField("schedule_job_parameter")
  private String scheduleJobParameter;

  /**
   * 定时任务执行游标(用于记录数据库时间点)
   */
  @TableField("schedule_job_exe_cursor")
  private String scheduleJobExeCursor;

  /**
   * 定时任务状态：1启用，0禁用
   */
  @TableField("schedule_job_status")
  private EnableStatusEnum scheduleJobStatus;

  /**
   * 定时任务备注说明
   */
  @TableField("schedule_job_remark")
  private String scheduleJobRemark;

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


  public static final String SCHEDULE_JOB_ID = "schedule_job_id";

  public static final String SCHEDULE_JOB_NAME = "schedule_job_name";

  public static final String SCHEDULE_JOB_BEAN_NAME = "schedule_job_bean_name";

  public static final String SCHEDULE_JOB_CRON = "schedule_job_cron";

  public static final String SCHEDULE_JOB_PARAMETER = "schedule_job_parameter";

  public static final String SCHEDULE_JOB_EXE_CURSOR = "schedule_job_exe_cursor";

  public static final String SCHEDULE_JOB_STATUS = "schedule_job_status";

  public static final String SCHEDULE_JOB_REMARK = "schedule_job_remark";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.scheduleJobBeanName;
  }

}
