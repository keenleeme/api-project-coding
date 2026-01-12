package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 脆弱性风险策略状态更新业务类
 *
 * @author zhen.li
 * @ClassName PolicyFragilityStatusUpdateBO.java
 * @createTime 2022/12/14 14:44:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyFragilityStatusUpdateBO implements Serializable {

  private static final long serialVersionUID = -721954844533895627L;

  /**
   * 脆弱性风险策略ID
   */
  @NotBlank(message = "脆弱性风险策略ID不能为空")
  @CommaList
  private String policyFragilityId;

  /**
   * 脆弱性策略状态 disable 禁用，enable 启用
   */
  @NotBlank(message = "脆弱性策略状态不能为空")
  private String policyFragilityStatus;

}
