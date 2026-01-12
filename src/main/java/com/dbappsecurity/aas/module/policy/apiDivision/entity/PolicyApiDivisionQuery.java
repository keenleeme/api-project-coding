package com.dbappsecurity.aas.module.policy.apiDivision.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * API划分策略表分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2022/12/20 14:18:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyApiDivisionQuery {

  /**
   * API划分策略名称
   */
  private String policyApiDivisionName;

  /**
   * API划分策略状态：enable启用 disable禁用 (英文逗号间隔)
   */
  @CommaList
  private String policyApiDivisionStatus;

  /**
   * API划分策略来源：system系统内置，user用户创建 (英文逗号间隔)
   */
  @CommaList
  private String policyApiDivisionSource;

  /**
   * API划分策略说明(左右模糊查询)
   */
  @LikeEscape
  private String policyApiDivisionComment;

  /**
   * API划分策略类型
   */
  private String policyApiDivisionType;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
