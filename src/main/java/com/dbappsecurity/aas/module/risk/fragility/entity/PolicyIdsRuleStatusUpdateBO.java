package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @Classname :  PolicyIdsRuleStatusUpdateBO
 * @Date :2023/7/4 14:35
 * @Created by   : lion.li
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyIdsRuleStatusUpdateBO implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * ids规则Id
   */
  @NotBlank(message = "ids规则ID不能为空")
  @CommaList
  private String idsRuleId;

  /**
   * 状态 disable 禁用，enable 启用
   */
  @NotBlank(message = "ids规则状态不能为空")
  private String idsRuleStatus;

  /**
   * 脆弱性风险策略ID
   */
  @NotBlank(message = "脆弱性风险策略ID不能为空")
  private String policyFragilityId;

}
