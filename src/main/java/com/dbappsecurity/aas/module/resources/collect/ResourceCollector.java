package com.dbappsecurity.aas.module.resources.collect;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.module.kafka.KafkaForwardService;
import com.dbappsecurity.aas.module.log.streaming.LogConsumerOrderTag;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAuditLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.consumer.IFileLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.FileLogEvent;
import com.dbappsecurity.aas.module.resources.collect.account.AccountCollectorV2;
import com.dbappsecurity.aas.module.resources.collect.api.ApiCollector;
import com.dbappsecurity.aas.module.resources.collect.app.AppCollector;
import com.dbappsecurity.aas.module.resources.collect.url.UrlCollectorV3;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 资源信息收集器
 *
 * @author spike.wang
 * @ClassName ResourceCollector.java
 * @createTime 2022/6/23 20:10:00
 */
@Slf4j
@Component
@LogTopicType({"log.audit.raw", "log.file.raw"})
@Order(LogConsumerOrderTag.RESOURCE)
public class ResourceCollector implements IAuditLogConsumer, IFileLogConsumer {

  private final FileCollector fileCollector;

  private final ApiCollector apiCollector;

  private final AppCollector appCollector;

  private final UrlCollectorV3 urlCollectorV3;

  private final AccountCollectorV2 accountCollectorV2;

  private final KafkaForwardService kafkaForwardService;

  public ResourceCollector(FileCollector fileCollector,
      ApiCollector apiCollector, AppCollector appCollector, UrlCollectorV3 urlCollectorV3,
      AccountCollectorV2 accountCollectorV2, KafkaForwardService kafkaForwardService) {
    this.fileCollector = fileCollector;
    this.apiCollector = apiCollector;
    this.appCollector = appCollector;
    this.urlCollectorV3 = urlCollectorV3;
    this.accountCollectorV2 = accountCollectorV2;
    this.kafkaForwardService = kafkaForwardService;
  }


  @Override
  public void acceptAuditLog(AuditLogEvent auditLogEvent) {
    try {
      String appId = this.appCollector.collectApp(auditLogEvent);
      if (CharSequenceUtil.equalsIgnoreCase("http", auditLogEvent.getProtoApp()) ||
          CharSequenceUtil.equalsIgnoreCase("websocket", auditLogEvent.getProtoApp()) ||
          CharSequenceUtil.equalsIgnoreCase("http2/grpc", auditLogEvent.getProtoApp()) ||
          CharSequenceUtil.equalsIgnoreCase("http2", auditLogEvent.getProtoApp())) {
        Long apiId = this.apiCollector.collectApi(auditLogEvent, appId);
        if (apiId == null) {
          this.urlCollectorV3.collectUrl(auditLogEvent, appId);
        }
        this.accountCollectorV2.collectAccount(auditLogEvent, appId);
      }
    } finally {
      // 资源收集完成后，异步推送到其他topic, 进行CK入库以及外送等一系列其他业务
      this.kafkaForwardService.forwardAuditLogAsync(auditLogEvent);
    }
  }

  @Override
  public void acceptFileLog(FileLogEvent fileLogEvent) {
    try {
      String appId = this.appCollector.collectApp(fileLogEvent);
      this.fileCollector.collectFileLog(fileLogEvent, appId);
    } finally {
      // 资源收集完成后，异步推送到其他topic, 进行CK入库
      this.kafkaForwardService.forwardFileLog(fileLogEvent);
    }
  }
}
