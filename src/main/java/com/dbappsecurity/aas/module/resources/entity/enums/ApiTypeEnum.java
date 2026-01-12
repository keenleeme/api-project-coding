package com.dbappsecurity.aas.module.resources.entity.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * API类型枚举
 *
 * @author stream.shen
 * @ClassName ApiTypeEnum.java
 * @createTime 2022/8/24 13:47:00
 */
@Getter
@AllArgsConstructor
public enum ApiTypeEnum {
  /**
   * 空类型
   */
  NONE("", ""),
  /**
   * 登录接口
   */
  LOGIN("login", "登录API"),
  /**
   * 文件下载接口
   */
  DOWNLOAD("download", "文件下载API"),
  /**
   * 文件上传接口
   */
  UPLOAD("upload", "文件上传API"),
  /**
   * 敏感接口
   */
  SENSITIVE("sensitive", "敏感API"),
  /**
   * 含有账号信息的接口
   */
  ACCOUNT("account", "含有账号信息的接口"),
  /**
   * 服务接口
   */
  SERVER("server", "服务接口"),
  /**
   * 数据库操作接口
   */
  DATABASE("database", "数据库操作接口"),
  /**
   * 命令操作接口
   */
  COMMAND("command", "命令操作接口");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

  public static ApiTypeEnum getApiTypeEnumByValue(String value) {
    if (CharSequenceUtil.isBlank(value)) {
      return ApiTypeEnum.NONE;
    }
    switch (value) {
      case "login":
        return ApiTypeEnum.LOGIN;
      case "download":
        return ApiTypeEnum.DOWNLOAD;
      case "upload":
        return ApiTypeEnum.UPLOAD;
      case "sensitive":
        return ApiTypeEnum.SENSITIVE;
      case "account":
        return ApiTypeEnum.ACCOUNT;
      case "server":
        return ApiTypeEnum.SERVER;
      case "database":
        return ApiTypeEnum.DATABASE;
      case "command":
        return ApiTypeEnum.COMMAND;
      default:
        return ApiTypeEnum.NONE;
    }
  }
}
