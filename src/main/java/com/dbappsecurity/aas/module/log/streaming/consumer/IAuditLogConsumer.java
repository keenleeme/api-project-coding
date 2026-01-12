package com.dbappsecurity.aas.module.log.streaming.consumer;

import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;

/**
 * 审计日志事件消费者抽象接口
 *
 * @author spike.wang
 * @ClassName IAuditLogConsumer.java
 * @createTime 2022/5/17 9:37:00
 */
public interface IAuditLogConsumer extends ILogConsumer {

  /**
   * 处理审计日志
   *
   * @param auditLogEvent 审计日志
   *
   * @author spike.wang
   * @date 2022/5/26 15:59
   */
  void acceptAuditLog(AuditLogEvent auditLogEvent);


}
