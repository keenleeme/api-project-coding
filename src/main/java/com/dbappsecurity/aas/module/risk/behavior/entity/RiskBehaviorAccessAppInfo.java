package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 脆弱性风险访问应用信息
 *
 * @author zhen.li
 * @ClassName RiskBehaviorAccessAppInfo.java
 * @createTime 2023/12/26 15:36:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorAccessAppInfo {

  /**
   * 应用状态
   */
  private String appStatus;

  /**
   * 应用信息
   */
  private List<AppInfo> appInfo;

  /**
   * 排序
   */
  private Integer order;

  /**
   * 设置应用状态排序号
   *
   * @param appStatus 应用状态
   */
  public void setOrder(String appStatus) {
    switch (appStatus) {
      case "pivotal":
        this.order = 1;
        break;
      case "confirmed":
        this.order = 2;
        break;
      case "unimportant":
        this.order = 3;
        break;
      case "unidentified":
        this.order = 4;
        break;
      default:
        this.order = 5;
    }
  }

  @Data
  @Accessors(chain = true)
  @AllArgsConstructor
  @NoArgsConstructor
  public static class AppInfo{
    private String appName;
    private String appDomain;
  }
}
