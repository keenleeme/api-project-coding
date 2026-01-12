package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 行为风险表 详情返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2022/12/22 13:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorDetailVO extends RiskBehavior {

  /**
   * 审计日志主键ID
   */
  private String auditIdAll;

  /**
   * 告警检测快照
   */
  private String alarmMatchText;

  /**
   * 行为风险策略名称
   */
  private String policyBehaviorName;

  /**
   * 行为风险策略严重等级
   */
  private RiskPolicyLevelEnum policyBehaviorLevel;

  /**
   * 行为风险触发策略次数(告警日志数量)
   */
  private Long bodyTriggerNum;

  /**
   * 行为风险涉及操作日志数量(审计日志数量)
   */
  private Long involveAlarmNum;

  /**
   * 行为风险数据标签名称
   */
  private String dataTagName;

  /**
   * 行为风险今日数据标签去重数据量
   */
  private Long dataTagValueDistinctNum;

  /**
   * 行为风险涉及api数量
   */
  private Long apiDistinctNum;

  /**
   * 风险策略类型
   * @see com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyBehaviorRiskTypeEnum
   */
  private String policyBehaviorRiskType;

}
