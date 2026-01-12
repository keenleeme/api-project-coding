package com.dbappsecurity.aas.module.hengnao.entity;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 敏感API纠偏表分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2024/04/09 16:01:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class CorrectDeviationSensitiveApiQuery {

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
