package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.module.system.filterRule.entity.enums.FilterRuleClassEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 过滤规则表结构对象
 *
 * @author zhen.li
 * @createTime 2022/09/02 09:37:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AllFilterRulesVO implements Serializable {

  private static final long serialVersionUID = -8640122095018921694L;

  /**
   * 过滤规则ID
   */
  private String filterRuleId;

  /**
   * 过滤规则名称
   */
  private String filterRuleName;

  /**
   * 过滤规则备注说明
   */
  private String filterRuleComment;

  /**
   * 过滤规则状态：1启用，0禁用
   */
  private String filterRuleStatus;

  /**
   * 过滤规则生效的应用层协议
   */
  private String protoApp;

  /**
   * 过滤规则分类：black黑名单，white白名单
   */
  private FilterRuleClassEnum filterRuleClass;

  /**
   * 过滤规则配置信息，JSON数组，数组中每个对象根据过滤方式不同而有不同的结构
   */
  private String filterRuleConfig;

  /**
   * 过滤规则配置信息的条件关系表达式
   */
  private String filterRuleConfigExpression;

  /**
   * 过滤规则来源：system系统内置，user用户添加
   */
  private SourceEnum filterRuleSource;

  /**
   * 创建时间
   */
  private LocalDateTime createTime;

  /**
   * 更新时间
   */
  private LocalDateTime updateTime;

  /**
   * 是否被删除，0未被删除，1已被删除
   */
  @JsonIgnore
  private Integer deleted;

}
