package com.dbappsecurity.aas.module.log.streaming.event;

/**
 * 审计日志标签列表
 *
 * @author spike.wang
 * @ClassName AuditLogTag.java
 * @createTime 2022/5/30 15:32:00
 */
public class AuditLogTag extends AbstractLogTag {

  /**
   * 审计日志ID
   */
  public static final String AUDIT_ID = "auditId";

  /**
   * 是否告警
   */
  public static final String IS_ALARM = "isAlarm";

  /**
   * 文件日志ID
   *
   * 不对外开放
   */
  public static final String FILE_ID_ALL = "fileIdAll";

  /**
   * 文件MD5
   *
   * 不对外开放
   */
  public static final String FILE_MD5_ALL = "fileMd5All";

  /**
   * 文件名称
   *
   * 不对外开放
   */
  public static final String FILE_NAME_ALL = "fileNameAll";

  /**
   * 大模型类型
   */
  public static final String LLM_TYPE = "llmType";

  /**
   * 是否启用大模型
   */
  public static final String LLM_AUDIT_ENABLE = "llmAuditEnable";


}
