package com.dbappsecurity.aas.module.resources.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 应用hash元数据
 *
 * @author stream.shen
 * @ClassName ResAppHashMetaData.java
 * @createTime 2025/11/13 15:00:00
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResAppHashMetaData {

  /**
   * hash值
   */
  private Long hashKey;

  /**
   * hash原始字符串
   */
  private String rawKey;

}
