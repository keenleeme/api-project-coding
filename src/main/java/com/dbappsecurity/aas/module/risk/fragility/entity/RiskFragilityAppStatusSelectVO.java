package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 脆弱性风险应用状态下拉选择器展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityAppStatusSelectVO.java
 * @createTime 2023/12/25 15:31:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityAppStatusSelectVO implements Serializable {

  private static final long serialVersionUID = 821581870217453005L;

  /**
   * 应用状态枚举
   */
  private ResStatusEnum appStatus;

  /**
   * 应用状态数量
   */
  private Long appStatusNum;

}
