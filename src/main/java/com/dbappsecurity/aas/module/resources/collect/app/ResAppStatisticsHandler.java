package com.dbappsecurity.aas.module.resources.collect.app;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Snowflake;
import com.dbappsecurity.aas.event.ResAppMergeEvent;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditService;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppUpdateData;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeRecordLogMapper;
import com.dbappsecurity.aas.module.resources.service.ResAppUpdateDataService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * APP资源数据统计处理器
 *
 * @author stream.shen
 * @ClassName ResAppStatisticsHandler.java
 * @createTime 2024/11/11 20:38:00
 */
@Slf4j
@Component
public class ResAppStatisticsHandler {

  private final ResAppMergeRecordLogMapper resAppMergeRecordLogMapper;

  private final LogAuditService logAuditService;

  private final ResAppUpdateDataService resAppUpdateDataService;

  private final Snowflake snowflake;

  // 默认生成5个许可，由于虚拟线程创建的数量无限制，避免过多虚拟线程占用太多数据库连接
  private final Semaphore semaphore = new Semaphore(5);

  public ResAppStatisticsHandler(ResAppMergeRecordLogMapper resAppMergeRecordLogMapper, LogAuditService logAuditService,
      ResAppUpdateDataService resAppUpdateDataService, Snowflake snowflake) {
    this.resAppMergeRecordLogMapper = resAppMergeRecordLogMapper;
    this.logAuditService = logAuditService;
    this.resAppUpdateDataService = resAppUpdateDataService;
    this.snowflake = snowflake;
  }

  public List<ResApp> getResAppStatisticsAggByHour() {
    return this.logAuditService.getBaseMapper().getResAppStatisticsAggByHour();
  }

  @Scheduled(cron = "#{@appConfig.getAppCollecting().getStatisticsTaskCron()}")
  public void autoStatistics() {
    try {
      // 此处依然使用虚拟线程池，使用Semaphore限制同时访问数据库的虚拟线程数量，避免数据库连接过多
      // 拿不到访问许可的线程则挂起，虚拟线程挂起的开销很低，比传统线程池的阻塞要高效很多
      try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
        long startTime = System.currentTimeMillis();
        log.info("应用资源统计入库二次聚合开始");
        this.doResAppStatistics(executor);
        log.info("应用资源统计入库二次聚合成功，耗时{}ms", System.currentTimeMillis() - startTime);
      }
    } catch (Exception e) {
      log.warn("应用资源统计入库等待二次聚合线程结束异常", e);
    }
  }

  private void doResAppStatistics(ExecutorService executor) {
    //查询t_res_app_merge_record_log表查询过去两小时内的所有应用合并记录
    List<ResAppMergeEvent> resAppMergeEventList = this.resAppMergeRecordLogMapper.findMergeEventList(2);
    if(CollectionUtil.isNotEmpty(resAppMergeEventList)){
      for (ResAppMergeEvent mergeEvent : resAppMergeEventList) {
        String toAppId = mergeEvent.getToAppId();
        List<String> fromAppIds = mergeEvent.getFromAppIds();
        for (List<String> list : CollectionUtil.split(fromAppIds, 1000)) {
          this.logAuditService.getBaseMapper().updateResAppStatisticsHourly(list,toAppId);
        }
      }
    }

    List<ResApp> resAppStatisticsAgg = this.getResAppStatisticsAggByHour();

    if (CollectionUtil.isNotEmpty(resAppStatisticsAgg)) {
      // 1) 当前任务的批次ID
      String batchId = snowflake.nextIdStr();
      // 2) 为本批次创建分区
      this.resAppUpdateDataService.createBatchPartitionIfNotExists(batchId);

      // 3) 分批写入 staging 表（每批 1000）
      int batchSize = 1000;
      List<List<ResApp>> batches = CollectionUtil.split(resAppStatisticsAgg, batchSize);
      List<CompletableFuture<Void>> futures = new ArrayList<>();

      for (List<ResApp> batch : batches) {
        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
          try {
            // 使用Semaphore限制并发数为5，避免过多占用数据库连接
            semaphore.acquire();

            try {
              List<ResAppUpdateData> updateStagingRecords = new ArrayList<>(batch.size());
              batch.forEach(el -> {
                // 将 ResApp 统计结果写入临时表实体
                ResAppUpdateData resAppUpdateData = new ResAppUpdateData();
                BeanUtils.copyProperties(el, resAppUpdateData);
                resAppUpdateData.setBatchId(batchId)
                    .setUpdateTime(LocalDateTime.now());
                updateStagingRecords.add(resAppUpdateData);
              });

              if (!updateStagingRecords.isEmpty()) {
                this.resAppUpdateDataService.saveBatch(updateStagingRecords);
                log.debug("批量写入应用资源统计到临时表完成，批次大小: {}", updateStagingRecords.size());
              }
            } finally {
              semaphore.release();
            }
          } catch (InterruptedException e) {
            log.error("批量更新应用资源的数据统计被中断", e);
            Thread.currentThread().interrupt();
          } catch (Exception e) {
            log.error("批量写入应用资源统计到临时表异常，批次大小: {}", batch.size(), e);
          }
        }, executor);
        futures.add(future);
      }

      // 4) 等待所有批次写入完成
      CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

      // 5) 统一更新主表（从 staging 按 batchId 聚合更新），每次更新10w条，避免大事务
      long count = this.resAppUpdateDataService.lambdaQuery().eq(ResAppUpdateData::getBatchId, batchId).count();
      int updateBatchSize = 100000;
      for (int i = 0; i < count; i += updateBatchSize) {
        this.resAppUpdateDataService.batchUpdateResApp(batchId, updateBatchSize, i);
        log.info("应用资源数据统计入库聚合更新进度：{}/{}", Math.min((long) i + updateBatchSize, count), count);
      }

      // 6) 删除本批次分区（避免临时数据长期堆积）
      this.resAppUpdateDataService.dropBatchPartition(batchId);

      log.info("批量更新应用资源统计完成");
    }
  }

}