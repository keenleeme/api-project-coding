package com.dbappsecurity.aas.module.log.streaming.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件日志事件实体
 *
 * @author spike.wang
 * @ClassName FileLogEvent.java
 * @createTime 2022/5/13 14:58:00
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FileLogEvent extends AbstractLogEvent {

  /**
   * 审计日志ID
   */
  @JsonProperty("audit_id")
  private Long auditId;

  /**
   * 文件日志ID
   */
  @JsonProperty("file_id")
  private Long fileId;

  /**
   * 文件名
   */
  @JsonProperty("file_name")
  private String fileName;

  /**
   * 文件MD5
   */
  @JsonProperty("file_md5")
  private String fileMd5;

  /**
   * 文件SHA256
   */
  @JsonProperty("file_sha256")
  private String fileSha256;

  /**
   * 文件大小（字节）
   */
  @JsonProperty("file_size")
  private Long fileSize;

  /**
   * 文件类型
   */
  @JsonProperty("file_type")
  private String fileType;

  /**
   * 是否告警
   */
  @JsonProperty("is_alarm")
  private Integer isAlarm;

  /**
   * 操作类型
   */
  @JsonProperty("file_op_type")
  private String fileOpType;

  /**
   * 文件存储路径,当前版本填空字符串
   */
  @JsonProperty("file_store_path")
  private String fileStorePath;

  /**
   * 数据标签命中详情信息 MD5
   */
  @JsonProperty("data_tag_hit_details_md5")
  private Map<String, List<String>> dataTagHitDetailsMd5;

  /**
   * 文件资源ID
   */
  @JsonProperty("file_res_id")
  private String fileResId;

  public FileLogEvent() {
    this.setLogType(LogTypeEnum.FILE);
  }

  @Override
  public String lookupTemplateKey(String key) {
    throw new UnsupportedOperationException("文件日志目前没有模板替换功能");
  }

  @Override
  public void clear() {
    super.clear();
    this.auditId = null;
    this.fileId = null;
    this.fileName = null;
    this.fileMd5 = null;
    this.fileSha256 = null;
    this.fileSize = null;
    this.fileType = null;
    this.isAlarm = null;
    this.fileOpType = null;
    this.fileStorePath = null;
    this.fileResId = null;
  }

  @Override
  public Long getId() {
    return this.getFileId();
  }


  @Override
  public LogTypeEnum getLogType() {
    if (super.getLogType() == null) {
      this.setLogType(LogTypeEnum.FILE);
    }

    return super.getLogType();
  }


}
