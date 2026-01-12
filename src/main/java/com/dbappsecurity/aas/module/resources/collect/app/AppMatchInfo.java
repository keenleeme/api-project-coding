package com.dbappsecurity.aas.module.resources.collect.app;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * 应用匹配信息 对应JSON格式：{"appId": 1111,"hashKey": 2222,"splitAppList": [{"urlPrefix": "/api","appId": 22233}]}
 */
@Data
public class AppMatchInfo {

  /**
   * 应用ID
   */
  private Long appId;

  /**
   * hashKey
   */
  private Long hashKey;

  /**
   * 拆分应用列表
   */
  private List<SplitAppInfo> splitAppList;

  /**
   * 添加拆分应用
   */
  public void addSplitApp(String urlPrefix, Long appId) {
    if (splitAppList == null) {
      splitAppList = new ArrayList<>();
    }
    splitAppList.add(new SplitAppInfo(urlPrefix, appId));
  }

  /**
   * 拆分应用信息
   */
  @Data
  public static class SplitAppInfo {

    private String urlPrefix;
    private Long appId;

    public SplitAppInfo(String urlPrefix, Long appId) {
      this.urlPrefix = urlPrefix;
      this.appId = appId;
    }
  }
}