package com.dbappsecurity.aas.module.data.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 本地备份数据状态枚举
 *
 * @author spike.wang
 * @ClassName LocalBackupDataStatusEnum.java
 * @createTime 2022/7/21 22:28:00
 */
@Getter
@AllArgsConstructor
public enum LocalBackupDataStatusEnum {

  /**
   * 数据已备份
   */
  BACKED_UP("backedUp"),

  /**
   * 备份数据已清理
   */
  CLEARED("cleared"),

  /**
   * 数据备份中
   */
  BACKING_UP("backingUp"),

  /**
   * 未备份
   */
  NO_BACKUP("noBackup");

  /**
   * 状态枚举在数据库中的值
   */
  @JsonValue
  @EnumValue
  private final String value;
}
