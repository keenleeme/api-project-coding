package com.dbappsecurity.aas.module.data.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.config.AppConfig;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.io.Serializable;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据分区
 *
 * @author spike.wang
 * @createTime 2022/07/21 22:04:00
 */
@Slf4j
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_data_partition")
public class DataPartition extends Model<DataPartition> implements Comparable<DataPartition> {

  private static final long serialVersionUID = 1L;

  /**
   * 数据分区ID
   */
  @OrderByField
  @TableId(value = "data_partition_id", type = IdType.ASSIGN_ID)
  private String dataPartitionId;

  /**
   * 数据分区日期
   */
  @OrderByField
  @TableField("data_partition_date")
  private LocalDate dataPartitionDate;

  /**
   * 在线数据的状态：online数据在线，cleared在线数据已清理，restored数据已恢复，restoring数据恢复中
   */
  @OrderByField
  @TableField("online_data_status")
  private OnlineDataStatusEnum onlineDataStatus;

  /**
   * 本地备份数据的状态：backedUp数据已备份，cleared备份数据已清理，backingUp数据备份中，noBackup未备份
   */
  @OrderByField
  @TableField("local_backup_data_status")
  private LocalBackupDataStatusEnum localBackupDataStatus;

  /**
   * 远程备份数据的状态：uploaded已上传，noUpload未上传，uploading上传中
   */
  @OrderByField
  @TableField("remote_backup_data_status")
  private RemoteBackupDataStatusEnum remoteBackupDataStatus;

  /**
   * 在线数据大小（b）
   */
  @OrderByField
  @TableField("online_data_size")
  @JsonSerialize(using = ToStringSerializer.class)
  private Long onlineDataSize;

  /**
   * 备份数据大小（b）
   */
  @OrderByField
  @TableField("backup_data_size")
  @JsonSerialize(using = ToStringSerializer.class)
  private Long backupDataSize;

  /**
   * 创建时间
   */
  @OrderByField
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
   * 此分区最近的数据任务列表
   */
  @TableField(exist = false)
  private List<DataTask> dataTaskList;


  public static final String DATA_PARTITION_ID = "data_partition_id";

  public static final String DATA_PARTITION_DATE = "data_partition_date";

  public static final String ONLINE_DATA_STATUS = "online_data_status";

  public static final String LOCAL_BACKUP_DATA_STATUS = "local_backup_data_status";

  public static final String REMOTE_BACKUP_DATA_STATUS = "remote_backup_data_status";

  public static final String ONLINE_DATA_SIZE = "online_data_size";

  public static final String BACKUP_DATA_SIZE = "backup_data_size";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  /**
   * 数据分区中的日期格式
   */
  public static final DateTimeFormatter PARTITION_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

  /**
   * 备份文件的日期格式
   */
  public static final DateTimeFormatter BACKUP_FILE_FORMATTER = DateTimeFormatter.ofPattern(
      "yyyy/yyyyMMdd/yyyyMMdd'.bak'");

  /**
   * 日志分区名称格式
   */
  public static final DateTimeFormatter LOG_PARTITION_FORMATTER = DateTimeFormatter.ofPattern(
      "yyyyMMdd");

  /**
   * clickhouse备份目录名称格式
   */
  public static final DateTimeFormatter CLICKHOUSE_BACKUP_DIR_FORMATTER = DateTimeFormatter.ofPattern(
      "'log_backup_'yyyyMMdd");

