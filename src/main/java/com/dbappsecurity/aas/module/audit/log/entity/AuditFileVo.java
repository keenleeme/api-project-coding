package com.dbappsecurity.aas.module.audit.log.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author stream.shen
 * @ClassName AuditFileVo.java
 * @createTime 2022/4/28 21:40:00
 */
@Data
@Accessors(chain = true)
public class AuditFileVo {

  /**
   * 文件名称
   */
  private String fileName;

  /**
   * 文件类型
   */
  private String fileType;

  /**
   * 文件操作类型
   * <p>枚举: download,upload
   * <p>枚举备注: download下载，upload上传
   */
  private String opType;

  /**
   * 文件大小
   */
  @JsonAlias("fileSize")
  private String size;

  /**
   * 文件的MD5
   */
  @JsonAlias("fileMD5")
  private String md5;

  /**
   * 文件的SHA256
   */
  @JsonAlias("fileSHA256")
  private String sha256;
}