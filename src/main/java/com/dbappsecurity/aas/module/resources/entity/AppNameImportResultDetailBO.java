package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 应用名称导入结果详情
 *
 * @author zhen.li
 * @ClassName AppNameImportResultDetail.java
 * @createTime 2025/8/25 15:03:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AppNameImportResultDetailBO {

  /**
   * 原始应用名称
   */
  private String originalAppName;

  /**
   * 新应用名称
   */
  private String newAppName;

  /**
   * 失败原因
   */
  private String failureReason;

}
