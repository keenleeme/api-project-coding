package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;

/**
 * 脆弱性风险策略业务类
 *
 * @author zhen.li
 * @ClassName PolicyFragilityBO.java
 * @createTime 2022/12/14 13:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyFragilityBO extends PolicyFragility {

  private static final long serialVersionUID = -4282855817161604952L;

  /**
   * 脆弱性风险策略ID
   */
  @NotBlank(message = "脆弱性风险策略ID不能为空", groups = {UpdateGroup.class})
  private String policyFragilityId;

  /**
   * 脆弱性风险策略名称
   */
  @NotBlank(message = "脆弱性风险策略名称不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  private String policyFragilityName;

  /**
   * 脆弱性风险策略通知方式
   */
  private String policyFragilityNotification;

  /**
   * 脆弱性风险策略检测规则配置信息
   */
  @NotBlank(message = "脆弱性风险策略检测规则配置信息不能为空", groups = {CreateGroup.class, UpdateGroup.class})
  private String policyFragilityCheckRule;

  /**
   * 禁用的ids规则id
   */
  private String ignoreIdsRuleId;
}
