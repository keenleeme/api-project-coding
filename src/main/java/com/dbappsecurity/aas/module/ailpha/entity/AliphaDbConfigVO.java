package com.dbappsecurity.aas.module.ailpha.entity;

import com.dbappsecurity.aas.module.ailpha.config.AilphaDbConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * @Classname :  AliphaDbConfigVO
 * @Description : TODO
 * @Date :2023/7/14 9:52
 * @Created by   : lion.li
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class AliphaDbConfigVO extends AilphaDbConfig {
  /**
   * 告警日志kafka连接状态
   */
  private boolean ailphaAlarmKafkaAddressStatus;
  /**
   * 审计日志kafka连接状态
   */
  private boolean ailphaAuditKafkaAddressStatus;

  private String systemUUID;
}
