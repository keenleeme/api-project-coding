package com.dbappsecurity.aas.module.resources.collect.url;

import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditService;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.resources.ResStatisticsSystemConfig;
import com.dbappsecurity.aas.module.resources.collect.AbstractResStatisticsHandler;
import com.dbappsecurity.aas.module.resources.collect.api.ApiMatchService;
import com.dbappsecurity.aas.module.resources.collect.api.ResApiStatisticsIncrementCache;
import com.dbappsecurity.aas.module.resources.entity.ResStatisticsAggDesc;
import com.dbappsecurity.aas.module.resources.entity.ResUrlStatisticsAggBO;
import com.dbappsecurity.aas.module.resources.service.ResUrlService;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 *
 * URL资源数据统计处理器
 *
 * @author stream.shen
 * @ClassName ResUrlStatisticsHandler.java
 * @createTime 2024/11/12 15:34:00
 */
@Slf4j
@Component
public class ResUrlStatisticsHandler extends AbstractResStatisticsHandler<ResUrlStatisticsAggBO> {

  @Getter
  private final UrlMatchService urlMatchService;

  @Getter
  private final DictIpService dictIpService;

  @Getter
  private final UrlCollectorV3 urlCollectorV3;

  @Getter
  private final ApiMatchService apiMatchService;

  private final SystemConfigService systemConfigService;

  private final LogAuditService logAuditService;

  @Getter
  private final ResUrlService resUrlService;

  @Getter
  private final ResUrlStatisticsIncrementCache resUrlStatisticsIncrementCache;

  private final ResApiStatisticsIncrementCache resApiStatisticsIncrementCache;


  public ResUrlStatisticsHandler(SystemConfigService systemConfigService, LogAuditService logAuditService,
      AppConfig appConfig,@Qualifier(TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME) TaskExecutor taskExecutor,
      UrlMatchService urlMatchService, DictIpService dictIpService1, UrlCollectorV3 urlCollectorV3,
      ApiMatchService apiMatchService,  ResUrlService resUrlService,
      ResUrlStatisticsIncrementCache resUrlStatisticsIncrementCache,
      ResApiStatisticsIncrementCache resApiStatisticsIncrementCache) {
    super(
        logAuditService,
        systemConfigService,
        appConfig.getUrlCollecting().getEnable(),
        "URL",
        appConfig.getUrlCollecting().getStatisticsOffsetDuration(),
        ResStatisticsSystemConfig::getUrlStatisticsCursor,
        appConfig.getUrlCollecting().getStatisticsAggTaskPullMaximumSize(),
        appConfig.getUrlCollecting().getStatisticsAggTaskPullTimeout(),
        appConfig.getUrlCollecting().getStatisticsBoundedBlockingQueueCapacity(),
        appConfig.getUrlCollecting().getStatisticsAggMaximumThreadPoolSize(),
        appConfig.getUrlCollecting().getStatisticsPersistenceModel(),
        appConfig.getUrlCollecting().getStatisticsPersistenceTriggerShieldNum(),
        appConfig.getUrlCollecting().getStatisticsPersistenceTriggerShieldCheckFrequency(),
        taskExecutor
    );
    this.urlMatchService = urlMatchService;
    this.dictIpService = dictIpService1;
    this.urlCollectorV3 = urlCollectorV3;
    this.apiMatchService = apiMatchService;
    this.systemConfigService = systemConfigService;
    this.logAuditService = logAuditService;
    this.resUrlService = resUrlService;
    this.resUrlStatisticsIncrementCache = resUrlStatisticsIncrementCache;
    this.resApiStatisticsIncrementCache = resApiStatisticsIncrementCache;
  }

  @Override
  public void updateResStatisticsCursor(String cursor) {
    this.systemConfigService.updateByConfigBean(
        new ResStatisticsSystemConfig().setUrlStatisticsCursor(cursor));
  }

  @Override
  public Callable<ResStatisticsAggDesc> generateTask() {
    return new ResUrlStatisticsAggTask(this);
  }

  @Override
  public void streamingQuery(String startCursor, String endCursor, Consumer<ResUrlStatisticsAggBO> consumer) {
    logAuditService.execResUrlStatisticsStreamingAggByCursorRange(startCursor,endCursor,consumer);
  }

  @Override
  public void persist() {
    this.resApiStatisticsIncrementCache.persist(0);
    this.resUrlStatisticsIncrementCache.persist(0);
  }

  @Override
  public void updateCurrCursor(ResUrlStatisticsAggBO aggBO,
      AbstractResStatisticsHandler<ResUrlStatisticsAggBO>.CursorRange<String, String> cursorRange) {
    if(aggBO.getCreateTime() != null){
      cursorRange.setStart(aggBO.getCreateTime().format(DATE_TIME_FORMATTER));
    }
  }

  @Scheduled(cron = "#{@appConfig.getUrlCollecting().getStatisticsTaskCron()}")
  @Override
  public void autoStatistics() {
    super.autoStatistics();
  }

  @Override
  public void doBefore() {

  }

  @Override
  public Integer getEstimatedCount() {
    return this.resUrlStatisticsIncrementCache.getEstimatedCount();
  }

  @Override
  public void finallyCallback() {

  }

  @Order(EventListenerOrders.CLOSE_STATICS_ALL_RES)
  @EventListener(ContextClosedEvent.class)
  @Override
  public void onShutdown() {
    super.onShutdown();
  }

}
