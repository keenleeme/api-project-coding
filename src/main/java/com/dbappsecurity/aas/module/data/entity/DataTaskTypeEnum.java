package com.dbappsecurity.aas.module.data.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据维护任务类型枚举
 *
 * @author spike.wang
 * @ClassName DataTaskTypeEnum.java
 * @createTime 2022/7/21 23:36:00
 */
@Getter
@AllArgsConstructor
public enum DataTaskTypeEnum {

  /**
   * 数据备份
   */
  BACKUP("backup"),

  /**
   * 从本地还原
   */
  LOCAL_RESTORE("localRestore"),

  /**
   * 数据上传
   */
  UPLOAD("upload"),

  /**
   * 从远程还原
   */
  REMOTE_RESTORE("remoteRestore"),

  /**
   * 清理在线数据
   */
  ONLINE_CLEANUP("onlineCleanup"),

  /**
   * 清理备份数据
   */
  BACKUP_CLEANUP("backupCleanup"),

  /**
   * 日志记录，无实际动作
   */
  LOG("log");

  /**
   * 状态枚举在数据库中的值
   */
  @JsonValue
  @EnumValue
  private final String value;

}
