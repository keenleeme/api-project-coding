package com.dbappsecurity.aas.module.system.filterRule.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.DataEyeRuleTypeEnum;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

import jakarta.validation.Valid;
import java.io.Serializable;

/**
 * 过滤规则 分页查询条件bean对象
 *
 * @author zhen.li
 * @ClassName FilterRuleQuery.java
 * @createTime 2022/9/2 9:54:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class FilterRuleQuery implements Serializable {

  private static final long serialVersionUID = 4175788352145733666L;

  /**
   * 过滤规则ID(英文逗号隔开)
   */
  @CommaList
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
   * 过滤规则状态
   */
  @CommaList
  private String filterRuleStatus;

  /**
   * 应用层协议(英文逗号隔开)
   */
  @CommaList
  private String protoApp;

  /**
   * 过滤规则分类
   */
  private String filterRuleClass;

  /**
   * 过滤规则来源
   */
  private String filterRuleSource;

  /**
   * 过滤规则类型：aas，dataEye
   */
  private DataEyeRuleTypeEnum filterRuleType;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
