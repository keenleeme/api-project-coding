package com.dbappsecurity.aas.module.system.filterRule.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 过滤规则 业务Bean对象
 *
 * @author zhen.li
 * @ClassName FilterRuleVO.java
 * @createTime 2022/9/2 10:19:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class FilterRuleBO extends FilterRule {

  private static final long serialVersionUID = 7064087961849750581L;

  /**
   * 是否清理历史数据标识
   * 0: 不清理历史数据
   * 1: 清理历史数据
   */
  private Integer clearHistoryData;

}
