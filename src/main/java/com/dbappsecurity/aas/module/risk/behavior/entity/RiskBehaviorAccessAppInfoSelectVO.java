package com.dbappsecurity.aas.module.risk.behavior.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 脆弱性风险访问应用信息选择器展示类
 *
 * @author zhen.li
 * @ClassName RiskBehaviorAccessAppInfo.java
 * @createTime 2023/12/26 15:36:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorAccessAppInfoSelectVO {

  /**
   * 应用状态
   */
  private String appStatus;

  /**
   * 应用名称(多个应用名称通过 '、' 拼接)
   */
  private String appName;

  /**
   * 应用名称数量
   */
  private Long appNameNum;

  /**
   * 应用状态统计数量
   */
  private Long appStatusNum;

}