  /**
   * clickhouse备份目录中，审计日志子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_AUDIT = "audit";

  /**
   * clickhouse备份目录中，告警日志子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_ALARM = "alarm";

  /**
   * clickhouse备份目录中，文件日志子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_FILE = "file";

  /**
   * clickhouse备份目录中，report_active_asset子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_REPORT_ACTIVE_ASSET = "report_active_asset";

  /**
   * clickhouse备份目录中，report_active_risk子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_REPORT_ACTIVE_RISK = "report_active_risk";

  /**
   * clickhouse备份目录中，report_data_tag_values子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_REPORT_DATA_TAG_VALUES = "report_data_tag_values";

  /**
   * clickhouse备份目录中，report_front_page_access_flow_direction子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_REPORT_FRONT_PAGE_ACCESS_FLOW_DIRECTION = "report_front_page_access_flow_direction";

  /**
   * clickhouse备份目录中，report_front_page_alarm_num_sip子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_REPORT_FRONT_PAGE_ALARM_NUM_SIP = "report_front_page_alarm_num_sip";

  /**
   * clickhouse备份目录中，report_risk_behavior_analyze子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_REPORT_RISK_BEHAVIOR_ANALYZE = "report_risk_behavior_analyze";

  /**
   * clickhouse备份目录中，report_risk_behavior_analyze_api_distribution子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_REPORT_RISK_BEHAVIOR_ANALYZE_API_DISTRIBUTION = "report_risk_behavior_analyze_api_distribution";

  /**
   * clickhouse备份目录中，report_visit_num_trend子目录
   */
  public static final String CLICKHOUSE_BACKUP_DIR_REPORT_VISIT_NUM_TREND = "report_visit_num_trend";

  /**
   * clickhouse备份目录中，原始的store子目录（存放原始shadow数据）
   */
  public static final String CLICKHOUSE_BACKUP_DIR_STORE = "store";

  /**
   * clickhouse数据目录中，detached目录，用于暂存待恢复的文件
   */
  public static final String CLICKHOUSE_DETACHED_DIR_NAME = "detached";

  /**
   * clickhouse表名：审计日志
   */
  public static final String CLICKHOUSE_TABLE_NAME_AUDIT = "log_audit";

  /**
   * clickhouse表名：告警日志
   */
  public static final String CLICKHOUSE_TABLE_NAME_ALARM = "log_alarm";

  /**
   * clickhouse表名：文件日志
   */
  public static final String CLICKHOUSE_TABLE_NAME_FILE = "log_file";

  /**
   * clickhouse表名：report_active_asset
   */
  public static final String CLICKHOUSE_TABLE_NAME_REPORT_ACTIVE_ASSET = "report_active_asset";

  /**
   * clickhouse表名：report_active_risk
   */
  public static final String CLICKHOUSE_TABLE_NAME_REPORT_ACTIVE_RISK = "report_active_risk";

  /**
   * clickhouse表名：report_data_tag_values
   */
  public static final String CLICKHOUSE_TABLE_NAME_REPORT_DATA_TAG_VALUES = "report_data_tag_values";

  /**
   * clickhouse表名：report_front_page_access_flow_direction
   */
  public static final String CLICKHOUSE_TABLE_NAME_REPORT_FRONT_PAGE_ACCESS_FLOW_DIRECTION = "report_front_page_access_flow_direction";

  /**
   * clickhouse表名：report_front_page_alarm_num_sip
   */
  public static final String CLICKHOUSE_TABLE_NAME_REPORT_FRONT_PAGE_ALARM_NUM_SIP = "report_front_page_alarm_num_sip";

  /**
   * clickhouse表名：report_risk_behavior_analyze
   */
  public static final String CLICKHOUSE_TABLE_NAME_REPORT_RISK_BEHAVIOR_ANALYZE = "report_risk_behavior_analyze";

  /**
   * clickhouse表名：report_risk_behavior_analyze_api_distribution
   */
  public static final String CLICKHOUSE_TABLE_NAME_REPORT_RISK_BEHAVIOR_ANALYZE_API_DISTRIBUTION = "report_risk_behavior_analyze_api_distribution";

  /**
   * clickhouse表名：report_visit_num_trend
   */
  public static final String CLICKHOUSE_TABLE_NAME_REPORT_VISIT_NUM_TREND = "report_visit_num_trend";

  @Override
  public Serializable pkVal() {
    return this.remoteBackupDataStatus;
  }

