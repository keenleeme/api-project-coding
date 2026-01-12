package com.dbappsecurity.aas.module.data.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.io.Serializable;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

/**
 * 数据清理相关配置
 *
 * @author spike.wang
 * @ClassName DataCleanupConfig.java
 * @createTime 2022/7/22 15:35:00
 */
@Data
public class DataCleanupConfig implements Serializable {

  private static final String CONFIG_GROUP = "dataCleanup";

  /**
   * 数据清理是否启用
   */
  @Range(min = 0, max = 1, message = "数据清理是否启用配置项只能选择启用或未启用")
  @SystemConfigField(group = CONFIG_GROUP, key = "enable")
  private Integer enable;

  /**
   * 在线数据最大占用空间百分比
   */
  @Range(min = 0, max = 100, message = "在线数据最大占用空间百分比必须在0 - 100之间")
  @SystemConfigField(group = CONFIG_GROUP, key = "onlineMaxPercent")
  private Integer onlineMaxPercent;

  /**
   * 在线数据最大占用空间百分比默认值
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "onlineMaxPercent", readonly = true, queryDefaultValue = true)
  private Integer onlineMaxPercentDefault;

  /**
   * 在线数据最大保存天数
   */
  @Range(min = 1, max = 3650, message = "在线数据最大保存天数要在1 - 3650之间")
  @SystemConfigField(group = CONFIG_GROUP, key = "onlineMaxDays")
  private Integer onlineMaxDays;

  /**
   * 在线数据最大保留天数默认值
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "onlineMaxDays", readonly = true, queryDefaultValue = true)
  private Integer onlineMaxDaysDefault;

  /**
   * 备份数据最大占用空间百分比
   */
  @Range(min = 0, max = 100, message = "备份数据最大占用空间百分比必须在0 - 100之间")
  @SystemConfigField(group = CONFIG_GROUP, key = "backupMaxPercent")
  private Integer backupMaxPercent;

  /**
   * 备份数据最大占用百分比默认值
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "backupMaxPercent", readonly = true, queryDefaultValue = true)
  private Integer backupMaxPercentDefault;

  /**
   * 所有数据最大占用百分比
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "allMaxPercent", readonly = true)
  private Integer allDataMaxPercent;

  /**
   * 固态硬盘中的在线数据最大占用固态硬盘的百分比
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "onlineSSDMaxPercent")
  private Integer onlineSSDMaxPercent;

}
