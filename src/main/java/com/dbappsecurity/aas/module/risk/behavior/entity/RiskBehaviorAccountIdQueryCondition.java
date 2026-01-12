package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIpPortQueryCondition;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 行为风险账号主键查询条件对象
 *
 * @author stream.shen
 * @ClassName RiskBehaviorAccountIdQuery
 * Condition.java
 * @createTime 2023/8/15 17:24:00
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RiskBehaviorAccountIdQueryCondition {

  /**
   * 账号字面量
   */
  private String accountName;

  /**
   * 应用Ip_Port
   */
  private List<AppIpPortQueryCondition> appIpPort;

}
