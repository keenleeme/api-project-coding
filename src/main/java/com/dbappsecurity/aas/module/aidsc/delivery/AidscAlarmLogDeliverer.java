package com.dbappsecurity.aas.module.aidsc.delivery;

import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Aidsc告警日志外送执行器
 *
 * @author stream.shen
 * @ClassName AidscAlarmLogDeliverer.java
 * @createTime 2024/7/4 14:06:00
 */
@Slf4j
@Component
public class AidscAlarmLogDeliverer extends AidscLogDeliverer<AlarmLogEvent> {
  protected AidscAlarmLogDeliverer(
      SystemConfigService systemConfigService,
      AppConfig appConfig) {
    super(systemConfigService, appConfig.getAidsc().getAlarmLogDelivery());
  }

  @Override
  public LogEvent4Aidsc<AlarmLogEvent> buildAbstractLogEvent4Aidsc(AlarmLogEvent logEvent) {
    return new AlarmLogEvent4Aidsc(logEvent);
  }

  @Override
  public String getLogName() {
    return "Aidsc告警日志外送者";
  }
}
