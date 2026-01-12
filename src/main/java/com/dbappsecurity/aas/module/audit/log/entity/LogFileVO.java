package com.dbappsecurity.aas.module.audit.log.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 *  返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2022/07/08 11:06:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class LogFileVO extends FileLog {

  /**
   * 文件日志ID
   */
  @JsonProperty("fileLogId")
  private String fileId;

  /**
   * 审计日志ID
   */
  @JsonProperty("auditLogId")
  private String auditId;

  @JsonProperty("fileExt1")
  private String ext1;

  @JsonProperty("fileExt2")
  private String ext2;

  @JsonProperty("fileExt3")
  private String ext3;

  @JsonProperty("fileExt4")
  private String ext4;

  @JsonProperty("fileExt5")
  private String ext5;

  @JsonProperty("fileExt6")
  private String ext6;

  @JsonProperty("fileExt7")
  private String ext7;

}
