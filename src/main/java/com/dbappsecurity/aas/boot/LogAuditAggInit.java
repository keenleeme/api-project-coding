package com.dbappsecurity.aas.boot;

import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.LogKafkaConsumerStartCommand;
import com.dbappsecurity.aas.event.LogKafkaConsumerStopCommand;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditAggConfig;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditAggService;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;

/**
 * 审计日志聚合数据初始化
 *
 * @author zhen.li
 * @ClassName LogAuditAggInit.java
 * @createTime 2023/10/13 10:32:00
 */
@Slf4j
public class LogAuditAggInit implements ApplicationListener<ApplicationReadyEvent> {

  @Override
  public void onApplicationEvent(ApplicationReadyEvent event) {
    ApplicationContext context = event.getApplicationContext();
    SystemConfigService systemConfigService = context.getBean(SystemConfigService.class);
    LogAuditAggConfig logAuditAggConfig = systemConfigService.getConfigBean(LogAuditAggConfig.class);
    // 判断审计日志聚合数据初始化是否启用，如果为启用，则执行审计日志聚合数据初始化业务逻辑
    if (YesNoEnum.YES.getValue().equals(Integer.valueOf(logAuditAggConfig.getLogAuditAggInitEnable()))) {
      try {
        log.info("审计日志聚合数据初始化启用，执行审计日志聚合数据初始化方法");
        long startMillis = System.currentTimeMillis();
        LogAuditAggService logAuditAggService = context.getBean(LogAuditAggService.class);
        log.info("审计日志聚合数据初始化前，停止日志Kafka消费");
        EventPublisher.publishEvent(new LogKafkaConsumerStopCommand(logAuditAggConfig));
        logAuditAggService.initAuditAggLog();
        log.info("初始化API审计日志聚合数据耗时：{} ms", System.currentTimeMillis() - startMillis);
      } finally {
        log.info("审计日志聚合数据初始化完成后，将审计日志聚合数据初始化状态修改为禁用");
        logAuditAggConfig.setLogAuditAggInitEnable(YesNoEnum.NO.getValue().toString());
        systemConfigService.updateByConfigBean(logAuditAggConfig);
        log.info("审计日志聚合数据初始化完成后，启动日志Kafka消费");
        EventPublisher.publishEvent(new LogKafkaConsumerStartCommand(logAuditAggConfig));
      }
    }
  }
}
