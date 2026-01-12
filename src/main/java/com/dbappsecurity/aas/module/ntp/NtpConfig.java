package com.dbappsecurity.aas.module.ntp;

import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.io.Serializable;
import lombok.Data;

/**
 * NTP配置信息
 *
 * @author spike.wang
 * @ClassName NtpConfig.java
 * @createTime 2022/6/7 16:17:00
 */
@Data
public class NtpConfig implements Serializable {

  /**
   * NTP配置组
   */
  private static final String NTP_CONFIG_GROUP = "ntp";


  /**
   * NTP服务器地址
   */
  @CommaList
  @SystemConfigField(group = NTP_CONFIG_GROUP, key = "server")
  private String ntpServer;

  /**
   * NTP是否自动同步
   */
  @SystemConfigField(group = NTP_CONFIG_GROUP, key = "autoSync")
  private Boolean ntpAutoSync;


}
