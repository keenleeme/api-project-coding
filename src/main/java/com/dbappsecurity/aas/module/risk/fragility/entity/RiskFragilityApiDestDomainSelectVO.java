package com.dbappsecurity.aas.module.risk.fragility.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 脆弱性风险部署域下拉选择器
 *
 * @author zhen.li
 * @ClassName RiskFragilityApiDestDomainSelectVO.java
 * @createTime 2022/12/13 17:09:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityApiDestDomainSelectVO implements Serializable {

  private static final long serialVersionUID = 3959942282680207505L;

  /**
   * 部署域
   */
  private String apiDestDomain;

  /**
   * 部署域名称
   */
  private String apiDestDomainName;

}
