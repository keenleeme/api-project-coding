package com.dbappsecurity.aas.module.engine;

import cn.hutool.core.util.ObjectUtil;
import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 流量接收配置类
 *
 * @author spike.wang
 * @ClassName TrafficReceivingConfig.java
 * @createTime 2022/11/29 17:13:00
 */
@Data
@Accessors(chain = true)
public class TrafficReceivingConfig implements Serializable {

  /**
   * 当前配置类归属的系统配置组
   */
  public static final String SYSTEM_CONFIG_GROUP = "trafficReceiving";

  /**
   * 镜像流量接收是否启用
   */
  @SystemConfigField(group = SYSTEM_CONFIG_GROUP, key = "flowMirroringEnable")
  private Integer flowMirroringEnable;

  /**
   * agent流量接收是否启用
   */
  @SystemConfigField(group = SYSTEM_CONFIG_GROUP, key = "agentReceivingEnable")
  private Integer agentReceivingEnable;

  /**
   * 日志审计对接是否启用
   */
  @SystemConfigField(group = SYSTEM_CONFIG_GROUP, key = "logDockingEnable")
  private Integer logDockingEnable;

  public String getLogDockingEnable2TrueFalse() {
    return ObjectUtil.equal(this.logDockingEnable, 0) ? "false" : "true";
  }
}
