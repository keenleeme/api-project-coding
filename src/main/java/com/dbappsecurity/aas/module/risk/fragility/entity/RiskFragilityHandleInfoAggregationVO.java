package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityHandleStatusConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 脆弱性风险处理信息聚合展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityHandleInfoAggregationVO.java
 * @createTime 2022/12/13 15:20:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityHandleInfoAggregationVO implements Serializable {

  private static final long serialVersionUID = -8891270064227990233L;

  /**
   * 脆弱性风险当前处理状态
   */
  private RiskFragilityHandleStatusEnum riskFragilityCurrHandleStatus;

  /**
   * 脆弱性风险当前处理状态名称
   */
  @JsonSerialize(converter = RiskFragilityHandleStatusConverter.class)
  private RiskFragilityHandleStatusEnum riskFragilityCurrHandleStatusName;

  /**
   * 脆弱性风险当前处理状态数量
   */
  private Long riskFragilityCurrHandleStatusNum;

  /**
   * 脆弱性风险当前处理状态占比
   */
  private BigDecimal riskFragilityCurrHandleStatusRate;

}
