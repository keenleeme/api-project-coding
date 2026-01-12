package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险访问UA分布(风险性分析)视图类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorApiDistributionVO.java
 * @createTime 2023/4/3 11:54:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorApiDistributionVO implements Serializable {

  /**
   * API
   */
  private String riskBehaviorApi;

  /**
   * 行为风险api数量
   */
  private Long riskBehaviorApiNum;

  /**
   * 应用ip
   */
  private String dip;

  /**
   * 应用端口
   */
  private Integer dport;
}
