package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.Valid;
import java.io.Serializable;

/**
 * 脆弱性策略查询条件类
 *
 * @author zhen.li
 * @ClassName PolicyFragilityQuery.java
 * @createTime 2022/12/14 9:27:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyFragilityQuery implements Serializable {

  private static final long serialVersionUID = -6279624660490449428L;

  /**
   * 脆弱性策略主键ID
   */
  @CommaList
  private String policyFragilityId;


  /**
   * 脆弱性策略名称
   */
  private String policyFragilityName;

  /**
   * 脆弱性策略启用状态 disable 禁用，enable 启用
   */
  @CommaList
  private String policyFragilityStatus;

  /**
   * 脆弱性策略严重等级 1-低 2-中 3-高
   */
  @CommaList
  private String policyFragilityLevel;

  /**
   * 脆弱性策略来源
   */
  private String policyFragilitySource;

  /**
   * 分页查询数据
   */
  @Valid
  @JsonUnwrapped
  private Pages<RiskFragilityVO> pages;

  /**
   * 策略类型
   * @see com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum
   */
  private String policyFragilityRiskType;

}
