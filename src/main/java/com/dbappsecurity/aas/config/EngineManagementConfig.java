package com.dbappsecurity.aas.config;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 引擎管理相关配置
 *
 * @author spike.wang
 * @ClassName EngineManagementConfig.java
 * @createTime 2022/11/29 19:26:00
 */
@Data
@Accessors(chain = true)
public class EngineManagementConfig {

  /**
   * eng_run配置文件路径
   */
  private String engRunConfigFile;

  /**
   * 引擎重启命令
   */
  private String engineRestartCmd;

  /**
   * 镜像流量配置key
   */
  private String flowMirroringKey;

  /**
   * agent流量配置key
   */
  private String agentReceivingKey;

  /**
   * 是否接收第三日志key
   */
  private String logDockingKey;
}
