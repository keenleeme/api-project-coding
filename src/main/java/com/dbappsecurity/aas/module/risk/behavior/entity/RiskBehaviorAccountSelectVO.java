package com.dbappsecurity.aas.module.risk.behavior.entity;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 行为风险主体账号信息下拉视图类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorAccountSelectVO.java
 * @createTime 2023/2/1 15:02:00
 */
@Data
@Accessors(chain = true)
public class RiskBehaviorAccountSelectVO {

  /**
   * 应用Ip
   */
  private String dip;

  /**
   * 应用端口
   */
  private Integer dport;

  /**
   * 账号名称
   */
  private String accountName;

  /**
   * 账号主键ID
   */
  private String accountId;

  /**
   * 应用主键ID
   */
  private String appId;

  /**
   * 应用名称
   */
  private String appName;

}
