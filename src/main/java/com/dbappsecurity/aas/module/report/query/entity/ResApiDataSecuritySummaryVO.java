package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API数据安全运营综合统计展示类
 *
 * @author zhen.li
 * @ClassName ResApiDataSecuritySummary.java
 * @createTime 2023/3/13 11:13:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResApiDataSecuritySummaryVO implements Serializable {

  private static final long serialVersionUID = 2315267756226572424L;

  /**
   * 开始时间戳
   */
  private Long startTime;

  /**
   * 结束时间戳
   */
  private Long endTime;

  /**
   * 活跃应用数量
   */
  private Long activeAppNum;

  /**
   * 活跃API数量
   */
  private Long activeApiNum;

  /**
   * 活跃账号数量
   */
  private Long activeAccountNum;

  /**
   * 脆弱性风险数
   */
  private Long fragilityRiskNum;

  /**
   * 脆弱性风险等级数
   */
  private RiskLevel fragilityRiskLevels;

  /**
   * 行为风险数
   */
  private Long behaviorRiskNum;

  /**
   * 行为风险等级数
   */
  private RiskLevel behaviorRiskLevels;

  public void setFragilityRiskLevels(List<RiskPolicyDistributionVO> list) {
    this.fragilityRiskLevels = converter(list);
  }

  public void setBehaviorRiskLevels(List<RiskPolicyDistributionVO> list) {
    this.behaviorRiskLevels = converter(list);
  }

  /**
   * 将List集合转成Map集合，填充、排序
   *
   * @param list 风险等级集合
   *
   * @return java.util.Map<java.lang.Integer, java.lang.Long>
   *
   * @author zhen.li
   * @date 2023/3/16 19:51
   */
  private RiskLevel converter(List<RiskPolicyDistributionVO> list) {
    RiskLevel riskLevels = new RiskLevel();
    riskLevels.setHigh(0L);
    riskLevels.setMiddle(0L);
    riskLevels.setLow(0L);
    for (RiskPolicyDistributionVO vo : list) {
      if (vo.getRiskPolicyLevelName().equals(RiskPolicyLevelEnum.HIGH)) {
        riskLevels.setHigh(vo.getRiskPolicyNum());
      }
      if (vo.getRiskPolicyLevelName().equals(RiskPolicyLevelEnum.MIDDLE)) {
        riskLevels.setMiddle(vo.getRiskPolicyNum());
      }
      if (vo.getRiskPolicyLevelName().equals(RiskPolicyLevelEnum.LOW)) {
        riskLevels.setLow(vo.getRiskPolicyNum());
      }
    }

    return riskLevels;
  }

  @Data
  private static class RiskLevel {

    /**
     * 高危
     */
    private Long high;

    /**
     * 中危
     */
    private Long middle;

    /**
     * 低危
     */
    private Long low;

  }

}
