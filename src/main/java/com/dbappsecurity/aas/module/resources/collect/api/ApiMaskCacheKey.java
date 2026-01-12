package com.dbappsecurity.aas.module.resources.collect.api;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API参数位掩码缓存Key
 *
 * @author spike.wang
 * @ClassName ApiMaskCacheKey.java
 * @createTime 2025/10/28 13:55:00
 */
@Data
@Accessors(chain = true)
public class ApiMaskCacheKey {

  /**
   * 应用ID
   */
  private String appId;

  /**
   * HTTP方法
   */
  private String httpMethod;

  /**
   * API段长度
   */
  private int apiSegmentsLength;


  public void clear() {
    this.appId = null;
    this.httpMethod = null;
    this.apiSegmentsLength = 0;
  }

}
