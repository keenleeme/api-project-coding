package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 脆弱性风险关联的告警信息
 *
 * @author zhen.li
 * @ClassName RiskFragilityAlarmLogVO.java
 * @createTime 2024/5/10 10:05:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class RiskFragilityAlarmLogVO extends AlarmLog {

  @Serial
  private static final long serialVersionUID = 5409618103789780935L;

  /**
   * 脆弱性策略处置建议
   */
  private String policyFragilityHandleProposal;

  /**
   * 脆弱性策略可被利用方式
   */
  private String policyFragilityUsableWay;

  /**
   * 策略类型
   * @see com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum
   */
  private String policyFragilityRiskType;

  /**
   * 数据标签名称同主键ID映射
   */
  @JsonProperty("dataTagNameIdRelation")
  private String dataTagNameIdRelationStr;

}
