package com.dbappsecurity.aas.module.data.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.query.QueryIn;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.Data;

/**
 * 数据维护任务查询条件
 *
 * @author spike.wang
 * @ClassName DataTaskQueryDTO.java
 * @createTime 2022/7/26 10:10:00
 */
@Data
public class DataTaskQueryDTO {

  /**
   * 分页条件
   */
  @JsonUnwrapped
  private Pages<DataTask> pages;

  /**
   * 数据分区ID
   */
  @QueryIn(DataTask.DATA_PARTITION_ID)
  private String dataPartitionId;

  /**
   * 数据分区日期
   */
  @QueryIn(DataTask.DATA_PARTITION_DATE)
  private String dataPartitionDate;

  /**
   * 数据维护任务ID
   */
  @QueryIn(DataTask.DATA_TASK_ID)
  private String dataTaskId;

  /**
   * 数据维护任务类型
   */
  @QueryIn(DataTask.DATA_TASK_TYPE)
  private String dataTaskType;

  /**
   * 数据维护任务状态
   */
  @QueryIn(DataTask.DATA_TASK_STATUS)
  private String dataTaskStatus;

  /**
   * 数据维护任务来源
   */
  @QueryIn(DataTask.DATA_TASK_SOURCE)
  private String dataTaskSource;

}
