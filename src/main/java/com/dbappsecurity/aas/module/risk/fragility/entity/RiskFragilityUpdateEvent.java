package com.dbappsecurity.aas.module.risk.fragility.entity;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 脆弱性风险更新事件
 *
 * @author stream.shen
 * @ClassName RiskFragilityUpdateEvent.java
 * @createTime 2025/12/12 14:08:00
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RiskFragilityUpdateEvent {


  /**
   * 脆弱性风险主键ID
   */
  private List<String> riskFragilityIds;

}
