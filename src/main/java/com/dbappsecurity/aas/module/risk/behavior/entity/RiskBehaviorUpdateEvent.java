package com.dbappsecurity.aas.module.risk.behavior.entity;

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
public class RiskBehaviorUpdateEvent {


  /**
   * 行为风险主键ID
   */
  private List<String> riskBehaviorIds;

}
