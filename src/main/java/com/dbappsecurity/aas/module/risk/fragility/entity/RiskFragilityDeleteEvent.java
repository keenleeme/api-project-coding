package com.dbappsecurity.aas.module.risk.fragility.entity;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 脆弱性风险删除事件
 *
 * @author stream.shen
 * @ClassName RiskFragilityDeleteEvent.java
 * @createTime 2025/11/6 10:52:00
 */
@Data
@Accessors(chain = true)
public class RiskFragilityDeleteEvent {

  /**
   * 脆弱性风险策略主键ID集合
   */
  private List<String> riskFragilityIdList;

}
