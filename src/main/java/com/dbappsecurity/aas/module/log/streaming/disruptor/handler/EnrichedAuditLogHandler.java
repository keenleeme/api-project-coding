package com.dbappsecurity.aas.module.log.streaming.disruptor.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAuditLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

/**
 * 富化的审计日志事件处理器
 *
 * @author spike.wang
 * @ClassName EnrichedAuditLogHandler.java
 * @createTime 2022/5/19 20:34:00
 */
@Slf4j
@Component
public class EnrichedAuditLogHandler extends AbstractLogHandler<AuditLogEvent, IAuditLogConsumer> {


  public EnrichedAuditLogHandler(
      @Autowired(required = false) List<IAuditLogConsumer> auditLogConsumers, AppConfig appConfig) {
    super(CollectionUtil.isEmpty(auditLogConsumers) ? CollectionUtil.newArrayList()
        : auditLogConsumers.stream()
            .filter(consumer -> {
              LogTopicType ann = AnnotationUtils.findAnnotation(consumer.getClass(), LogTopicType.class);
              return Arrays.asList(ann.value()).contains("log.audit.enriched");
            })
            .collect(Collectors.toList()), appConfig.getStreaming().getExecutionWarnTime());
  }


  @Override
  protected void acceptLog(IAuditLogConsumer consumer, AuditLogEvent logEvent) {
    consumer.acceptAuditLog(logEvent);
  }
}
