package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.io.Serializable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API脆弱性清单查询条件
 *
 * @author zhen.li
 * @ClassName ResApiRiskPolicyQuery.java
 * @createTime 2023/3/21 15:33:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResApiRiskPolicyQuery implements Serializable {

  private static final long serialVersionUID = 1177392637119546914L;

  /**
   * API资源ID
   */
  @NotBlank(message = "应用主键ID不能为null")
  private String apiId;

  @Valid
  @JsonUnwrapped
  private Pages<ResApiRiskPolicyVO> pages;

}
