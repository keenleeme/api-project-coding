package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产风险情况分析-脆弱性清单(API)分页查询类
 *
 * @author stream.shen
 * @ClassName ResAppApiRiskPolicyQuery.java
 * @createTime 2023/3/17 11:36:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAppApiRiskPolicyQuery {

  /**
   * 应用主键ID(英文逗号间隔)
   */
  @NotNull(message = "应用主键ID不能为null")
  @CommaList
  private String appId;

  @Valid
  @JsonUnwrapped
  private Pages pages;
}
