package com.dbappsecurity.aas.module.system.filterRule.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 过滤规则 页面展示对象
 *
 * @author zhen.li
 * @ClassName FilterRuleVO.java
 * @createTime 2022/9/2 10:19:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class FilterRuleVO extends FilterRule {

  private static final long serialVersionUID = 7064087961849750581L;

  /**
   * 过滤规则配置信息 用于列表展示
   */
  private String filterRuleConfigView;

}
