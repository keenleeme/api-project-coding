package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API资源对应脆弱性风险概况分布视图类
 *
 * @author stream.shen
 * @ClassName ResApiRiskFragilityProfileDistributionVO.java
 * @createTime 2024/7/11 16:55:00
 */
@Data
@Accessors(chain = true)
public class ResApiRiskFragilityProfileDistributionVO implements Serializable {

  private List<ResApiRiskFragilityProfileDistribution> lowLevelPolicyFragilityDistribution;

  private List<ResApiRiskFragilityProfileDistribution> middleLevelPolicyFragilityDistribution;

  private List<ResApiRiskFragilityProfileDistribution> highLevelPolicyFragilityDistribution;

  private List<ResApiRiskFragilityProfileDistribution> allPolicyFragilityDistribution;

  @Data
  @Accessors(chain = true)
  public static class ResApiRiskFragilityProfileDistribution extends PolicyFragility{
    private Long count;
  }

}
