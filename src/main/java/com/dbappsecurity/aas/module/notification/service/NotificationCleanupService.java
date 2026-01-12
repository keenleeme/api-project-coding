package com.dbappsecurity.aas.module.notification.service;

import com.dbappsecurity.aas.module.notification.entity.config.NotificationCleanupConfig;
import com.dbappsecurity.aas.module.notification.entity.NotificationStatusEnum;
import com.dbappsecurity.aas.module.notification.mapper.NotificationLogMapper;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 通知日志清理服务
 *
 * @author spike.wang
 * @ClassName NotificationCleanupService.java
 * @createTime 2022/7/14 16:26:00
 */
@Slf4j
@Service
public class NotificationCleanupService {


  private final SystemConfigService systemConfigService;


  private final NotificationLogMapper notificationLogMapper;


  public NotificationCleanupService(SystemConfigService systemConfigService,
      NotificationLogMapper notificationLogMapper) {
    this.systemConfigService = systemConfigService;
    this.notificationLogMapper = notificationLogMapper;
  }


  /**
   * 清理多余的通知日志。从系统配置表中获取通知日志保留条数的配置项，然后从通知日志表中删除多余的配置项，通知创建时间越早越先清理
   *
   * @author spike.wang
   * @date 2022/7/14 17:57
   */
  @Scheduled(fixedDelay = 10L, timeUnit = TimeUnit.MINUTES)
  public void cleanup() {
    NotificationCleanupConfig cleanupConfig = this.systemConfigService.getConfigBean(NotificationCleanupConfig.class);
    log.debug("当前通知日志清理配置为：{}", cleanupConfig);

    Long processedMaxCount = cleanupConfig.getProcessedMaxCount();
    if (processedMaxCount != null && processedMaxCount > 0) {
      log.info("开始清理已处理的通知日志");
      long removeCount = this.notificationLogMapper.removeExpiredLog(NotificationStatusEnum.PROCESSED_STATUS,
          processedMaxCount);
      log.info("已处理的通知日志清理了{}条", removeCount);
    }

    Long queuingMaxCount = cleanupConfig.getQueuingMaxCount();
    if (queuingMaxCount != null && queuingMaxCount > 0) {
      log.info("开始清理排队中的通知日志");
      long removeCount = this.notificationLogMapper.removeExpiredLog(NotificationStatusEnum.QUEUING_STATUS,
          queuingMaxCount);
      log.info("排队中的日志清理了{}条", removeCount);
    }
  }


}
