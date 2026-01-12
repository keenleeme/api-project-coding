package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险访问账号分布(行为风险清单)视图类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorAppDistributionVO.java
 * @createTime 2022/12/27 20:59:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorAccountDistributionVO implements Serializable {

  /**
   * 行为风险账号名称
   */
  private String riskBehaviorAccountName;

  /**
   * 账号主键ID
   */
  private String accountId;

  /**
   * 应用端口
   */
  private Integer dport;

  /**
   * 应用IP
   */
  private String dip;

  /**
   * 行为风险账号数量
   */
  private Long riskBehaviorAccountNum;

  /**
   * 部门名称
   */
  private String departmentName;

  /**
   * 应用主键ID
   */
  private String appId;

}
