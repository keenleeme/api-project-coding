package com.dbappsecurity.aas.module.data.entity;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.utils.JacksonUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据维护任务
 *
 * @author spike.wang
 * @createTime 2022/07/21 22:04:00
 */
@Slf4j
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_data_task")
public class DataTask extends Model<DataTask> {

  private static final long serialVersionUID = 1L;

  /**
   * 数据维护任务ID
   */
  @OrderByField
  @TableId(value = "data_task_id", type = IdType.ASSIGN_ID)
  private String dataTaskId;

  /**
   * 数据维护任务类型：backup数据备份、localRestore从本地还原、upload上传、remoteRestore从远程还原、onlineCleanup清理在线数据、backupCleanup清理备份数据
   */
  @OrderByField
  @TableField("data_task_type")
  private DataTaskTypeEnum dataTaskType;

  /**
   * 数据维护的分区ID
   */
  @OrderByField
  @TableField("data_partition_id")
  private String dataPartitionId;

  /**
   * 数据维护的分区日期
   */
  @OrderByField
  @TableField("data_partition_date")
  private LocalDate dataPartitionDate;

  /**
   * 数据维护任务优先级，数字越大越优先
   */
  @OrderByField
  @TableField("data_task_priority")
  private Integer dataTaskPriority;

  /**
   * 数据维护任务重试次数
   */
  @OrderByField
  @TableField("data_task_retry_times")
  private Integer dataTaskRetryTimes;

  /**
   * 数据维护任务状态：unprocessed未执行，processing执行中，success执行成功，failed执行失败，skip自动跳过
   */
  @OrderByField
  @TableField("data_task_status")
  private DataTaskStatusEnum dataTaskStatus;

  /**
   * 数据维护任务状态描述
   */
  @TableField("data_task_status_desc")
  private String dataTaskStatusDesc;

  /**
   * 数据维护任务来源：user用户触发，auto自动触发
   */
  @TableField("data_task_source")
  private String dataTaskSource;

  /**
   * 数据维护任务的父级任务ID
   */
  @TableField("data_task_parent_id")
  private String dataTaskParentId;

  /**
   * 数据维护任务内部参数
   */
  @TableField("data_task_param")
  private String dataTaskParam;

  /**
   * 数据维护任务执行开始时间
   */
  @OrderByField
  @TableField("data_task_start_time")
  private LocalDateTime dataTaskStartTime;

  /**
   * 数据维护任务执行结束时间
   */
  @OrderByField
  @TableField("data_task_end_time")
  private LocalDateTime dataTaskEndTime;

  /**
   * 数据维护任务执行的日志信息
   */
  @TableField("data_task_log")
  private String dataTaskLog;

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
   * 日志临时缓存
   */
  @JsonIgnore
  @TableField(exist = false)
  private StringBuilder logWriter;

  /**
   * 此条任务操作的数据分区
   */
  @JsonIgnore
  @TableField(exist = false)
  private DataPartition dataPartition;

  public static final String DATA_TASK_ID = "data_task_id";

  public static final String DATA_TASK_TYPE = "data_task_type";

  public static final String DATA_PARTITION_ID = "data_partition_id";

  public static final String DATA_PARTITION_DATE = "data_partition_date";

  public static final String DATA_TASK_PRIORITY = "data_task_priority";

  public static final String DATA_TASK_RETRY_TIMES = "data_task_retry_times";

  public static final String DATA_TASK_STATUS = "data_task_status";

  public static final String DATA_TASK_STATUS_DESC = "data_task_status_desc";

  public static final String DATA_TASK_SOURCE = "data_task_source";

  public static final String DATA_TASK_PARENT_ID = "data_task_parent_id";

  public static final String DATA_TASK_PARAM = "data_task_param";

  public static final String DATA_TASK_START_TIME = "data_task_start_time";

  public static final String DATA_TASK_END_TIME = "data_task_end_time";

  public static final String DATA_TASK_LOG = "data_task_log";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.dataTaskStatus;
  }

  /**
   * 开启日志记录，只有开启之后，才能调用log()方法进行日志记录
   *
   * @author spike.wang
   * @date 2022/8/8 14:58
   */
  private void openLog() {
    this.logWriter = new StringBuilder();
    if (this.dataTaskLog != null) {
      this.logWriter.append(this.dataTaskLog);
      this.dataTaskLog = null;
    }
  }

  /**
   * 记录日志，往已有的日志追加
   *
   * @param message 日志消息
   *
   * @author spike.wang
   * @date 2022/8/8 15:00
   */
  public void log(String message) {
    if (this.logWriter == null) {
      this.openLog();
    }
    this.logWriter.append("[")
        .append(DateUtil.now())
        .append("] ")
        .append(message)
        .append("\n");
  }

  /**
   * 刷新日志，每次存盘之前必须手动刷新
   *
   * @author spike.wang
   * @date 2022/8/8 15:00
   */
  public void flushLog() {
    if (this.logWriter != null) {
      this.dataTaskLog = this.logWriter.toString();
    } else {
      this.dataTaskLog = "";
    }
  }

  /**
   * 添加任务自定义参数
   *
   * @param key   参数key
   * @param value 参数value
   *
   * @author spike.wang
   * @date 2022/8/8 15:01
   */
  public void addTaskParam(String key, String value) {
    Map<String, Object> paramMap = this.parseDataTaskParam();

    paramMap.put(key, value);
    this.dataTaskParam = JacksonUtil.writeJson(paramMap);
  }

  /**
   * 获取任务自定义参数
   *
   * @param key 参数key
   *
   * @return java.util.Optional<java.lang.Object> 参数value，可能为空
   *
   * @author spike.wang
   * @date 2022/8/8 15:01
   */
  public Optional<Object> getTaskParam(String key) {
    Map<String, Object> paramMap = this.parseDataTaskParam();

    return Optional.ofNullable(paramMap.get(key));
  }

  /**
   * 解析数据库中存在的任务自定义参数
   *
   * @return java.util.Map<java.lang.String, java.lang.Object> 数据库中存在的任务自定义参数Map
   *
   * @author spike.wang
   * @date 2022/8/8 15:03
   */
  private Map<String, Object> parseDataTaskParam() {
    Map<String, Object> paramMap = null;
    if (CharSequenceUtil.isNotEmpty(this.dataTaskParam)) {
      try {
        paramMap = JacksonUtil.readJsonString(this.dataTaskParam, Map.class);
      } catch (Exception e) {
        log.debug("数据维护任务{}已有的参数无法识别为JSON对象，可能是人工手动插入，忽略此配置", this.dataTaskId, e);
      }
    }

    if (paramMap == null) {
      paramMap = new HashMap<>(1);
    }

    return paramMap;
  }

  /**
   * 标记任务状态
   *
   * @param statusEnum 新的任务状态
   * @param statusDesc 任务状态描述
   *
   * @author spike.wang
   * @date 2022/8/8 15:03
   */
  public void markStatus(DataTaskStatusEnum statusEnum, String statusDesc) {
    this.dataTaskStatus = statusEnum;
    this.dataTaskStatusDesc = statusDesc;
  }


}
