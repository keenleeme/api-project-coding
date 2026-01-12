package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorBodyClassEnum;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author stream.shen
 * @ClassName RiskBehaviorAnalyzeIpAccountDistribution.java
 * @createTime 2023/3/14 14:53:00
 */
@Data
@Accessors(chain = true)
public class RiskBehaviorAnalyzeIpAccountDistributionVO implements Serializable {
  /**
   * 分布类型 ip/account
   */
  private RiskBehaviorBodyClassEnum riskBehaviorDistributionClass;

  /**
   * 账号分布
   */
  private List<RiskBehaviorAccountDistributionVO> riskBehaviorAccountDistributions;

  /**
   * ip分布
   */
  private List<RiskBehaviorIpDistributionVO> riskBehaviorIpDistributions;
}
