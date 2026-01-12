package com.dbappsecurity.aas.module.system.filterRule.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产过滤规则配置信息业务类
 *
 * @author zhen.li
 * @ClassName FilterRuleForResourceBO.java
 * @createTime 2023/3/29 9:24:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class FilterRuleForResourceBO implements Serializable {

  private static final long serialVersionUID = 75739610563885226L;

  /**
   * 过滤规则ID
   */
  private String filterRuleId;

  /**
   * 过滤规则名称
   */
  private String filterRuleName;

  /**
   * 过滤规则分类：black黑名单，white白名单
   */
  private String filterRuleClass;

  /**
   * 过滤规则配置信息，JSON数组，数组中每个对象根据过滤方式不同而有不同的结构
   */
  private String filterRuleConfig;

  /**
   * 过滤规则配置信息的条件关系表达式
   */
  private String filterRuleConfigExpression;

  /**
   * 过滤规则生效的应用层协议
   */
  private String protoApp;

}
