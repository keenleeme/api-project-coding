package com.dbappsecurity.aas.module.data.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import java.io.Serializable;
import java.time.format.DateTimeFormatter;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

/**
 * 数据本地备份配置
 *
 * @author spike.wang
 * @ClassName DataLocalBackupConfig.java
 * @createTime 2022/7/24 18:21:00
 */
@Data
public class DataLocalBackupConfig implements Serializable {

  /**
   * 执行时间表达式的时间格式
   */
  public static final DateTimeFormatter EXECUTE_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

  private static final String CONFIG_GROUP = "dataLocalBackup";

  /**
   * 数据本地自动备份是否启用，0禁用，1启用
   */
  @Range(min = 0, max = 1, message = "本地备份启禁用配置只能选择启用或禁用")
  @SystemConfigField(group = CONFIG_GROUP, key = "enable")
  private Integer dataLocalBackupEnable;

  /**
   * 数据本地自动备份是否启用 - 配置项默认值，只读，用于还原默认配置
   */
  @JsonProperty(access = Access.READ_ONLY)
  @SystemConfigField(group = CONFIG_GROUP, key = "enable", readonly = true, queryDefaultValue = true)
  private Integer dataLocalBackupEnableDefault;

  /**
   * 数据本地自动备份时备份多少天之前的数据
   */
  @Min(value = 1, message = "本地备份只能备份至少1天前的数据")
  @SystemConfigField(group = CONFIG_GROUP, key = "beforeDays")
  private Integer dataLocalBackupBeforeDays;

  /**
   * 数据本地自动备份时备份多少天之前的数据 - 配置项默认值，只读，用于还原默认配置
   */
  @JsonProperty(access = Access.READ_ONLY)
  @SystemConfigField(group = CONFIG_GROUP, key = "beforeDays", readonly = true, queryDefaultValue = true)
  private Integer dataLocalBackupBeforeDaysDefault;

  /**
   * 数据本地自动备份执行时间，格式HH:mm，如04:00即为凌晨4点整执行备份
   */
  @Pattern(regexp = "^(([01]\\d)|(2[0-3])):([0-5]\\d)$", message = "本地备份执行时间必须在00:00到23:59之间")
  @SystemConfigField(group = CONFIG_GROUP, key = "executeTime")
  private String dataLocalBackupExecuteTime;

  /**
   * 数据本地自动备份执行时间 - 配置项默认值，只读，用于还原默认配置
   */
  @JsonProperty(access = Access.READ_ONLY)
  @SystemConfigField(group = CONFIG_GROUP, key = "executeTime", readonly = true, queryDefaultValue = true)
  private String dataLocalBackupExecuteTimeDefault;

  /**
   * 数据本地备份压缩等级
   */
  @Range(min = 1, max = 9, message = "本地备份压缩等级只能在1到9之间")
  @SystemConfigField(group = CONFIG_GROUP, key = "compressLevel")
  private Integer dataLocalBackupCompressLevel;

  /**
   * 数据本地备份压缩等级 - 配置项默认值，只读，用于还原默认配置
   */
  @JsonProperty(access = Access.READ_ONLY)
  @SystemConfigField(group = CONFIG_GROUP, key = "compressLevel", readonly = true, queryDefaultValue = true)
  private Integer dataLocalBackupCompressLevelDefault;

}
