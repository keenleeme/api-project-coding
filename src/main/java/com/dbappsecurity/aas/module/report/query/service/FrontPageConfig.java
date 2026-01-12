package com.dbappsecurity.aas.module.report.query.service;


import lombok.Data;

/**
 * 首页接口配置实体类
 *
 * @author stream.shen
 * @ClassName FrontPageAppConfig.java
 * @createTime 2024/5/13 10:12:00
 */
@Data
public class FrontPageConfig {

  /**
   * 首页接口缓存开关
   */
  private boolean enableCache;

  /**
   * 缓存定时刷新cron表达式
   */
  private String refreshCacheCron;


}
