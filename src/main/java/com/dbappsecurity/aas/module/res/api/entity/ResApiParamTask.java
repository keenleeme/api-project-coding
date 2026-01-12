package com.dbappsecurity.aas.module.res.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.enums.TaskStatusEnum;
import com.dbappsecurity.aas.module.resources.entity.json.ApiParamConfigTypeHandler;
import com.dbappsecurity.aas.module.resources.entity.json.ApiPathSegmentsTypeHandler;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * API资源参数化任务表
 *
 * @author stream.shen
 * @createTime 2025/9/22 9:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_res_api_param_task", autoResultMap = true)
public class ResApiParamTask extends Model<ResApiParamTask> {

  private static final long serialVersionUID = 1L;

  /**
   * API参数化任务主键ID
   */
  @TableId(value = "api_param_task_id", type = IdType.ASSIGN_ID)
  private Long apiParamTaskId;

  /**
   * API资源ID
   */
  @TableField("api_id")
  private Long apiId;

  /**
   * 应用ID
   */
  @TableField("app_id")
  private Long appId;

  /**
   * API路径
   */
  @TableField("api_path")
  private String apiPath;

  /**
   * API请求方法
   */
  @TableField("api_method")
  private String apiMethod;

  /**
   * API路径分段
   */
  @TableField(value = "api_path_segments", typeHandler = ApiPathSegmentsTypeHandler.class)
  private Map<String, String> apiPathSegments;

  /**
   * 旧API参数配置
   */
  @TableField(value = "old_api_param_config", typeHandler = ApiParamConfigTypeHandler.class)
  private List<ApiParamConfig> oldApiParamConfig;

  /**
   * 新API参数配置
   */
  @TableField(value = "new_api_param_config", typeHandler = ApiParamConfigTypeHandler.class)
  private List<ApiParamConfig> newApiParamConfig;

  /**
   * 参数化结果详情
   */
  @TableField("api_param_result_detail")
  private String apiParamResultDetail;

  /**
   * 参数化任务状态:待执行-toBeExecuted 执行中-executing  执行完成-executionCompleted 执行失败-executionFailed
   */
  @TableField("api_param_status")
  private TaskStatusEnum apiParamStatus;

  /**
   * 提交时间
   */
  @TableField("api_param_submit_time")
  private LocalDateTime apiParamSubmitTime;

  /**
   * 运行时长(毫秒)
   */
  @TableField("api_param_run_duration")
  private Long apiParamRunDuration;

  /**
   * 运行开始时间
   */
  @TableField("api_param_run_start_time")
  private LocalDateTime apiParamRunStartTime;

  /**
   * 运行结束时间
   */
  @TableField("api_param_run_end_time")
  private LocalDateTime apiParamRunEndTime;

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

  public ResApiParamTask() {
  }

  public ResApiParamTask(ResApi resApi, List<ApiParamConfig> oldApiParamConfig,
      List<ApiParamConfig> newApiParamConfig) {
    this.setApiParamStatus(TaskStatusEnum.TO_BE_EXECUTED)
        .setApiParamSubmitTime(LocalDateTime.now())
        .setApiId(Long.parseLong(resApi.getApiId()))
        .setApiPath(resApi.getApiPath())
        .setApiPathSegments(resApi.getApiPathSegments())
        .setApiMethod(resApi.getApiMethod())
        .setAppId(Long.parseLong(resApi.getAppId()))
        .setOldApiParamConfig(oldApiParamConfig)
        .setNewApiParamConfig(newApiParamConfig);
  }

  /**
   * API参数化任务状态常量
   */
  public static final String API_PARAM_TASK_ID = "api_param_task_id";
  public static final String API_ID = "api_id";
  public static final String APP_ID = "app_id";
  public static final String API_PATH = "api_path";
  public static final String API_METHOD = "api_method";
  public static final String API_PATH_SEGMENTS = "api_path_segments";
  public static final String OLD_API_PARAM_CONFIG = "old_api_param_config";
  public static final String NEW_API_PARAM_CONFIG = "new_api_param_config";
  public static final String API_PARAM_RESULT_DETAIL = "api_param_result_detail";
  public static final String API_PARAM_STATUS = "api_param_status";
  public static final String API_PARAM_SUBMIT_TIME = "api_param_submit_time";
  public static final String API_PARAM_RUN_DURATION = "api_param_run_duration";
  public static final String API_PARAM_RUN_START_TIME = "api_param_run_start_time";
  public static final String API_PARAM_RUN_END_TIME = "api_param_run_end_time";
  public static final String CREATE_TIME = "create_time";
  public static final String UPDATE_TIME = "update_time";
  public static final String DELETED = "deleted";
}