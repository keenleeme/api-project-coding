package com.dbappsecurity.aas.module.hengnao.entity.riskbehavior;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑行为风险分析结果类
 *
 * @author zhen.li
 * @ClassName HengnaoRiskBehaviorAnalysisResult.java
 * @createTime 2024/10/22 19:51:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class HengnaoRiskBehaviorAnalysisResult {

  /**
   * 行为风险ID
   */
  private String riskBehaviorId;

  /**
   * 研判结论 误报、真实、无法判断
   */
  private String analysis_conclusion;

  /**
   * 研判理由
   */
  private String analysis_reason;

  /**
   * 来源审计日志ID
   */
  private List<String> other_risk_req_id;

  /**
   * 额外风险研判结论
   */
  private String other_risk;

  /**
   * 额外风险研判理由
   */
  private String other_risk_reason;

}
