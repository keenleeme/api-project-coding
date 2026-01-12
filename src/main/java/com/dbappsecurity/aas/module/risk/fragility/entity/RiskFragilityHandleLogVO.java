package com.dbappsecurity.aas.module.risk.fragility.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 脆弱性风险处置记录展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityHandleLogVO.java
 * @createTime 2022/12/8 16:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityHandleLogVO extends RiskFragilityHandleLog {

  private static final long serialVersionUID = 6747412993424225342L;

  /**
   * 处理用户名称
   */
  private String handleUserName;

}
