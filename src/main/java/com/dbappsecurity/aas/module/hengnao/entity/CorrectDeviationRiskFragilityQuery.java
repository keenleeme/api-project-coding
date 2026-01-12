package com.dbappsecurity.aas.module.hengnao.entity;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 风险行为纠偏表分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2024/04/09 10:01:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class CorrectDeviationRiskFragilityQuery {

  /**
   * 恒脑驾驶舱页面列表查询tab页标识枚举
   */
  @NotNull(message = "恒脑驾驶舱页面列表查询tab页标识枚举不能为空")
  private HengnaoQueryTabCodeEnum hengnaoQueryTabCode;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
