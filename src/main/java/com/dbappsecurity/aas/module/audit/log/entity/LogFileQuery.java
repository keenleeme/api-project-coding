package com.dbappsecurity.aas.module.audit.log.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2022/07/08 11:06:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class LogFileQuery extends LogAuditQuery{

  /**
   * 文件日志Id(英文逗号隔开)
   */
  @CommaList
  private String fileLogId;

  /**
   * 文件大小大于等于
   */
  private String fileSizeGe;

  /**
   * 文件大小小于等于
   */
  private String fileSizeLe;
}
