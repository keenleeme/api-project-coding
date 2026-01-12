package com.dbappsecurity.aas.module.aidsc.delivery;

import com.dbappsecurity.aas.module.log.streaming.LogConsumerOrderTag;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAlarmLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAuditLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Aidsc日志外发收集器
 *
 * @author stream.shen
 * @ClassName AidscLogDelivery.java
 * @createTime 2024/7/4 11:34:00
 */
@Slf4j
@Component
@LogTopicType({"log.audit.enriched", "log.alarm.enriched"})
@Order(LogConsumerOrderTag.AIDSC_LOG_DELIVERY)
public class AidscLogCollector implements IAuditLogConsumer, IAlarmLogConsumer {

  private final AidscAuditLogDeliverer aidscAuditLogDeliverer;

  private final AidscAlarmLogDeliverer aidscAlarmLogDeliverer;

  public AidscLogCollector(AidscAuditLogDeliverer aidscAuditLogDeliverer, AidscAlarmLogDeliverer aidscAlarmLogDeliverer) {
    this.aidscAuditLogDeliverer = aidscAuditLogDeliverer;
    this.aidscAlarmLogDeliverer = aidscAlarmLogDeliverer;
  }

  @Override
  public void acceptAlarmLog(AlarmLogEvent alarmLogEvent) {
    aidscAlarmLogDeliverer.delivery(alarmLogEvent);
  }

  @Override
  public void acceptAuditLog(AuditLogEvent auditLogEvent) {
    aidscAuditLogDeliverer.delivery(auditLogEvent);
  }

}
