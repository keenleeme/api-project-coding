package com.dbappsecurity.aas.module.api.type.mark.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

/**
 *
 * API类型打标规则分页查询条件bean对象
 *
 * @author stream.shen
 * @createTime 2024/01/11 10:47:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ApiTypeMarkRuleQuery {

  /**
   * API类型打标规则状态集合
   */
  @CommaList
  private String apiTypeMarkRuleStatus;

  /**
   * API类型打标规则名称(左右模糊查询)
   */
  private String apiTypeMarkRuleName;

  /**
   * API类型打标规则来源集合
   */
  @CommaList
  private String apiTypeMarkRuleSource;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
