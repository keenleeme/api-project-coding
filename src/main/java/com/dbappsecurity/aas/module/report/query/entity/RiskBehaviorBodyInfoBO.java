package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorBodyClassEnum;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险主体信息展示类
 *
 * @author zhen.li
 * @ClassName RiskBehaviorBodyInfoVO.java
 * @createTime 2023/3/14 18:52:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorBodyInfoBO implements Serializable {

  private static final long serialVersionUID = 455337129993764220L;

  /**
   * 行为风险触发主体信息
   */
  private String riskBehaviorBodyInfo;

  /**
   * 行为风险触发主体类别 ip IP，account 账号
   */
  private RiskBehaviorBodyClassEnum riskBehaviorBodyClass;

  /**
   * 风险策略数量
   */
  private Long riskBehaviorPolicyNum;

}
