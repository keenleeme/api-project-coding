package com.dbappsecurity.aas.module.log.delivery.main;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf.LogDeliveryInfTypeEnum;
import com.dbappsecurity.aas.module.log.delivery.main.config.LogDeliveryConfigCache;
import com.dbappsecurity.aas.module.log.delivery.main.config.LogDeliveryTaskInstance;
import com.dbappsecurity.aas.module.log.delivery.main.filter.LogAlarmDeliveryFilter;
import com.dbappsecurity.aas.module.log.delivery.main.filter.LogAuditDeliveryFilter;
import com.dbappsecurity.aas.module.log.delivery.main.send.KafkaDeliveryService;
import com.dbappsecurity.aas.module.log.delivery.main.send.SyslogDeliveryService;
import com.dbappsecurity.aas.module.log.streaming.LogConsumerOrderTag;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAlarmLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAuditLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 日志外送主入口
 *
 * @author spike.wang
 * @ClassName LogDeliveryMain.java
 * @createTime 2022/5/27 15:16:00
 */
@Slf4j
@Component
@LogTopicType({"log.audit.enriched", "log.alarm.enriched"})
@Order(LogConsumerOrderTag.LOG_DELIVERY)
public class LogDeliveryMain implements IAuditLogConsumer, IAlarmLogConsumer {

  private final LogAuditDeliveryFilter logAuditDeliveryFilter;

  private final LogAlarmDeliveryFilter logAlarmDeliveryFilter;

  private final LogDeliveryConfigCache logDeliveryConfigCache;


  private final KafkaDeliveryService kafkaDeliveryService;


  private final SyslogDeliveryService syslogDeliveryService;


  public LogDeliveryMain(
      LogAuditDeliveryFilter logAuditDeliveryFilter, LogAlarmDeliveryFilter logAlarmDeliveryFilter,
      LogDeliveryConfigCache logDeliveryConfigCache,
      KafkaDeliveryService kafkaDeliveryService,
      SyslogDeliveryService syslogDeliveryService) {
    this.logAuditDeliveryFilter = logAuditDeliveryFilter;
    this.logAlarmDeliveryFilter = logAlarmDeliveryFilter;
    this.logDeliveryConfigCache = logDeliveryConfigCache;
    this.kafkaDeliveryService = kafkaDeliveryService;
    this.syslogDeliveryService = syslogDeliveryService;
  }


  @Override
  public void acceptAlarmLog(AlarmLogEvent alarmLogEvent) {
    List<LogDeliveryTaskInstance> taskInstanceList = this.logDeliveryConfigCache.getTaskInstanceList();
    for (LogDeliveryTaskInstance taskInstance : taskInstanceList) {
      String logDeliveryLogType = taskInstance.getTask().getLogDeliveryLogType();
      if (!logDeliveryLogType.contains(alarmLogEvent.getLogType().getTypeCode())) {
        continue;
      }

      boolean matchFilter = this.logAlarmDeliveryFilter.matchFilter(alarmLogEvent, taskInstance.getLogDeliveryFilterDetail());
      if (matchFilter) {
        LogDeliveryInf interfaceConfig = taskInstance.getInterfaceConfig();
        String alarmLogDeliveryTemplate = interfaceConfig.getAlarmLogDeliveryTemplate();
        String alarmLogMessage;

        if (taskInstance.isUdp()) {
          alarmLogMessage = this.generateLogMessageTruncate(alarmLogEvent, alarmLogDeliveryTemplate);
        } else {
          alarmLogMessage = alarmLogEvent.replaceTemplate(alarmLogDeliveryTemplate);
        }

        sendLog(taskInstance, alarmLogMessage);
      }
    }
  }

  @Override
  public void acceptAuditLog(AuditLogEvent auditLogEvent) {
    List<LogDeliveryTaskInstance> taskInstanceList = this.logDeliveryConfigCache.getTaskInstanceList();
    for (LogDeliveryTaskInstance taskInstance : taskInstanceList) {
      String logDeliveryLogType = taskInstance.getTask().getLogDeliveryLogType();
      if (!logDeliveryLogType.contains(auditLogEvent.getLogType().getTypeCode())) {
        continue;
      }

      boolean matchFilter = this.logAuditDeliveryFilter.matchFilter(auditLogEvent, taskInstance.getLogDeliveryFilterDetail());
      if (matchFilter) {
        LogDeliveryInf interfaceConfig = taskInstance.getInterfaceConfig();
        String auditLogDeliveryTemplate = interfaceConfig.getAuditLogDeliveryTemplate();
        String auditLogMessage;

        if (taskInstance.isUdp()) {
          auditLogMessage = this.generateLogMessageTruncate(auditLogEvent, auditLogDeliveryTemplate);
        } else {
          auditLogMessage = auditLogEvent.replaceTemplate(auditLogDeliveryTemplate);
        }

        sendLog(taskInstance, auditLogMessage);
      }
    }
  }

  /**
   * 对于使用UDP协议发送的syslog数据部分字段进行截断 这里先在代码里硬编码，如果有需要改为配置文件可配置
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2024/5/29 9:40
   */
  private String generateLogMessageTruncate(AbstractLogEvent abstractLogEvent, String logDeliveryTemplate) {
    //TODO 将来日志外送模板配置修改，抛弃自定义报文格式，只能用JSON。字段名可以自定义，可选最大长度。届时此处直接用户自定义
    abstractLogEvent.setReqBody(CharSequenceUtil.sub(abstractLogEvent.getReqBody(), 0, 10000));
    abstractLogEvent.setRspBody(CharSequenceUtil.sub(abstractLogEvent.getRspBody(), 0, 20000));
    abstractLogEvent.setReqUrl(CharSequenceUtil.sub(abstractLogEvent.getReqUrl(), 0, 1000));
    abstractLogEvent.setReqLine(CharSequenceUtil.sub(abstractLogEvent.getReqLine(), 0, 1000));
    abstractLogEvent.setLoginUser(CharSequenceUtil.sub(abstractLogEvent.getLoginUser(), 0, 100));
    abstractLogEvent.setReqDataTagNameAll(CollectionUtil.sub(abstractLogEvent.getReqDataTagNameAll(), 0, 20));
    abstractLogEvent.setRspDataTagNameAll(CollectionUtil.sub(abstractLogEvent.getRspDataTagNameAll(), 0, 20));
    abstractLogEvent.setApiType(CollectionUtil.sub(abstractLogEvent.getApiType(), 0, 20));
    return abstractLogEvent.replaceTemplate(logDeliveryTemplate);
  }


  private void sendLog(LogDeliveryTaskInstance taskInstance, String logMessage) {
    LogDeliveryInfTypeEnum logDeliveryInfType = taskInstance.getLogDeliveryInfType();
    switch (logDeliveryInfType) {
      case KAFKA:
        this.kafkaDeliveryService.send(logMessage, taskInstance);
        break;

      case SYSLOG:
        this.syslogDeliveryService.send(logMessage, taskInstance);
        break;

      default:
        break;
    }
  }


}
