package com.dbappsecurity.aas.module.risk.fragility.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 脆弱性风险数据标签下拉选择器
 *
 * @author zhen.li
 * @ClassName RiskFragilityDataTagNameSelectVO.java
 * @createTime 2022/12/13 16:33:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityDataTagNameSelectVO implements Serializable {

  private static final long serialVersionUID = -6422413183725356627L;

  /**
   * 数据标签名称
   */
  private String dataTagName;

  /**
   * 数据标签名称值
   */
  private String dataTagNameValue;

}
