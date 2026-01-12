package com.dbappsecurity.aas.module.report.query.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号清单展示类
 *
 * @author zhen.li
 * @ClassName ResAccountRiskVO.java
 * @createTime 2023/3/21 15:35:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountRiskVO implements Serializable {

  private static final long serialVersionUID = -7636764307343862186L;

  /**
   * 账号ID
   */
  private String accountId;

  /**
   * 账号名称
   */
  private String accountValue;

  /**
   * 组织架构名称
   */
  private String departmentName;

  /**
   * 风险策略数
   */
  private Long riskPolicyNum;

}
