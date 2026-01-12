package com.dbappsecurity.aas.module.resources.collect.apisample;

import com.dbappsecurity.aas.module.audit.log.service.LogAuditApiSampleService;
import com.dbappsecurity.aas.module.log.streaming.LogConsumerOrderTag;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAuditLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * API样例数据收集器
 *
 * @author zhen.li
 * @ClassName ApiSampleCollector.java
 * @createTime 2025/11/25 9:42:00
 */
@Slf4j
@Component
@LogTopicType({"log.audit.enriched"})
@Order(LogConsumerOrderTag.API_SAMPLE)
public class ApiSampleCollector implements IAuditLogConsumer {

  private final LogAuditApiSampleService logAuditApiSampleService;

  public ApiSampleCollector(LogAuditApiSampleService logAuditApiSampleService) {
    this.logAuditApiSampleService = logAuditApiSampleService;
  }

  /**
   * 处理审计日志
   *
   * @param auditLogEvent 审计日志
   *
   * @author spike.wang
   * @date 2022/5/26 15:59
   */
  @Override
  public void acceptAuditLog(AuditLogEvent auditLogEvent) {
    // 将审计日志事件添加到API样例队列中，根据apiId去重，只保存最早的一条
    try {
      log.debug("将审计日志事件添加到API样例队列, apiId: {}", auditLogEvent.getApiId());
      logAuditApiSampleService.addToQueue(auditLogEvent);
    } catch (Exception e) {
      log.warn("添加API审计日志样例到队列失败，apiId: {}", auditLogEvent.getApiId(), e);
    }
  }
}
