package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;


/**
 * 行为风险表 业务bean对象
 *
 * @author stream.shen
 * @createTime 2022/12/22 13:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RiskBehaviorBO extends RiskBehavior {

  /**
   * 行为风险处置状态：unhandled未处理，excluded已排除，confirmed已确认
   */
  @NotNull(message = "行为风险处理状态不能为空", groups = {BatchEditGroup.class})
  private RiskBehaviorHandleStatusEnum riskBehaviorHandleStatus;

  /**
   * 行为风险处置账号主键ID
   */
  @NotNull(message = "行为风险处理账号主键ID不能为空", groups = {BatchEditGroup.class})
  private String riskBehaviorHandleUserId;

  /**
   * 行为风险处置备注
   */
  private String riskBehaviorHandleComment;


  /**
   * 行为风险处置是否不再告警：0 否 1是
   */
  private YesNoEnum riskBehaviorIsNotAlarm;


}
