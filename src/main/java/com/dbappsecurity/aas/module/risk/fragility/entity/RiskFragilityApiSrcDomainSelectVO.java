package com.dbappsecurity.aas.module.risk.fragility.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 脆弱性风险访问域下拉选择器
 *
 * @author zhen.li
 * @ClassName RiskFragilityApiSrcDomainSelectVO.java
 * @createTime 2022/12/13 17:09:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityApiSrcDomainSelectVO implements Serializable {

  private static final long serialVersionUID = 3959942282680207505L;

  /**
   * 访问域
   */
  private String apiSrcDomain;

  /**
   * 访问域名称
   */
  private String apiSrcDomainName;

}
