package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.UserAuthAssetQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产基本情况分析-应用清单风险API列表查询类
 *
 * @author stream.shen
 * @ClassName ResAppRiskAppQuery.java
 * @createTime 2023/3/17 11:39:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAppRiskAppQuery extends UserAuthAssetQuery {

  /**
   * API生命周期(英文逗号间隔)
   */
  @NotNull(message = "API生命周期不能为null")
  @CommaList
  private String appLifeCycle;

  @Valid
  @JsonUnwrapped
  private Pages pages;
}
