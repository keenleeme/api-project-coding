package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskBehaviorHandleStatusConverter;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险处置状态分布视图类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorHandleStatusDistributionVO.java
 * @createTime 2023/2/17 15:27:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)

public class RiskBehaviorHandleStatusDistributionVO implements Serializable {

  /**
   * 行为风险处置状态：unhandled未处理，excluded已排除，confirmed已确认
   */
  private RiskBehaviorHandleStatusEnum riskBehaviorHandleStatus;

  /**
   * 行为风险处置状态：unhandled未处理，excluded已排除，confirmed已确认
   */
  @JsonSerialize(converter = RiskBehaviorHandleStatusConverter.class)
  private RiskBehaviorHandleStatusEnum riskBehaviorHandleStatusName;

  /**
   * 行为风险处置状态数量
   */
  private Long riskBehaviorHandleNum;

}
