package com.dbappsecurity.aas.module.notification.send.sms;

import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.config.SmsConfig;
import com.dbappsecurity.aas.module.notification.send.DisableSendException;
import com.dbappsecurity.aas.module.notification.service.NotificationConfigService;
import java.io.IOException;
import java.sql.SQLException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 短信发送
 *
 * @author stream.shen
 * @ClassName SmsSender.java
 * @createTime 2022/7/14 14:45:00
 */
@Slf4j
@Data
@Component
public class SmsSender {

  private static final String HTTP = "http";
  private static final String DB = "database";

  private final NotificationConfigService notificationConfigService;

  public SmsSender(NotificationConfigService notificationConfigService) {
    this.notificationConfigService = notificationConfigService;
  }

  public Object send(NotificationLog notificationLog) throws SQLException, ClassNotFoundException, IOException {
    SmsConfig smsConfig = this.notificationConfigService.getSmsConfig();
    return send(notificationLog, smsConfig);
  }

  public Object send(NotificationLog notificationLog, SmsConfig smsConfig)
      throws SQLException, ClassNotFoundException, IOException {
    if (smsConfig.getSmsEnable() == 0) {
      throw new DisableSendException("短信配置未开启，暂不发送");
    } else {
      switch (smsConfig.getSmsChannel()) {
        case HTTP: {
          return HttpSendSms.send(notificationLog, smsConfig);
        }
        case DB: {
          return DataBaseSendSms.executeSql(notificationLog, smsConfig);
        }
        default: {
          throw new IllegalArgumentException("未知短信发送渠道:" + smsConfig.getSmsChannel() + "。短信发送失败。");
        }
      }
    }
  }
}
