package com.dbappsecurity.aas.module.risk.fragility.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 脆弱性风险影响面评估柱状图展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityImpactAssessmentBarVO.java
 * @createTime 2022/12/30 11:04:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityImpactAssessmentBarVO implements Serializable {

  private static final long serialVersionUID = 5530794600836509546L;

  private Integer index;

  /**
   * 数据量分段
   */
  private String numSegment;

  /**
   * 脆弱性API数量
   */
  private Long fragilityResApiNum;

  /**
   * 脆弱性API数量占比
   */
  private BigDecimal fragilityResApiRate;

  /**
   * 当前API所在位置
   */
  private String currentResApiLocation;

  /**
   * 总结等级
   */
  private String summaryLevel;

}
