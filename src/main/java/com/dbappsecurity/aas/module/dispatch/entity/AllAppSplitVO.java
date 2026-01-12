package com.dbappsecurity.aas.module.dispatch.entity;

import java.util.List;
import lombok.Data;

/**
 * 应用拆分配置视图类
 *
 * @author stream.shen
 * @ClassName AllAppSplitVO.java
 * @createTime 2025/7/8 17:32:00
 */
@Data
public class AllAppSplitVO {

  private List<AppSplitConfig> application;

  @Data
  public static class AppSplitConfig{

    /**
     * 应用hash(需要同后端保持一致)
     */
    private String hashKey;

    /**
     * 应用主键ID
     */
    private Long applicationId;

    /**
     * 拆分出来的应用集合
     */
    private List<AppConfig> splitApplication;

  }


  @Data
  public static class AppConfig{
    /**
     * 应用主键ID
     */
    private Long applicationId;
    /**
     * URL前缀
     */
    private String rule;
  }


}
