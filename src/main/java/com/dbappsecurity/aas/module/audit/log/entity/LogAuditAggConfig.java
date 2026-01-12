package com.dbappsecurity.aas.module.audit.log.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 审计日志聚合数据配置
 *
 * @author zhen.li
 * @ClassName LogAuditAggConfig.java
 * @createTime 2023/10/13 10:36:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class LogAuditAggConfig implements Serializable {

  private static final long serialVersionUID = -8869757845658118188L;

  public static final String CONFIG_GROUP = "logAuditAgg";

  /**
   * 审计日志聚合数据功能是否启用
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "logAuditAggEnable")
  private String logAuditAggEnable;

  /**
   * 审计日志聚合数据初始化是否启用配置
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "logAuditAggInitEnable")
  private String logAuditAggInitEnable;

  /**
   * 审计日志聚合数据初始化开始时间
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "logAuditAggInitStartTime")
  private String logAuditAggInitStartTime;

  /**
   * 审计日志聚合数据初始化结束时间
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "logAuditAggInitEndTime")
  private String logAuditAggInitEndTime;

}
