package com.dbappsecurity.aas.module.notification.entity.config;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import lombok.Data;

/**
 * 通知清理配置
 *
 * @author spike.wang
 * @ClassName NotificationCleanupConfig.java
 * @createTime 2022/7/14 16:37:00
 */
@Data
public class NotificationCleanupConfig {

  private static final String CONFIG_GROUP = "notificationCleanup";

  /**
   * 排队中的通知日志最多保留条数（0代表不限制）
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "queuingMaxCount")
  private Long queuingMaxCount;

  /**
   * 处理过的日志最多保留条数（0代表不限制）
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "processedMaxCount")
  private Long processedMaxCount;

}
