package com.dbappsecurity.aas.module.resources.collect.app;

import com.dbappsecurity.aas.module.resources.entity.ResAppHashMetaData;
import lombok.Data;

/**
 * 应用匹配结果
 */
@Data
public class AppMatchResult {

  /**
   * 是否找到匹配的应用
   */
  private boolean found;

  /**
   * 应用ID
   */
  private Long appId;

  /**
   * hashKey
   */
  private Long hashKey;

  /**
   * 哈希值原始字符串
   */
  private String rawKey;

  private AppMatchResult(boolean found, Long appId, Long hashKey,String rawKey) {
    this.found = found;
    this.appId = appId;
    this.hashKey = hashKey;
    this.rawKey = rawKey;
  }

  /**
   * 创建找到匹配应用的结果
   */
  public static AppMatchResult found(Long appId, ResAppHashMetaData resAppHashMetaData) {
    return new AppMatchResult(true, appId, resAppHashMetaData.getHashKey(), resAppHashMetaData.getRawKey());
  }

  /**
   * 创建未找到匹配应用的结果
   */
  public static AppMatchResult notFound() {
    return new AppMatchResult(false, null, null,null);
  }

  /**
   * 创建未找到匹配应用但有hashKey的结果
   */
  public static AppMatchResult notFound(ResAppHashMetaData resAppHashMetaData) {
    return new AppMatchResult(false, null, resAppHashMetaData.getHashKey(), resAppHashMetaData.getRawKey());
  }
}