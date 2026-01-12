package com.dbappsecurity.aas.module.audit.log.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import java.io.Serializable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 告警日志处理bean对象
 *
 * @author stream.shen
 * @ClassName AlarmLogProcessBO.java
 * @createTime 2022/5/5 15:46:00
 */
@Data
@Accessors(chain = true)
@ToString(callSuper = true)
public class AlarmLogProcessBO implements Serializable {

  /**
   * 告警日志ID，多个ID用逗号隔开
   */
  @CommaList
  @NotBlank(message = "告警日志ID(alarmLogId)不能为空或null")
  private String alarmLogId;

  /**
   * 处理状态
   * <p>枚举: 0,1
   * <p>枚举备注: 0未处理，1已处理
   * <p>{@link YesNoEnum}
   */
  @NotNull(message = "告警日志处理状态(alarmProcessState)不能为null")
  private YesNoEnum alarmProcessState;

  /**
   * 处理信息
   */
  private String alarmProcessRemark;


}
