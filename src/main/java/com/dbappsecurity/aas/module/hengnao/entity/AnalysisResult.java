package com.dbappsecurity.aas.module.hengnao.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 解读脆弱性分析结果类
 *
 * @author zhen.li
 * @ClassName AnalysisResult.java
 * @createTime 2024/4/8 19:41:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AnalysisResult {

  /**
   * 研判信息汇总
   */
  private String result;

  /**
   * 风险研判处置建议
   */
  private String advisor;

  /**
   * 风险等级 0：未知 1：正常 2：恶意
   */
  private Integer riskLevel;

  /**
   * 攻击研判
   */
  private AttackJudge attackJudge;

  /**
   * 攻击载荷分析
   */
  private PayloadAnalyze payloadAnalyze;

  /**
   * 攻击意图研判
   */
  private IntentJudge intentJudge;

  /**
   * 攻击成功研判
   */
  private SuccessJudge successJudge;

  @Data
  public static class AttackJudge {

    /**
     * 是否恶意 0：未知 1：正常 2：恶意
     */
    private Integer isMalicious;

    /**
     * 攻击类型
     */
    private String attackType;

  }

  @Data
  public static class PayloadAnalyze {

    /**
     * 攻击载荷
     */
    private String payload;

    /**
     * 攻击载荷解读信息
     */
    private String analyze;

  }

  @Data
  public static class IntentJudge {

    /**
     * 攻击意图
     * <p>正常业务 扫面探测 真实攻击</p>
     */
    private String attackIntent;
  }

  @Data
  public static class SuccessJudge {

    /**
     * 是否攻击成功
     * <p>0：成功 1：失败 2：未知</p>
     */
    private Integer isSuccess;

  }

}
