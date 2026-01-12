package com.dbappsecurity.aas.module.risk.behavior.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author stream.shen
 * @ClassName RiskBehaviorHandleLogVO.java
 * @createTime 2023/2/21 19:25:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class RiskBehaviorHandleLogVO extends RiskBehaviorHandleLog {

  /**
   * 行为风险支持用户名称
   */
  private String riskBehaviorHandleUserName;

}
