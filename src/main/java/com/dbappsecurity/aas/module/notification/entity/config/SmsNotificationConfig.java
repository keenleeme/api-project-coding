package com.dbappsecurity.aas.module.notification.entity.config;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 短信通知规则配置
 *
 * @author spike.wang
 * @ClassName SmsActionConfig.java
 * @createTime 2022/7/13 15:30:00
 */
@Data
@Accessors(chain = true)
public class SmsNotificationConfig implements Serializable {

  /**
   * 短信发送到人
   */
  private String smsTo;

  /**
   * 短信模板
   */
  private String smsTemplate;

}
