package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 脆弱性风险处理业务类
 *
 * @author zhen.li
 * @ClassName RiskFragilityHandleBO.java
 * @createTime 2022/12/16 9:45:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityHandleBO implements Serializable {

  private static final long serialVersionUID = 6410187922490730450L;

  /**
   * 脆弱性风险主键ID
   */
  @NotBlank(message = "脆弱性风险主键ID不能为空")
  private String riskFragilityId;

  /**
   * 脆弱性风险当前处理状态 unhandled 未处理，excluded 已排除，confirmed 已确认，issued 已下发，verifiable 可验证，repaired 已修复
   */
  @NotNull(message = "脆弱性风险当前处理状态不能为空")
  private RiskFragilityHandleStatusEnum riskFragilityCurrHandleStatus;

  /**
   * 脆弱性风险当前处理备注说明
   */
  private String riskFragilityCurrHandleComment;

  /**
   * 是否不再告警 0 否 1 是 当处理状态为 excluded 已排除时，才可以选择是否不再告警
   *
   */
  private Integer isNoMoreAlarm;

  /**
   * 处理用户ID
   */
  @NotBlank(message = "处理用户ID不能为空")
  private String handleUserId;

}
