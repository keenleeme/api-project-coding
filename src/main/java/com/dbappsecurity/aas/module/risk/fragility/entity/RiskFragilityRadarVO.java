package com.dbappsecurity.aas.module.risk.fragility.entity;

import java.util.function.Function;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 脆弱性风险雷达图展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityRadarVO.java
 * @createTime 2022/12/16 11:17:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityRadarVO implements Serializable {

  private static final long serialVersionUID = 1879579988787709295L;

  /**
   * 雷达图分类名称
   */
  private String indicatorName;

  /**
   * 雷达图分类数量占比
   */
  private BigDecimal indicatorValue;

  public RiskFragilityRadarVO(String indicatorName, String apiId, Function<String, BigDecimal> function) {
    this.indicatorName = indicatorName;
    this.indicatorValue = function.apply(apiId);
  }
}
