package com.dbappsecurity.aas.module.sensitive.shield.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

/**
 *
 * 敏感数据掩码表分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2024/10/10 15:54:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class SensitiveShieldQuery {


  /**
   * 敏感数据掩码名称(左右模糊)
   */
  private String sensitiveShieldName;

  /**
   * 敏感数据掩码状态：disable 禁用 enable 启用
   */
  private EnableStatusEnum sensitiveShieldStatus;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
