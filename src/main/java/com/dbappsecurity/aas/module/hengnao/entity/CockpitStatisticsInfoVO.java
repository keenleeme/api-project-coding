package com.dbappsecurity.aas.module.hengnao.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 驾驶舱统计信息展示类
 *
 * @author zhen.li
 * @ClassName CockpitStatisticsInfoVO.java
 * @createTime 2024/4/1 11:05:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class CockpitStatisticsInfoVO implements Serializable {

  /**
   * 已守护时间(毫秒级别时间戳)
   */
  private String guardedTime;

  /**
   * 审计日志数量
   */
  private Long auditLogNum;

  /**
   * 审计API数量
   */
  private Long auditApiNum;

  /**
   * 审计API数量(AI已辅助研判)
   */
  private Long auditApiAiJudgeNum;

  /**
   * 审计API数量(已确认)
   */
  private Long auditApiConfirmNum;

  /**
   * 审计API数量(已排除)
   */
  private Long auditApiExcludeNum;

  /**
   * 敏感API数量
   */
  private Long sensitiveApiNum;

  /**
   * 敏感API数量(AI已辅助研判)
   */
  private Long sensitiveApiAiJudgeNum;

  /**
   * 敏感API数量(已确认)
   */
  private Long sensitiveApiConfirmNum;

  /**
   * 敏感API数量(已排除)
   */
  private Long sensitiveApiExcludeNum;

  /**
   * 脆弱性风险数量
   */
  private Long riskFragilityNum;

  /**
   * 脆弱性风险数量(AI已辅助研判)
   */
  private Long riskFragilityAiJudgeNum;

  /**
   * 脆弱性风险数量(已确认)
   */
  private Long riskFragilityConfirmNum;

  /**
   * 脆弱性风险数量(已排除)
   */
  private Long riskFragilityExcludeNum;

}
