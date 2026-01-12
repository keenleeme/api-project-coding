package com.dbappsecurity.aas.module.risk.fragility.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 脆弱性策略展示类
 *
 * @author zhen.li
 * @ClassName PolicyFragilityVO.java
 * @createTime 2022/12/14 9:25:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyFragilityVO extends PolicyFragility {

  private static final long serialVersionUID = -205637433383714720L;

}