  @Override
  public int compareTo(DataPartition o) {
    //日期越小，则对象认为越小
    return this.dataPartitionDate.compareTo(o.dataPartitionDate);
  }

  /**
   * 获取本地备份文件路径
   *
   * @return java.nio.file.Path 本地备份文件路径
   *
   * @author spike.wang
   * @date 2022/8/8 14:41
   */
  @JsonIgnore
  public Path getBackupFilePath() {
    String relativePath = this.getBackupRelativePath();
    String backupBasePath = AppConfig.getInstance().getDataManage().getBackupBasePath();

    return Path.of(backupBasePath, relativePath);
  }

  /**
   * 获取本地备份文件所在目录
   *
   * @return java.nio.file.Path 本地备份文件所在目录
   *
   * @author spike.wang
   * @date 2022/8/8 14:41
   */
  @JsonIgnore
  public Path getBackupDir() {
    return this.getBackupFilePath().getParent();
  }

  /**
   * 获取远程备份文件路径
   *
   * @param remoteBasePath 远程备份基础路径
   * @param nodeId         当前服务器节点ID
   *
   * @return java.nio.file.Path 远程备份文件路径
   *
   * @author spike.wang
   * @date 2022/8/8 14:43
   */
  @JsonIgnore
  public Path getRemoteBackupPath(String remoteBasePath, String nodeId) {
    String relativePath = this.getBackupRelativePath();

    return Path.of(remoteBasePath, nodeId, relativePath);
  }

  /**
   * 获取clickhouse日志分区名称（三大日志的分区名称都一样）
   *
   * @return java.lang.String clickhouse中的日志分区名称
   *
   * @author spike.wang
   * @date 2022/11/21 14:25
   */
  @JsonIgnore
  public String getLogPartitionName() {
    return LOG_PARTITION_FORMATTER.format(this.dataPartitionDate);
  }

  /**
   * 获取clickhouse备份目录名称
   *
   * @return java.lang.String clickhouse备份目录名称
   *
   * @author spike.wang
   * @date 2022/11/21 16:37
   */
  @JsonIgnore
  public String getClickHouseBackupDirName() {
    return CLICKHOUSE_BACKUP_DIR_FORMATTER.format(this.dataPartitionDate);
  }

  /**
   * 获取clickhouse备份目录全路径
   *
   * @return java.nio.file.Path clickhouse备份目录全路径
   *
   * @author spike.wang
   * @date 2022/11/21 16:40
   */
  @JsonIgnore
  public Path getClickHouseBackupPath() {
    String clickhouseBasePath = AppConfig.getInstance().getDataManage().getClickhouseBasePath();
    String clickHouseBackupDirName = this.getClickHouseBackupDirName();

    return Path.of(clickhouseBasePath, "shadow", clickHouseBackupDirName);
  }

  /**
   * 获取备份文件的相对路径
   *
   * @return java.lang.String 备份文件的相对路径
   *
   * @author spike.wang
   * @date 2022/8/8 14:44
   */
  @JsonIgnore
  private String getBackupRelativePath() {
    return BACKUP_FILE_FORMATTER.format(this.dataPartitionDate);
  }

  /**
   * 从数据分区名称中解析数据日期，如果分区名称格式不符，则返回null
   *
   * @param partitionName 数据分区名称
   *
   * @return java.time.LocalDate 从分区名称中提取出来的数据日期
   *
   * @author spike.wang
   * @date 2022/8/8 19:51
   */
  @JsonIgnore
  public static LocalDate getDateByPartitionName(String partitionName) {
    LocalDate partitionDate;
    try {
      partitionDate = LocalDate.parse(partitionName, LOG_PARTITION_FORMATTER);
    } catch (DateTimeException e) {
      log.debug("解析分区{}中的日期失败", partitionName, e);
      partitionDate = null;
    }

    return partitionDate;
  }


}
