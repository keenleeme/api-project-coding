package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.converter.RiskFragilityPolicyLevelConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 风险严重等级视图类
 *
 * @author zhen.li
 * @ClassName RiskServerityLevelVO.java
 * @createTime 2023/2/13 14:18:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskSeverityLevelVO implements Serializable {

  private static final long serialVersionUID = -8469225893755752527L;

  /**
   * 风险严重等级级别
   */
  private Integer riskSeverityLevel;

  /**
   * 风险严重等级名称
   */
  @JsonSerialize(converter = RiskFragilityPolicyLevelConverter.class)
  private RiskPolicyLevelEnum riskSeverityLevelName;

  /**
   * 风险严重等级数量
   */
  private Long riskSeverityLevelNum;

}
