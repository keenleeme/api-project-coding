package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险访问IP分布(行为风险清单)视图类
 *
 *
 * @author stream.shen
 * @ClassName RiskBehaviorIpDistributionVO.java
 * @createTime 2022/12/28 14:39:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorIpDistributionVO implements Serializable {

  /**
   * 审计日志ID
   */
  private String auditId;

  /**
   * 行为风险Ip名称
   */
  private String riskBehaviorIpName;

  /**
   * 行为风险安全域
   */
  private String riskBehaviorSecurityDomain;

  /**
   * 行为风险地域名称
   */
  private String riskBehaviorSipRegionName;

  /**
   * 行为风险Ip数量
   */
  private Long riskBehaviorIpNum;

}
