package com.dbappsecurity.aas.module.resources.entity;

import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 批量导入应用名称结果展示类
 *
 * @author zhen.li
 * @ClassName AppNameImportResultVO.java
 * @createTime 2025/8/26 11:07:00
 */
@Data
@Accessors(chain = true)
public class AppNameImportResultVO implements Serializable {

  @Serial
  private static final long serialVersionUID = 7937499431790982188L;

  /**
   * 总导入条数
   */
  private Integer totalCount;

  /**
   * 成功条数
   */
  private Integer successCount;

  /**
   * 失败条数
   */
  private Integer failureCount;

  /**
   * 导入结果下载路径
   */
  private String downloadFilePath;

}
