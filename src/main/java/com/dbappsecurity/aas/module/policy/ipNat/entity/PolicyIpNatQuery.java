package com.dbappsecurity.aas.module.policy.ipNat.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import com.dbappsecurity.aas.common.Pages;
import jakarta.validation.Valid;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

/**
 *
 * ip nat 策略配置表分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2023/03/29 17:33:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyIpNatQuery {

  /**
   * ip nat 配置主键ID集合(英文逗号隔开)
   */
  @CommaList
  private String policyIpNatId;

  /**
   * XFF字段名称(左右模糊查询)
   */
  @LikeEscape
  private String policyIpNatXffKey;

  /**
   * ip nat 策略配置状态：enable 启用 disable 禁用(英文逗号隔开)
   */
  @CommaList
  private String policyIpNatStatus;

  /**
   * ip nat 策略配置来源：system系统内置 user用户添加(英文逗号隔开)
   */
  @CommaList
  private String policyIpNatSource;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
