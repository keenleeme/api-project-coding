package com.dbappsecurity.aas.module.data.entity;

import cn.hutool.core.io.FileUtil;
import lombok.Data;

/**
 * ClickHouse Part信息实体类
 *
 * @author spike.wang
 * @ClassName ClickHousePart.java
 * @createTime 2025-10-31 17:32
 */
@Data
public class ClickHousePart {

  /**
   * part名称
   */
  private String partName;

  /**
   * 表名
   */
  private String tableName;

  /**
   * part在磁盘上的大小（字节）
   */
  private Long bytesOnDisk;


  @Override
  public String toString() {
    return "{tableName=" + tableName +
        ", partName=" + partName +
        ", bytesOnDisk=" + FileUtil.readableFileSize(bytesOnDisk) + '}';
  }
}