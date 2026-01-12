package com.dbappsecurity.aas.config;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 通知发送相关配置
 *
 * @author spike.wang
 * @ClassName NotificationConfig.java
 * @createTime 2022/7/14 16:14:00
 */
@Data
public class NotificationConfig {

  /**
   * 通知发送每秒最多扫描次数（防止出现意外时频繁扫描导致失控）
   */
  private BigDecimal scanMaxQps;


}
