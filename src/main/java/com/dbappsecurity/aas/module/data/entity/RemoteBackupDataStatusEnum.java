package com.dbappsecurity.aas.module.data.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 远程备份数据的状态枚举
 *
 * @author spike.wang
 * @ClassName RemoteBackupDataStatusEnum.java
 * @createTime 2022/7/21 22:31:00
 */
@Getter
@AllArgsConstructor
public enum RemoteBackupDataStatusEnum {

  /**
   * 已上传
   */
  UPLOADED("uploaded"),

  /**
   * 未上传
   */
  NO_UPLOAD("noUpload"),

  /**
   * 上传中
   */
  UPLOADING("uploading");

  /**
   * 状态枚举在数据库中的值
   */
  @JsonValue
  @EnumValue
  private final String value;
}
