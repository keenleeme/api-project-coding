package com.dbappsecurity.aas.module.aidsc.delivery;

import cn.hutool.core.map.MapUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Aidsc审计日志外送执行器
 *
 * @author stream.shen
 * @ClassName AidscAuditLogDeliverer.java
 * @createTime 2024/7/4 14:06:00
 */
@Slf4j
@Component
public class AidscAuditLogDeliverer extends AidscLogDeliverer<AuditLogEvent> {
  protected AidscAuditLogDeliverer(
      SystemConfigService systemConfigService,
      AppConfig appConfig) {
    super(systemConfigService, appConfig.getAidsc().getAuditLogDelivery());
  }

  @Override
  protected boolean isEnableDelivery(AuditLogEvent logEvent) {
    //过滤非敏感的审计日志
    return super.isEnableDelivery(logEvent);
        /*&& MapUtil.isNotEmpty(logEvent.getDataTagLevel());*/
  }

  @Override
  public LogEvent4Aidsc<AuditLogEvent> buildAbstractLogEvent4Aidsc(AuditLogEvent logEvent) {
    return new AuditLogEvent4Aidsc(logEvent);
  }

  @Override
  public String getLogName() {
    return "Aidsc审计日志外送者";
  }
}
