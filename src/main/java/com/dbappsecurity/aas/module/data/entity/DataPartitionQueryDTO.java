package com.dbappsecurity.aas.module.data.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.query.QueryIn;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.Data;

/**
 * 数据分区查询条件DTO
 *
 * @author spike.wang
 * @ClassName DataPartitionQueryDTO.java
 * @createTime 2022/7/25 10:35:00
 */
@Data
public class DataPartitionQueryDTO {

  /**
   * 分页条件信息
   */
  @JsonUnwrapped
  private Pages<DataPartition> pages;

  /**
   * 数据分区ID
   */
  @CommaList
  @QueryIn(DataPartition.DATA_PARTITION_ID)
  private String dataPartitionId;

  /**
   * 数据分区日期
   */
  @CommaList
  @QueryIn(DataPartition.DATA_PARTITION_DATE)
  private String dataPartitionDate;

  /**
   * 在线数据状态
   */
  @CommaList
  @QueryIn(DataPartition.ONLINE_DATA_STATUS)
  private String onlineDataStatus;

  /**
   * 本地备份数据状态
   */
  @CommaList
  @QueryIn(DataPartition.LOCAL_BACKUP_DATA_STATUS)
  private String localBackupDataStatus;

  /**
   * 远程备份数据状态
   */
  @CommaList
  @QueryIn(DataPartition.REMOTE_BACKUP_DATA_STATUS)
  private String remoteBackupDataStatus;


}
