package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险访问UA分布(风险性分析)视图类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorUADistributionVO.java
 * @createTime 2022/12/28 19:33:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorUADistributionVO implements Serializable {

  /**
   * 行为风险Ua名称
   */
  private String riskBehaviorUAName;

  /**
   * 行为风险Ua数量
   */
  private Long riskBehaviorUANum;

}
